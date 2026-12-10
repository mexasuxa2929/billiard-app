package org.mexa.clube

import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.mexa.clube.data.BilliardDatabase
import org.mexa.clube.data.entity.ALERT_KIND_SUM
import org.mexa.clube.data.entity.ALERT_KIND_TIME
import org.mexa.clube.data.getRoomDatabase
import org.mexa.clube.data.repository.BilliardRepository
import org.mexa.clube.domain.TableAlerts
import org.mexa.clube.domain.currentMillis
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Stol eslatmalari («budilnik»): summa yoki vaqt chegarasiga yetganda bildirish.
 */
class TableAlertTest {

    private val tmpDirs = mutableListOf<File>()
    private val openDbs = mutableListOf<BilliardDatabase>()

    private fun newDb(): BilliardDatabase {
        val dir = File(System.getProperty("java.io.tmpdir"), "billiard-alert-${System.nanoTime()}")
        dir.mkdirs()
        tmpDirs += dir
        val db = getRoomDatabase(
            Room.databaseBuilder<BilliardDatabase>(name = File(dir, "test.db").absolutePath)
        )
        openDbs += db
        return db
    }

    @AfterTest
    fun cleanup() {
        openDbs.forEach { runCatching { it.close() } }
        openDbs.clear()
        tmpDirs.forEach { it.deleteRecursively() }
        tmpDirs.clear()
    }

    @Test
    fun sumAlertFiresOnlyOnceWhenThresholdIsReached() = runBlocking {
        val repo = BilliardRepository(newDb())
        repo.addTable("Stol-1", 60_000.0)
        val table = repo.tables.first().first()
        val session = repo.startSession(table)

        val alert = repo.addAlert(
            session = session,
            kind = ALERT_KIND_SUM,
            targetSum = 100_000.0,
            includeBar = true
        )
        assertEquals(100_000.0, alert.targetSum)
        assertFalse(alert.fired)
        assertEquals(1, repo.alertsForSession(session.id).size)

        // 80 000 stol + 30 000 bar = 110 000 → chegaraga yetdi
        assertFalse(TableAlerts.isReached(alert, tableSum = 80_000.0, barSum = 0.0, nowMillis = currentMillis()))
        assertTrue(TableAlerts.isReached(alert, tableSum = 80_000.0, barSum = 30_000.0, nowMillis = currentMillis()))

        // Bar hisobisiz variantda 80 000 hali yetmaydi
        val withoutBar = alert.copy(includeBar = false)
        assertFalse(TableAlerts.isReached(withoutBar, tableSum = 80_000.0, barSum = 30_000.0, nowMillis = currentMillis()))

        // Bildirilgandan keyin qayta signal bermaydi
        repo.fireAlert(alert)
        val fired = repo.alertsForSession(session.id).first()
        assertTrue(fired.fired)
        assertFalse(TableAlerts.isReached(fired, tableSum = 500_000.0, barSum = 0.0, nowMillis = currentMillis()))
    }

    @Test
    fun timeAlertFiresAtGivenMoment() = runBlocking {
        val repo = BilliardRepository(newDb())
        repo.addTable("Stol-2", 60_000.0)
        val table = repo.tables.first().first()
        val session = repo.startSession(table)

        val target = currentMillis() + 60_000L
        val alert = repo.addAlert(session = session, kind = ALERT_KIND_TIME, targetTime = target)

        assertFalse(TableAlerts.isReached(alert, 0.0, 0.0, target - 1))
        assertTrue(TableAlerts.isReached(alert, 0.0, 0.0, target))
        assertTrue(TableAlerts.isReached(alert, 0.0, 0.0, target + 5_000L))
    }

    @Test
    fun alertsAreRemovedWhenSessionCloses() = runBlocking {
        val repo = BilliardRepository(newDb())
        repo.addTable("Stol-3", 60_000.0)
        val table = repo.tables.first().first()
        val session = repo.startSession(table)

        repo.addAlert(session = session, kind = ALERT_KIND_SUM, targetSum = 50_000.0)
        repo.addAlert(session = session, kind = ALERT_KIND_TIME, targetTime = currentMillis() + 600_000L)
        assertEquals(2, repo.alertsForSession(session.id).size)

        repo.closeSession(table.id)
        assertTrue(repo.alertsForSession(session.id).isEmpty(), "sessiya yopilganda eslatmalar o'chiriladi")
    }

    @Test
    fun invalidAlertIsRejected() = runBlocking {
        val repo = BilliardRepository(newDb())
        repo.addTable("Stol-4", 60_000.0)
        val table = repo.tables.first().first()
        val session = repo.startSession(table)

        assertFailsWith<IllegalArgumentException> {
            repo.addAlert(session = session, kind = ALERT_KIND_SUM, targetSum = 0.0)
        }
        assertFailsWith<IllegalArgumentException> {
            repo.addAlert(session = session, kind = ALERT_KIND_TIME, targetTime = currentMillis() - 1_000L)
        }
        // Bir xil summaga ikki marta eslatma qo'yib bo'lmaydi
        repo.addAlert(session = session, kind = ALERT_KIND_SUM, targetSum = 50_000.0)
        assertFailsWith<IllegalArgumentException> {
            repo.addAlert(session = session, kind = ALERT_KIND_SUM, targetSum = 50_000.0)
        }
        Unit
    }
}
