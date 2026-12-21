package com.mohoyek.anbargardani.ui.pending

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingScreen(
    onBack: () -> Unit,
    viewModel: PendingViewModel = hiltViewModel()
) {
    val lines by viewModel.lines.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("شمارش‌های من") },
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
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onBack,
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("کالاها") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    label = { Text("شمارش‌های من") }
                )
            }
        }
    ) { padding ->
        if (lines.isEmpty()) {
            Text(
                text = "موردی ذخیره نشده است",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(lines, key = { it.id }) { line ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = line.nameKala,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "کد: ${line.codeSpeed}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "شمارش ۱: ${line.count1}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    line.count2?.let { c2 ->
                        Text(
                            text = "شمارش ۲: $c2",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    line.description?.let { desc ->
                        Text(
                            text = "توضیحات: $desc",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = formatTimestamp(line.savedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider()
            }
        }
    }
}

private fun formatTimestamp(value: Long): String {
    val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
    return formatter.format(Date(value))
}
