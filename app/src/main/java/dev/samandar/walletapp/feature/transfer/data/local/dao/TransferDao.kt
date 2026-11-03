package dev.samandar.walletapp.feature.transfer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import dev.samandar.walletapp.feature.transfer.data.local.entity.TransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferDao {

    @Query("SELECT * FROM transfers ORDER BY date DESC")
    fun getTransfers(): Flow<List<TransferEntity>>

    @Query("SELECT * FROM transfers WHERE id = :transferId LIMIT 1")
    fun observeTransfer(transferId: String): Flow<TransferEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transfer: TransferEntity)

    @Query(
        """
        UPDATE transfers
        SET note = :note,
            date = :date,
            lastUpdatedAt = :updatedAt,
            isSynced = 0
        WHERE id = :transferId
        """,
    )
    suspend fun updateDetails(
        transferId: String,
        note: String?,
        date: Long,
        updatedAt: Long,
    ): Int

    @Query("DELETE FROM transfers WHERE id = :transferId")
    suspend fun deleteById(transferId: String): Int

    /** Returns zero for a missing account or when a debit would make it negative. */
    @Query(
        """
        UPDATE accounts
        SET base_balance_minor_units = base_balance_minor_units + :baseAmountDelta,
            account_balance_minor_units = account_balance_minor_units + :accountAmountDelta,
            lastUpdatedAt = :updatedAt,
            isSynced = 0
        WHERE id = :accountId
          AND account_balance_minor_units + :accountAmountDelta >= 0
        """
    )
    suspend fun applyAccountDelta(
        accountId: String,
        baseAmountDelta: Long,
        accountAmountDelta: Long,
        updatedAt: Long,
    ): Int

    /**
     * Both balance updates and the audit record either commit together or roll
     * back together. A thrown check is important: returning early would commit
     * an already-applied source debit.
     */
    @Transaction
    suspend fun recordTransfer(
        transfer: TransferEntity,
        updatedAt: Long,
    ) {
        val sourceBaseDebit = transfer.transferredAmountInBase.minorUnits + transfer.feeAmountInBase.minorUnits
        check(
            applyAccountDelta(
                accountId = transfer.fromAccountId,
                baseAmountDelta = -sourceBaseDebit,
                accountAmountDelta = -transfer.sourceAmount.minorUnits,
                updatedAt = updatedAt,
            ) == 1,
        ) { "Insufficient source card balance or the card no longer exists." }

        check(
            applyAccountDelta(
                accountId = transfer.toAccountId,
                baseAmountDelta = transfer.transferredAmountInBase.minorUnits,
                accountAmountDelta = transfer.destinationAmount.minorUnits,
                updatedAt = updatedAt,
            ) == 1,
        ) { "Destination card no longer exists." }

        insert(transfer)
    }

    /**
     * Removes a transfer only when both account balances can be restored safely.
     * The destination debit may fail when its received funds were already spent;
     * Room then rolls the source refund back together with the deletion.
     */
    @Transaction
    suspend fun deleteTransferAndRestoreBalances(
        transfer: TransferEntity,
        updatedAt: Long,
    ) {
        val sourceBaseDebit = transfer.transferredAmountInBase.minorUnits + transfer.feeAmountInBase.minorUnits
        check(
            applyAccountDelta(
                accountId = transfer.fromAccountId,
                baseAmountDelta = sourceBaseDebit,
                accountAmountDelta = transfer.sourceAmount.minorUnits,
                updatedAt = updatedAt,
            ) == 1,
        ) { "Source card no longer exists." }

        check(
            applyAccountDelta(
                accountId = transfer.toAccountId,
                baseAmountDelta = -transfer.transferredAmountInBase.minorUnits,
                accountAmountDelta = -transfer.destinationAmount.minorUnits,
                updatedAt = updatedAt,
            ) == 1,
        ) { "Destination balance is too low to reverse this transfer." }

        check(deleteById(transfer.id) == 1) { "Transfer no longer exists." }
    }
}
