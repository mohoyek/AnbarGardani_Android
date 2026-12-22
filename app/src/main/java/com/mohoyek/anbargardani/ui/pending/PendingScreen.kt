package com.mohoyek.anbargardani.ui.pending

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.util.formatQty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingScreen(
    onBack: () -> Unit,
    onEdit: (idKala: Int, lineId: Long) -> Unit,
    onCount2: (idKala: Int, lineId: Long) -> Unit,
    viewModel: PendingViewModel = hiltViewModel()
) {
    val lines by viewModel.lines.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState()
    var selectedLine by remember { mutableStateOf<CountLineEntity?>(null) }
    var lineToDelete by remember { mutableStateOf<CountLineEntity?>(null) }

    LaunchedEffect(viewModel.submitStatus) {
        if (viewModel.submitStatus == SubmitStatus.SUCCESS) {
            snackbarHostState.showSnackbar("ارسال شد (تست)")
            viewModel.acknowledge()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("لیست شمارش شده") },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (lines.isEmpty()) {
                Text(
                    text = "شمارشی ثبت نشده",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(lines, key = { it.id }) { line ->
                        PendingRow(
                            line = line,
                            onClick = { selectedLine = line }
                        )
                        HorizontalDivider()
                    }
                }
            }

            if (viewModel.submitStatus == SubmitStatus.LOADING) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
            }
        }
    }

    selectedLine?.let { line ->
        ModalBottomSheet(
            onDismissRequest = { selectedLine = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = line.nameKala.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider()
                SheetAction(
                    title = "تایید نهایی و ارسال",
                    icon = Icons.Default.Check,
                    onClick = {
                        selectedLine = null
                        viewModel.submit(line)
                    }
                )
                SheetAction(
                    title = "اصلاح",
                    icon = Icons.Default.Edit,
                    onClick = {
                        selectedLine = null
                        onEdit(line.idKala, line.id)
                    }
                )
                SheetAction(
                    title = "شمارش 2",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        selectedLine = null
                        onCount2(line.idKala, line.id)
                    }
                )
                SheetAction(
                    title = "حذف",
                    icon = Icons.Default.Delete,
                    onClick = {
                        selectedLine = null
                        lineToDelete = line
                    }
                )
            }
        }
    }

    if (viewModel.submitStatus == SubmitStatus.OFFLINE) {
        AlertDialog(
            onDismissRequest = { viewModel.acknowledge() },
            title = { Text("خطا") },
            text = { Text("برای ارسال به شبکه متصل شوید") },
            confirmButton = {
                TextButton(onClick = { viewModel.acknowledge() }) {
                    Text("باشه")
                }
            }
        )
    }

    lineToDelete?.let { line ->
        AlertDialog(
            onDismissRequest = { lineToDelete = null },
            title = { Text("حذف شود؟") },
            text = { Text(line.nameKala.orEmpty()) },
            confirmButton = {
                TextButton(
                    onClick = {
                        lineToDelete = null
                        viewModel.delete(line)
                    }
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { lineToDelete = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun PendingRow(
    line: CountLineEntity,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = line.nameKala.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            StatusBadge(line)
        }

        val firstCount = buildString {
            append("شمارش اول: ")
            append(formatQty(line.count1Main))
            append(" ")
            append(line.vahedMain.orEmpty())
            line.count1Sub?.let { sub ->
                append(" + ")
                append(formatQty(sub))
                append(" ")
                append(line.vahedSub.orEmpty())
            }
        }
        Text(
            text = firstCount.trim(),
            style = MaterialTheme.typography.bodyMedium
        )

        line.count2Main?.let { c2 ->
            val second = buildString {
                append("شمارش دوم: ")
                append(formatQty(c2))
                append(" ")
                append(line.vahedMain.orEmpty())
                line.count2Sub?.let { sub ->
                    append(" + ")
                    append(formatQty(sub))
                    append(" ")
                    append(line.vahedSub.orEmpty())
                }
            }
            Text(
                text = second.trim(),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = line.countDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatusBadge(line: CountLineEntity) {
    val submitted = line.status == "SUBMITTED"
    val background = if (submitted) Color(0xFF2E7D32) else Color(0xFF9E9E9E)
    val label = if (submitted) {
        val sh = line.shFactor?.let { " $it" } ?: ""
        "SUBMITTED$sh"
    } else {
        "DRAFT"
    }
    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun SheetAction(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
