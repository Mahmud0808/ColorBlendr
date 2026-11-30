package com.drdisagree.colorblendr.dev.ui.components.detail

import android.content.ClipData
import android.os.Build
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import com.drdisagree.colorblendr.dev.R
import kotlinx.coroutines.launch

class CopyAction internal constructor(private val onCopy: (String, String) -> Unit) {
    operator fun invoke(value: String, label: String = value) = onCopy(value, label)
}

@Composable
fun rememberCopyAction(): CopyAction {
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, context, scope) {
        CopyAction { value, label ->
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, value)))
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Toast.makeText(context, context.getString(R.string.copied, label), Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}
