package com.mohoyek.anbargardani.ui.select

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectScreen(
    onContinue: () -> Unit,
    viewModel: SelectViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "انتخاب شرکت، سال و انبار",
            style = MaterialTheme.typography.titleLarge
        )

        OptionDropdown(
            label = "شرکت",
            options = viewModel.companies,
            selected = viewModel.company,
            enabled = true,
            onSelect = viewModel::selectCompany
        )

        OptionDropdown(
            label = "سال مالی",
            options = viewModel.years,
            selected = viewModel.year,
            enabled = viewModel.company != null,
            onSelect = viewModel::selectYear
        )

        OptionDropdown(
            label = "انبار",
            options = viewModel.warehouses,
            selected = viewModel.warehouse,
            enabled = viewModel.year != null,
            onSelect = viewModel::selectWarehouse
        )

        Button(
            onClick = { viewModel.onContinue(onContinue) },
            enabled = viewModel.canContinue(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("ادامه")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionDropdown(
    label: String,
    options: List<SelectOption>,
    selected: SelectOption?,
    enabled: Boolean,
    onSelect: (SelectOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isOpen = expanded && enabled

    ExposedDropdownMenuBox(
        expanded = isOpen,
        onExpandedChange = { if (enabled) expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.label.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            placeholder = { Text("انتخاب کنید") },
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isOpen) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
        )
        ExposedDropdownMenu(
            expanded = isOpen,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
