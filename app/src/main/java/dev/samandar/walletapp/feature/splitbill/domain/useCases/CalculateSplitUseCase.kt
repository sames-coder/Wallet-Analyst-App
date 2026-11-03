package dev.samandar.walletapp.feature.splitbill.domain.useCases

import dev.samandar.walletapp.feature.splitbill.data.local.relation.BillWithDetails
import dev.samandar.walletapp.feature.splitbill.domain.model.BillSummary
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitResult
import javax.inject.Inject

/**
 * Produces a single source of truth for a bill's totals.
 *
 * An item without explicit assignees is shared equally between all participants.
 * This keeps the receipt total and the participants' totals in sync while a bill
 * is being edited.
 */
class CalculateSplitUseCase @Inject constructor() {

    operator fun invoke(billWithDetails: BillWithDetails): BillSummary {
        val bill = billWithDetails.bill
        val participants = billWithDetails.participants
        val participantIds = participants.map { it.id }.toSet()
        val amountsByParticipant = participants.associate { it.id to 0.0 }.toMutableMap()

        billWithDetails.items.forEach { itemWithAssignments ->
            val itemTotal = (
                itemWithAssignments.item.price.safeNonNegative() *
                    itemWithAssignments.item.quantity.safeNonNegative()
                ).safeNonNegative()
            if (itemTotal == 0.0 || participants.isEmpty()) return@forEach

            val explicitShares = itemWithAssignments.assignments
                .filter { it.participantId in participantIds && it.share.safeNonNegative() > 0.0 }
                .groupBy { it.participantId }
                .mapValues { (_, assignments) -> assignments.sumOf { it.share.safeNonNegative() } }

            val shares = explicitShares.ifEmpty {
                participants.associate { it.id to 1.0 }
            }
            val totalShares = shares.values.sum().safeNonNegative()
            if (totalShares == 0.0) return@forEach

            shares.forEach { (participantId, share) ->
                amountsByParticipant[participantId] = amountsByParticipant.getValue(participantId) +
                    (itemTotal * share / totalShares)
            }
        }

        val subtotal = amountsByParticipant.values.sum().safeNonNegative()
        val servicePercent = bill.serviceChargePercent.safeNonNegative()
        val taxPercent = bill.taxPercent.safeNonNegative()
        val serviceTotal = subtotal * (servicePercent / 100.0)
        val taxTotal = subtotal * (taxPercent / 100.0)
        val discountTotal = bill.discountAmount
            .safeNonNegative()
            .coerceAtMost((subtotal + serviceTotal + taxTotal).safeNonNegative())

        val results = participants.map { participant ->
            val itemAmount = amountsByParticipant.getValue(participant.id)
            val ratio = if (subtotal > 0.0) itemAmount / subtotal else 0.0
            val service = serviceTotal * ratio
            val tax = taxTotal * ratio
            val discount = discountTotal * ratio

            SplitResult(
                participantId = participant.id,
                participantName = participant.name,
                itemsSum = itemAmount,
                serviceCharge = service,
                tax = tax,
                discount = discount,
                totalToPay = (itemAmount + service + tax - discount).coerceAtLeast(0.0),
            )
        }

        return BillSummary(
            billId = bill.id,
            title = bill.title,
            totalAmount = results.sumOf(SplitResult::totalToPay),
            individualResults = results,
            serviceChargePercent = servicePercent,
            taxPercent = taxPercent,
        )
    }
}

private fun Double.safeNonNegative(): Double =
    takeIf { it.isFinite() && it > 0.0 } ?: 0.0
