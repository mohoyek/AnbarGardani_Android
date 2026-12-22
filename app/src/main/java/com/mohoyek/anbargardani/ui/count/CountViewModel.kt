package com.mohoyek.anbargardani.ui.count

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import com.mohoyek.anbargardani.data.repository.CountRepository
import com.mohoyek.anbargardani.data.repository.ProductRepository
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import com.mohoyek.anbargardani.util.JalaliDate
import com.mohoyek.anbargardani.util.formatQty
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CountMode { NEW, EDIT, COUNT2 }

@HiltViewModel
class CountViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val countRepository: CountRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val idKala: Int = savedStateHandle.get<String>("idKala")?.toIntOrNull() ?: 0
    private val lineId: Long = savedStateHandle.get<String>("lineId")?.toLongOrNull() ?: -1L
    val mode: CountMode = runCatching {
        CountMode.valueOf(savedStateHandle.get<String>("mode") ?: "NEW")
    }.getOrDefault(CountMode.NEW)

    var loaded by mutableStateOf(false)
        private set
    var product by mutableStateOf<ProductEntity?>(null)
        private set
    var twoUnit by mutableStateOf(false)
        private set
    var existingLine by mutableStateOf<CountLineEntity?>(null)
        private set

    var count1Main by mutableStateOf("")
    var count1Sub by mutableStateOf("")
    var count2Main by mutableStateOf("")
    var count2Sub by mutableStateOf("")
    var description by mutableStateOf("")
    var counterName by mutableStateOf("")
    var countDate by mutableStateOf(JalaliDate.today())
    var error by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            product = productRepository.findById(idKala)
            twoUnit = settingsRepository.twoUnitMode.first()
            settingsRepository.lastCounterName.first()?.let { saved ->
                if (saved.isNotBlank()) counterName = saved
            }

            if (mode != CountMode.NEW && lineId > 0) {
                val line = countRepository.getLine(lineId)
                existingLine = line
                if (line != null) {
                    twoUnit = line.isTwoUnit
                    count1Main = formatQty(line.count1Main)
                    count1Sub = line.count1Sub?.let { formatQty(it) } ?: ""
                    count2Main = line.count2Main?.let { formatQty(it) } ?: ""
                    count2Sub = line.count2Sub?.let { formatQty(it) } ?: ""
                    description = line.description.orEmpty()
                    counterName = line.counterName
                    countDate = line.countDate
                }
            }
            loaded = true
        }
    }

    fun clearError() {
        error = null
    }

    fun canSave(): Boolean {
        val main = if (mode == CountMode.COUNT2) count2Main else count1Main
        if (main.trim().toDoubleOrNull() == null) return false
        if (counterName.isBlank()) return false
        if (!DATE_REGEX.matches(countDate.trim())) return false
        return true
    }

    suspend fun save(): Boolean {
        error = null
        val p = product ?: run {
            error = "کالا پیدا نشد"
            return false
        }
        val date = countDate.trim()
        if (!DATE_REGEX.matches(date)) {
            error = "تاریخ را درست وارد کنید (مثل 1404/05/08)"
            return false
        }
        val counter = counterName.trim()
        if (counter.isEmpty()) {
            error = "نام انبارگردان را وارد کنید"
            return false
        }
        val desc = description.trim().takeIf { it.isNotEmpty() }
        val now = System.currentTimeMillis()

        when (mode) {
            CountMode.COUNT2 -> {
                val line = existingLine ?: run {
                    error = "ردیف شمارش پیدا نشد"
                    return false
                }
                val c2m = count2Main.trim().toDoubleOrNull()
                if (c2m == null) {
                    error = "شمارش دوم را وارد کنید"
                    return false
                }
                val c2s = if (twoUnit) count2Sub.trim().toDoubleOrNull() else null
                countRepository.updateLine(
                    line.copy(
                        count2Main = c2m,
                        count2Sub = c2s,
                        description = desc,
                        counterName = counter,
                        countDate = date,
                        savedAt = now
                    )
                )
            }
            CountMode.EDIT -> {
                val line = existingLine ?: run {
                    error = "ردیف شمارش پیدا نشد"
                    return false
                }
                val c1m = count1Main.trim().toDoubleOrNull()
                if (c1m == null) {
                    error = "مقدار شمارش را وارد کنید"
                    return false
                }
                val c1s = if (twoUnit) count1Sub.trim().toDoubleOrNull() else null
                countRepository.updateLine(
                    line.copy(
                        isTwoUnit = twoUnit,
                        count1Main = c1m,
                        count1Sub = c1s,
                        description = desc,
                        counterName = counter,
                        countDate = date,
                        savedAt = now,
                        status = "DRAFT",
                        shFactor = null
                    )
                )
            }
            CountMode.NEW -> {
                val c1m = count1Main.trim().toDoubleOrNull()
                if (c1m == null) {
                    error = "مقدار شمارش را وارد کنید"
                    return false
                }
                val c1s = if (twoUnit) count1Sub.trim().toDoubleOrNull() else null
                countRepository.insertLine(
                    CountLineEntity(
                        clientSessionId = countRepository.currentSessionId(),
                        idKala = p.idKala,
                        codeSpeed = p.codeSpeed,
                        nameKala = p.nameKala,
                        vahedMain = p.vahedMain,
                        vahedSub = p.vahedSub,
                        teadadVahed = p.teadadVahed,
                        fiMiangin = p.fiMiangin,
                        isTwoUnit = twoUnit,
                        count1Main = c1m,
                        count1Sub = c1s,
                        description = desc,
                        counterName = counter,
                        countDate = date,
                        savedAt = now
                    )
                )
            }
        }
        settingsRepository.setLastCounterName(counter)
        return true
    }

    companion object {
        private val DATE_REGEX = Regex("^\\d{4}/\\d{2}/\\d{2}$")
    }
}
