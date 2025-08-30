package com.codewithrish.expenzo.ui.expensereport

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ExportDialog(
    onDismiss: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Report") },
        text = {
            Text("Choose export format to simulate generating report.")
        },
        confirmButton = {
            TextButton(onClick = {
                onExportCsv()
                onDismiss()
            }) {
                Text("Export CSV")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onExportPdf()
                onDismiss()
            }) {
                Text("Export PDF")
            }
        }
    )
}
