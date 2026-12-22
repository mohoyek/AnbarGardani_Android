package com.mohoyek.anbargardani.ui.count

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohoyek.anbargardani.util.formatQty
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountScreen(
    onBack: () -> Unit,
    viewModel: CountViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val title = when (viewModel.mode) {
        CountMode.NEW -> "شمارش کالا"
        CountMode.EDIT -> "اصلاح شمارش"
        CountMode.COUNT2 -> "شمارش دوم"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val product = viewModel.product

        if (!viewModel.loaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("کالا پیدا نشد")
            }
            return@Scaffold
        }

        val existing = viewModel.existingLine
        if (viewModel.mode != CountMode.NEW && existing == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("ردیف شمارش پیدا نشد")
            }
            return@Scaffold
        }

        val unitMain = product.vahedMain.orEmpty()
        val unitSub = product.vahedSub.orEmpty()
        val twoUnit = viewModel.twoUnit

        val singleLabel = "شمارش ($unitMain)"
        val mainLabel = "شمارش واحد اصلی ($unitMain)"
        val subLabel = "شمارش واحد فرعی ($unitSub)"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = product.nameKala.orEmpty(),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "کد کالا: ${product.codeSpeed.orEmpty()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val unitsText = if (!product.vahedSub.isNullOrBlank()) {
                        "واحد اصلی: $unitMain - واحد فرعی: $unitSub"
                    } else {
                        "واحد: $unitMain"
                    }
                    Text(
                        text = unitsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (viewModel.mode == CountMode.COUNT2 && existing != null) {
                Text(
                    text = "شمارش اول (ثبت شده)",
                    style = MaterialTheme.typography.titleMedium
                )
                ReadOnlyField(
                    label = if (twoUnit) mainLabel else singleLabel,
                    value = formatQty(existing.count1Main)
                )
                if (twoUnit) {
                    ReadOnlyField(
                        label = subLabel,
                        value = existing.count1Sub?.let { formatQty(it) } ?: "-"
                    )
                }
                Text(
                    text = "شمارش دوم",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (viewModel.mode != CountMode.COUNT2) {
                CountFields(
                    twoUnit = twoUnit,
                    mainLabel = if (twoUnit) mainLabel else singleLabel,
                    subLabel = subLabel,
                    mainValue = viewModel.count1Main,
                    onMainChange = {
                        viewModel.count1Main = it
                        viewModel.clearError()
                    },
                    subValue = viewModel.count1Sub,
                    onSubChange = {
                        viewModel.count1Sub = it
                        viewModel.clearError()
                    }
                )
            } else {
                CountFields(
                    twoUnit = twoUnit,
                    mainLabel = if (twoUnit) mainLabel else singleLabel,
                    subLabel = subLabel,
                    mainValue = viewModel.count2Main,
                    onMainChange = {
                        viewModel.count2Main = it
                        viewModel.clearError()
                    },
                    subValue = viewModel.count2Sub,
                    onSubChange = {
                        viewModel.count2Sub = it
                        viewModel.clearError()
                    }
                )
            }

            OutlinedTextField(
                value = viewModel.description,
                onValueChange = { viewModel.description = it },
                label = { Text("توضیحات") },
                placeholder = { Text("توضیحات") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.counterName,
                onValueChange = {
                    viewModel.counterName = it
                    viewModel.clearError()
                },
                label = { Text("اسم انبار گردان") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.countDate,
                onValueChange = {
                    viewModel.countDate = it
                    viewModel.clearError()
                },
                label = { Text("تاریخ انبارگردانی") },
                placeholder = { Text("1404/05/08") },
                singleLine = true,
                isError = viewModel.error != null,
                modifier = Modifier.fillMaxWidth()
            )

            viewModel.error?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        if (viewModel.save()) {
                            launch {
                                snackbarHostState.showSnackbar(
                                    message = "ذخیره شد",
                                    duration = SnackbarDuration.Short
                                )
                            }
                            delay(900)
                            onBack()
                        }
                    }
                },
                enabled = viewModel.canSave(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("ذخیره")
            }
        }
    }
}

@Composable
private fun CountFields(
    twoUnit: Boolean,
    mainLabel: String,
    subLabel: String,
    mainValue: String,
    onMainChange: (String) -> Unit,
    subValue: String,
    onSubChange: (String) -> Unit
) {
    if (twoUnit) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = mainValue,
                onValueChange = onMainChange,
                label = { Text(mainLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = subValue,
                onValueChange = onSubChange,
                label = { Text(subLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        OutlinedTextField(
            value = mainValue,
            onValueChange = onMainChange,
            label = { Text(mainLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ReadOnlyField(
    label: String,
    value: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        enabled = false,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
