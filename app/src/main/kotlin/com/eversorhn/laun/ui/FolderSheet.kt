package com.eversorhn.laun.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eversorhn.laun.data.AppInfo
import com.eversorhn.laun.ui.theme.HeadFontFamily
import com.eversorhn.laun.ui.theme.LaunColors
import com.eversorhn.laun.ui.theme.MonoFontFamily

/** Tapping a folder tile (a slot with more than one app) opens this instead of launching. */
@Composable
fun FolderSheet(
    apps: List<AppInfo>,
    immersiveEnabled: Boolean,
    name: String? = null,
    onLaunch: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HideSystemBarsWhileShown(immersiveEnabled)

        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .heightIn(max = 440.dp)
                .background(LaunColors.bg2)
                .border(1.dp, LaunColors.border)
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = (name ?: "FOLDER") + " (${apps.size})",
                color = LaunColors.dim,
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            // More apps than fit: a fade at the cut edge shows the list goes on (a full row used to
            // end exactly at the bottom, so nothing hinted that the folder held more).
            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
            LazyColumn(
                state = listState,
                // 7½ rows (one row ≈ 49 dp): with more apps the 8th row is cut in half, so it's
                // clear at a glance that the list scrolls.
                modifier = Modifier.heightIn(max = 368.dp).drawWithContent {
                    drawContent()
                    val fade = 40.dp.toPx()
                    if (listState.canScrollForward) drawRect(
                        Brush.verticalGradient(listOf(Color.Transparent, LaunColors.bg2), startY = size.height - fade, endY = size.height),
                        topLeft = Offset(0f, size.height - fade), size = Size(size.width, fade)
                    )
                    if (listState.canScrollBackward) drawRect(
                        Brush.verticalGradient(listOf(LaunColors.bg2, Color.Transparent), startY = 0f, endY = fade),
                        size = Size(size.width, fade)
                    )
                }
            ) {
                items(apps, key = { it.packageName }) { app ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLaunch(app)
                                onDismiss()
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = app.label,
                            color = LaunColors.fg,
                            fontFamily = HeadFontFamily,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
