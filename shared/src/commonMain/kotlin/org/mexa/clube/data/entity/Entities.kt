package org.mexa.clube.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "tables")
data class BilliardTable(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val hourlyPrice: Double = 60000.0,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
    @ColumnInfo(defaultValue = "'Standart'") val zone: String = "Standart"
)

val TABLE_ZONES = listOf("Standart", "VIP", "VIP LOUNGE", "Snooker")

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tableId: Long,
    val tableName: String,
    val clientName: String = "",
    val phone: String = "",
    val timeMillis: Long = 0L,
    val note: String = "",
    val status: String = "ACTIVE" // ACTIVE, DONE, CANCELLED
)

@Entity(tableName = "sessions")
data class TableSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tableId: Long,
    val tableName: String,
    val startTime: Long, // epoch millis
    val endTime: Long? = null,
    val hourlyRate: Double,
    val status: String = "OPEN", // OPEN, CLOSED, CANCELLED
    val tableSum: Double = 0.0,
    val barSum: Double = 0.0,
    val discount: Double = 0.0,
    val totalSum: Double = 0.0,
    val note: String = ""
)

/**
 * Sessiya ichidagi bitta "partiya" (taymer yangilanganda yopiladigan bo'lak).
 *
 * Mijoz "taymerni yangila" desa, joriy partiya shu paytda yopiladi: uning
 * davomiyligi va summasi yozib qo'yiladi, taymer esa noldan boshlanadi.
 * Sessiya yakunlanganda stol hisobi = barcha partiyalar summasi + oxirgi partiya.
 */
@Entity(
    tableName = "session_parts",
    indices = [Index(value = ["sessionId"])]
)
data class SessionPart(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    /** Sessiya ichidagi tartib raqami: 1, 2, 3 ... */
    val partNo: Int,
    val startTime: Long,
    val endTime: Long,
    /** Shu partiya uchun soatlik tarif. */
    val hourlyRate: Double = 0.0,
    /** Hisoblangan daqiqa (yuqoriga yaxlitlangan, kamida 1 daqiqa). */
    val minutes: Long = 1,
    /** Partiya summasi (so'm). */
    val amount: Double = 0.0
)

/**
 * Stol uchun «budilnik» (eslatma): operator belgilagan summa yoki vaqt chegarasiga
 * yetganda dastur ovozli/bildirishnoma orqali xabar beradi.
 *
 * Eslatma sessiyaga bog'lanadi — sessiya yakunlanganda o'chiriladi.
 */
@Entity(
    tableName = "table_alerts",
    indices = [Index(value = ["sessionId"])]
)
data class TableAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val tableId: Long,
    val tableName: String = "",
    /** [ALERT_KIND_SUM] — summa chegarasi, [ALERT_KIND_TIME] — vaqt chegarasi. */
    val kind: String = ALERT_KIND_SUM,
    /** [ALERT_KIND_SUM] uchun: shu summaga yetganda bildiriladi. */
    val targetSum: Double = 0.0,
    /** [ALERT_KIND_TIME] uchun: shu vaqtda (epoch millis) bildiriladi. */
    val targetTime: Long = 0L,
    /** Summa chegarasiga bar hisobini ham qo'shish. */
    @ColumnInfo(defaultValue = "1")
    val includeBar: Boolean = true,
    val createdAt: Long = 0L,
    /** Bildirish berilganmi (qayta-qayta ovoz chiqarmasligi uchun). */
    @ColumnInfo(defaultValue = "0")
    val fired: Boolean = false,
    val firedAt: Long? = null
)

const val ALERT_KIND_SUM = "SUM"
const val ALERT_KIND_TIME = "TIME"

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Umumiy",
    val buyPrice: Double = 0.0,
    val sellPrice: Double = 0.0,
    val stockQty: Double = 0.0,
    val unit: String = "dona",
    val isActive: Boolean = true
)

@Entity(tableName = "bar_sales")
data class BarSale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long? = null, // null = to'g'ridan-to'g'ri savdo
    val tableId: Long? = null,
    val createdAt: Long,
    val closedAt: Long? = null,
    val status: String = "CLOSED", // OPEN (stolga yozilgan), CLOSED
    val totalBuy: Double = 0.0,
    val totalSell: Double = 0.0
)

@Entity(tableName = "bar_sale_items")
data class BarSaleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long,
    val productName: String,
    val qty: Double = 1.0,
    val buyPrice: Double = 0.0,
    val sellPrice: Double = 0.0
)

@Entity(tableName = "checks")
data class CheckReceipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long? = null,
    val saleId: Long? = null,
    val createdAt: Long,
    val tableName: String = "",
    val tableAmount: Double = 0.0,
    val barAmount: Double = 0.0,
    val discount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentMethod: String = "Naqd",
    val details: String = ""
)

@Entity(tableName = "logs")
data class MovementLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val type: String, // TABLE_START, TABLE_STOP, BAR_SALE, PRODUCT, EXPENSE, NOTE, ALERT, SYSTEM
    val description: String,
    val amount: Double = 0.0
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val spentAt: Long,
    /** Xarajat sababi (nima uchun sarflandi) — majburiy. */
    val reason: String,
    val category: String = "Boshqa",
    val amount: Double = 0.0,
    val paymentMethod: String = "Naqd",
    val note: String = ""
)

val EXPENSE_CATEGORIES = listOf("Oylik", "Ijara", "Kommunal", "Ta'mirlash", "Mahsulot", "Transport", "Boshqa")

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Zametka sanasi — qaysi kunga tegishli (kun boshiga keltirilgan). */
    val noteDate: Long,
    /** Sababi / eslatma matni — majburiy. */
    val reason: String,
    /** Qancha pul (so'm). 0 bo'lsa — pulsiz eslatma. */
    val amount: Double = 0.0,
    /** Qo'shimcha izoh (ixtiyoriy). */
    val note: String = "",
    /** Atchot topshirilgan deb belgilanganmi — summa «Topshirilgan atchot» bo'limiga o'tadi. */
    @ColumnInfo(defaultValue = "0")
    val handedOver: Boolean = false,
    /** Xarajatlar bo'limiga o'tkazilganmi — zametkalar ro'yxatida ko'rinmaydi. */
    @ColumnInfo(defaultValue = "0")
    val movedToExpense: Boolean = false,
    val createdAt: Long = 0L
)

@Entity(tableName = "settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
