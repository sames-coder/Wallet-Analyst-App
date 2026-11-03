package dev.samandar.walletapp.feature.scanner.data.local.entity.receipt

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded
import dev.samandar.walletapp.core.database.money.MoneyAmountColumns

@Entity(
    tableName = "receipt_details",
    foreignKeys = [
        ForeignKey(
            entity = ReceiptEntity::class,
            parentColumns = ["id"],
            childColumns = ["receiptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("receiptId")]
)
data class ReceiptItemEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val receiptId: String,           // Qaysi chekka tegishli
    val productName: String,         // Mahsulot nomi (masalan: "Sut 1L")
    val quantity: Double,            // Miqdori (1.0, 0.500)
    @Embedded(prefix = "unit_price_") val unitPrice: MoneyAmountColumns,
    @Embedded(prefix = "total_price_") val totalPrice: MoneyAmountColumns,
    val categoryId: String? = null   // Avtomatik aniqlangan kategoriya IDsi
)
