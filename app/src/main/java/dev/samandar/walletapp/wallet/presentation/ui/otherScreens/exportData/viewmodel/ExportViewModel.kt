package dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.viewmodel

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.walletapp.wallet.domain.model.TransactionType
import dev.samandar.walletapp.wallet.domain.repository.account.AccountRepository
import dev.samandar.walletapp.wallet.domain.repository.CategoryRepository
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.data.ExportConfig
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.useCase.ExportDataUseCase
import dev.samandar.walletapp.wallet.presentation.ui.otherScreens.exportData.view.reportButton.ExportFormat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import javax.inject.Inject

data class ExportFilterState(
    val startDate: Long = 0L, // Boshlang'ich qiymat
    val endDate: Long = System.currentTimeMillis(),
    val accountId: String? = null,
    val categoryId: String? = null,
    val transactionType: TransactionType? = null,
    val selectedPreset: DatePreset = DatePreset.THIS_MONTH // Default: This Month
)

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val exportDataUseCase: ExportDataUseCase,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    // Yagona filtr holati
    private val _filterState = MutableStateFlow(ExportFilterState())
    val filterState = _filterState.asStateFlow()

    private val _exportState = MutableStateFlow<ExportResult>(ExportResult.Idle)
    val exportState = _exportState.asStateFlow()

    init {
        // ViewModel ishga tushganda default presetni qo'llash
        setDatePreset(DatePreset.THIS_MONTH)
    }

    // Kategoriyalar va Hisoblar (Filtrga bog'langan)
    @OptIn(ExperimentalCoroutinesApi::class)
    val categories = _filterState
        .map { it.transactionType } // Filtrdan faqat type ni olamiz
        .distinctUntilChanged()
        .flatMapLatest { type ->
            if (type == null) {
                // "All" tanlanganda ham EXPENSE, ham INCOME kategoriyalarini birlashtiramiz
                combine(
                    categoryRepository.getCategories(TransactionType.EXPENSE),
                    categoryRepository.getCategories(TransactionType.INCOME)
                ) { expense, income -> expense + income }
            } else {
                // Muayyan tur tanlanganda o'sha turdagi kategoriyalar
                categoryRepository.getCategories(type)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val accounts = accountRepository.getAllAccounts().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Filtrni yangilash funksiyalari
    fun updateAccount(accountId: String?) {
        _filterState.value = _filterState.value.copy(accountId = accountId)
    }

    fun updateDateRange(start: Long, end: Long) {
        _filterState.value = _filterState.value.copy(startDate = start, endDate = end)
    }

    fun updateTransactionType(type: TransactionType?) {
        _filterState.value = _filterState.value.copy(transactionType = type)
    }

    // Date Presets (Professional logikasi)
    fun setDatePreset(preset: DatePreset) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = System.currentTimeMillis()

        // 'when' ni to'liq va optimal yozamiz
        val (start, end) = when(preset) {
            DatePreset.TODAY -> calendar.timeInMillis to now
            DatePreset.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.timeInMillis to now
            }
            DatePreset.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.timeInMillis to now
            }
            DatePreset.THIS_YEAR -> {
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.timeInMillis to now
            }
            DatePreset.ALL_TIME -> 0L to now
        }

        updateDateRange(start, end)
        _filterState.value = _filterState.value.copy(selectedPreset = preset)
    }

    // ExportViewModel ichida:

    fun startExport(config: ExportConfig) {
        if (_exportState.value is ExportResult.Loading) return

        _exportState.value = ExportResult.Loading
        android.util.Log.d("DEBUG_EXPORT", "ViewModel: Loading ga o'tdi")

        viewModelScope.launch {
            try {
                val result = exportDataUseCase.execute(config)

                result.onSuccess { file ->
                    android.util.Log.d("DEBUG_EXPORT", "ViewModel: Muvaffaqiyat! Fayl: ${file.absolutePath}")
                    _exportState.value = ExportResult.Success(file)
                }.onFailure { throwable ->
                    android.util.Log.e("DEBUG_EXPORT", "ViewModel: UseCase xato berdi: ${throwable.message}")
                    _exportState.value = ExportResult.Error(throwable.message ?: "Noma'lum xato")
                }
            } catch (e: Exception) {
                android.util.Log.e("DEBUG_EXPORT", "ViewModel: Kutilmagan crash: ${e.message}")
                _exportState.value = ExportResult.Error("Crash: ${e.message}")
            }
        }
    }


    fun resetExportState() {
        _exportState.value = ExportResult.Idle
    }



    fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Faylni ulashish"))
    }
}

enum class DatePreset { TODAY, THIS_WEEK, THIS_MONTH, THIS_YEAR, ALL_TIME }

// Sealed interface (UI State uchun)
sealed interface ExportResult {
    data object Idle : ExportResult
    data object Loading : ExportResult
    data class Success(val file: File) : ExportResult
    data class Error(val message: String) : ExportResult
}