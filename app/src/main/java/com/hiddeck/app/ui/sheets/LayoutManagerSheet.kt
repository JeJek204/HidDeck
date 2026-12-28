package com.hiddeck.app.ui.sheets

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiddeck.app.R
import com.hiddeck.app.data.LayoutRepository
import com.hiddeck.app.ui.components.IconRegistry
import com.hiddeck.app.ui.theme.DeckColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutManagerSheet(
    layoutRepository: LayoutRepository,
    onSelectAndEdit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val layouts by layoutRepository.layouts.collectAsState()
    val selectedId by layoutRepository.selectedLayoutId.collectAsState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var showCreateDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.layouts_title),
                color = scheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_create_blank), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        val raw = clipboard.getText()?.text
                        if (raw.isNullOrBlank()) {
                            Toast.makeText(context, "Буфер обмена пуст", Toast.LENGTH_SHORT).show()
                        } else {
                            layoutRepository.importLayoutJson(raw)
                                .onSuccess {
                                    Toast.makeText(context, "Импортирован: ${it.name}", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                                .onFailure {
                                    Toast.makeText(context, "Невалидный JSON лейаута", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_import_json), fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(layouts, key = { it.id }) { layout ->
                    val isSel = layout.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSel) scheme.primaryContainer else scheme.surfaceContainer)
                            .border(
                                0.8.dp,
                                if (isSel) scheme.primary.copy(alpha = 0.55f) else scheme.outlineVariant,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                layoutRepository.selectLayout(layout.id)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = IconRegistry.get(layout.icon) ?: Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = if (isSel) scheme.onPrimaryContainer else scheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                layout.name,
                                color = if (isSel) scheme.onPrimaryContainer else scheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                stringResource(R.string.layout_meta, layout.widgets.size, layout.columns, layout.rows),
                                color = if (isSel) scheme.onPrimaryContainer.copy(alpha = 0.75f) else scheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = {
                            val json = layoutRepository.exportLayoutJson(layout)
                            clipboard.setText(AnnotatedString(json))
                            Toast.makeText(context, "JSON «${layout.name}» скопирован", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.IosShare, contentDescription = "Экспорт", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = {
                            val copy = layoutRepository.duplicateLayout(layout.id)
                            if (copy != null) {
                                Toast.makeText(context, "Создана копия: ${copy.name}", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Клон", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        if (layouts.size > 1) {
                            IconButton(onClick = { layoutRepository.deleteLayout(layout.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Удалить", tint = DeckColors.RoseDanger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        LayoutPropertiesDialog(
            title = "Новый лейаут",
            initialName = "Мой пульт",
            initialIcon = "star",
            initialCols = 12,
            initialRows = 24,
            onConfirm = { name, icon, cols, rows ->
                val created = layoutRepository.addLayout(name, icon, cols, rows)
                showCreateDialog = false
                onSelectAndEdit(created.id)
                onDismiss()
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
fun LayoutPropertiesDialog(
    title: String,
    initialName: String,
    initialIcon: String,
    initialCols: Int,
    initialRows: Int,
    onConfirm: (name: String, icon: String, cols: Int, rows: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var name by remember { mutableStateOf(initialName) }
    var icon by remember { mutableStateOf(initialIcon) }
    var cols by remember { mutableIntStateOf(initialCols) }
    var rows by remember { mutableIntStateOf(initialRows) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surfaceContainerLow,
        shape = RoundedCornerShape(28.dp),
        title = { Text(title, color = scheme.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Иконка вкладки", color = scheme.onSurfaceVariant, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconRegistry.all.take(12).forEach { (key, vec) ->
                        val picked = icon == key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (picked) scheme.primaryContainer else scheme.surfaceContainer)
                                .clickable { icon = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                vec,
                                contentDescription = key,
                                tint = if (picked) scheme.onPrimaryContainer else scheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Колонки: $cols", color = scheme.onSurface, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { cols = (cols - 1).coerceAtLeast(4) }, shape = CircleShape) { Text("-") }
                        OutlinedButton(onClick = { cols = (cols + 1).coerceAtMost(16) }, shape = CircleShape) { Text("+") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Строки: $rows", color = scheme.onSurface, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { rows = (rows - 1).coerceAtLeast(6) }, shape = CircleShape) { Text("-") }
                        OutlinedButton(onClick = { rows = (rows + 1).coerceAtMost(24) }, shape = CircleShape) { Text("+") }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.ifBlank { "Лейаут" }, icon, cols, rows) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = scheme.primary, contentColor = scheme.onPrimary)
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
