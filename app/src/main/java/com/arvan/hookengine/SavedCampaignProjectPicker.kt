package com.arvan.hookengine

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Reusable local-project selector. Selecting a project passes the same typed
 * brief to the caller; no module needs to re-parse free-form project text.
 */
@Composable
fun SavedCampaignProjectPicker(
    ink: Color,
    muted: Color,
    onProjectSelected: (CampaignProject) -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { CampaignProjectRepository(context) }
    var projects by remember { mutableStateOf(emptyList<CampaignProject>()) }
    var open by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            projects = repository.getAll()
            open = projects.isNotEmpty()
        }
    ) {
        Text(if (projects.isEmpty()) "پروژه‌ای ذخیره نشده" else "بارگذاری پروژه ذخیره‌شده (\${projects.size})", color = ink)
    }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("انتخاب پروژه آفلاین", color = ink) },
            text = {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    projects.forEach { project ->
                        TextButton(onClick = {
                            onProjectSelected(project)
                            open = false
                        }) {
                            Column {
                                Text(project.name, color = ink)
                                Text(project.avatars.joinToString("، ") { it.label }, color = muted)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text("بستن", color = ink) }
            }
        )
    }
}
