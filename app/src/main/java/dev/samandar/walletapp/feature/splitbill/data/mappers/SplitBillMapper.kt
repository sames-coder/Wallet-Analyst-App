package dev.samandar.walletapp.feature.splitbill.data.mappers

import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.BillItemEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ItemAssignmentEntity
import dev.samandar.walletapp.feature.splitbill.data.local.entity.ParticipantEntity
import dev.samandar.walletapp.feature.splitbill.data.local.relation.BillWithDetails
import dev.samandar.walletapp.feature.splitbill.data.local.relation.ItemWithAssignments
import dev.samandar.walletapp.feature.splitbill.domain.model.ItemAssignment
import dev.samandar.walletapp.feature.splitbill.domain.model.Participant
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBillItem


// --- Relation to Domain Model ---

fun BillWithDetails.toDomain(): SplitBill {
    val calculatedTotal = items
        .sumOf { itemWithAssignments ->
            (itemWithAssignments.item.price * itemWithAssignments.item.quantity)
                .takeIf(Double::isFinite)
                ?: 0.0
        }
        .let { subtotal ->
            subtotal
                .plus(subtotal * (bill.serviceChargePercent / 100))
                .plus(subtotal * (bill.taxPercent / 100))
                .minus(bill.discountAmount)
                .coerceAtLeast(0.0)
        }
    return SplitBill(
        id = bill.id,
        title = bill.title,
        date = bill.date,
        serviceChargePercent = bill.serviceChargePercent,
        taxPercent = bill.taxPercent,
        discountAmount = bill.discountAmount,
        // The item rows are authoritative. This also repairs totals stored by older
        // versions before service, tax or discount fields were recalculated.
        totalAmount = calculatedTotal,
        currency = bill.currency,
        participants = participants.map { it.toDomain() },
        items = items.map { it.toDomain() }
    )
}

fun ParticipantEntity.toDomain() = Participant(id = id, name = name)

fun ItemWithAssignments.toDomain() = SplitBillItem(
    id = item.id,
    name = item.itemName,
    price = item.price,
    quantity = item.quantity,
    assignments = assignments.map { it.toDomain() }
)

fun ItemAssignmentEntity.toDomain() = ItemAssignment(
    participantId = participantId,
    share = share
)

// --- Domain Model to Entity (Saqlash uchun) ---

fun SplitBill.toEntity() = BillEntity(
    id = id,
    title = title,
    date = date,
    serviceChargePercent = serviceChargePercent,
    taxPercent = taxPercent,
    discountAmount = discountAmount,
    totalAmount = totalAmount,
    currency = currency
)

fun Participant.toEntity(billId: String) = ParticipantEntity(
    id = id,
    billId = billId,
    name = name
)

fun SplitBillItem.toEntity(billId: String) = BillItemEntity(
    id = id,
    billId = billId,
    itemName = name,
    price = price,
    quantity = quantity
)

fun ItemAssignment.toEntity(itemId: String) = ItemAssignmentEntity(
    itemId = itemId,
    participantId = participantId,
    share = share
)
