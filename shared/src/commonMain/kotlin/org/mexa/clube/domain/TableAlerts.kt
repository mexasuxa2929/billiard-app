package org.mexa.clube.domain

import org.mexa.clube.data.entity.ALERT_KIND_TIME
import org.mexa.clube.data.entity.TableAlert

/**
 * Stol «budilniklari» (eslatmalar) uchun hisob-kitob va matnlar.
 *
 * Eslatma ikki xil bo'ladi:
 *  - **summa** — stol hisobi (yoki stol + bar) belgilangan summaga yetganda;
 *  - **vaqt** — belgilangan soat muddati (masalan 1, 2 yoki 1.5 soat) tugaganda.
 *
 * Eslatma bir marta bildiriladi ([TableAlert.fired]) — operator tasdiqlagach
 * yana jim turadi. Sessiya yakunlanganda eslatmalar o'chiriladi.
 */
object TableAlerts {

    /** Eslatma hisobga oladigan summa: faqat stol yoki stol + bar. */
    fun reachedSum(alert: TableAlert, tableSum: Double, barSum: Double): Double =
        tableSum + if (alert.includeBar) barSum else 0.0

    /** Chegaraga yetdimi? (`nowMillis` faqat vaqt eslatmalari uchun). */
    fun isReached(alert: TableAlert, tableSum: Double, barSum: Double, nowMillis: Long): Boolean {
        if (alert.fired) return false
        return when (alert.kind) {
            ALERT_KIND_TIME -> alert.targetTime > 0L && nowMillis >= alert.targetTime
            else -> alert.targetSum > 0.0 && reachedSum(alert, tableSum, barSum) >= alert.targetSum
        }
    }

    /** «50 000 so'mga yetganda (bar bilan)» / «14:30 da». */
    fun describe(alert: TableAlert): String = when (alert.kind) {
        ALERT_KIND_TIME -> "${formatHourMinute(alert.targetTime)} da"
        else -> "${formatMoney(alert.targetSum)}ga yetganda" +
            if (alert.includeBar) " (bar bilan)" else " (faqat stol)"
    }

    /** Kartadagi holat: «yana 18 000 so'm» / «yana 12 daq». */
    fun progressText(alert: TableAlert, tableSum: Double, barSum: Double, nowMillis: Long): String {
        if (alert.fired) return "bildirildi"
        return when (alert.kind) {
            ALERT_KIND_TIME -> {
                val left = alert.targetTime - nowMillis
                if (left <= 0L) "vaqti keldi" else "yana ${remainingText(left)}"
            }
            else -> {
                val left = alert.targetSum - reachedSum(alert, tableSum, barSum)
                if (left <= 0.0) "chegaraga yetdi" else "yana ${formatMoney(left)}"
            }
        }
    }

    /** Bildirish oynasidagi to'liq matn. */
    fun eventMessage(alert: TableAlert, tableSum: Double, barSum: Double): String {
        val head = when (alert.kind) {
            ALERT_KIND_TIME ->
                "Belgilangan vaqt keldi: ${formatHourMinute(alert.targetTime)}."
            else ->
                "Stol hisobi belgilangan summaga yetdi: ${formatMoney(alert.targetSum)}."
        }
        val total = tableSum + barSum
        val body = if (barSum > 0.0) {
            "Stol: ${formatMoney(tableSum)}\nBar: ${formatMoney(barSum)}\nJami: ${formatMoney(total)}"
        } else {
            "Stol hisobi: ${formatMoney(tableSum)}"
        }
        return "$head\n\n$body"
    }

    /** Millisekundlarni «1 soat 12 daq» ko'rinishida (yuqoriga yaxlitlab). */
    fun remainingText(millis: Long): String {
        val sec = ((millis + 999L) / 1000L).coerceAtLeast(0L)
        val h = sec / 3600
        val m = (sec % 3600 + 59) / 60
        return when {
            h > 0 && m > 0 -> "$h soat $m daq"
            h > 0 -> "$h soat"
            m > 0 -> "$m daq"
            else -> "1 daqdan kam"
        }
    }
}
