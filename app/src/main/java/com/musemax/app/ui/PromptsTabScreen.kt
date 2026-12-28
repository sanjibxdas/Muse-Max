package com.musemax.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.musemax.app.data.AppSettings
import com.musemax.app.data.QuickPromptRecord
import com.musemax.app.data.localizedFor
import com.musemax.app.ui.glasmio.GlassQuality
import com.musemax.app.ui.glasmio.glassCardShape
import com.musemax.app.ui.glasmio.musesGlassSurface
import com.musemax.app.ui.theme.AtelierDanger
import java.util.UUID

/**
 * Full-screen Quick Prompts tab replacing the modal sheet so the
 * Glasmio bottom navigation bar stays permanently visible.
 */
@Composable
fun PromptsTabScreen(
    prompts: List<QuickPromptRecord>,
    settings: AppSettings,
    locale: UiLocale,
    onInsertPrompt: (QuickPromptRecord) -> Unit,
    onSavePrompts: (List<QuickPromptRecord>) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }

    val bg = MaterialTheme.colorScheme.background
    val accent = MaterialTheme.colorScheme.primary
    val isDark = bg.luminance() < 0.5f
    val quality = GlassQuality.fromKey(settings.glassQuality)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (settings.reduceTransparency) {
                        listOf(bg, bg)
                    } else {
                        listOf(
                            bg,
                            accent.copy(alpha = if (isDark) 0.08f else 0.05f).let { tint ->
                                Color(
                                    red = (bg.red * (1f - tint.alpha) + tint.red * tint.alpha).coerceIn(0f, 1f),
                                    green = (bg.green * (1f - tint.alpha) + tint.green * tint.alpha).coerceIn(0f, 1f),
                                    blue = (bg.blue * (1f - tint.alpha) + tint.blue * tint.alpha).coerceIn(0f, 1f),
                                )
                            },
                            bg,
                        )
                    },
                ),
            )
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppLang.tr(locale, "快捷指令", "Quick Prompts", "바로가기 프롬프트", "Быстрые промпты"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = AppLang.tr(
                        locale,
                        "点击任意卡片一键填入当前对话",
                        "Tap any prompt to insert it into your active chat",
                        "카드를 눌러 현재 대화에 바로 입력하세요",
                        "Нажмите, чтобы вставить в активный чат",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = {
                    newLabel = ""
                    newContent = ""
                    showAddDialog = true
                },
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(AppLang.tr(locale, "新建", "New", "새로 만들기", "Новый"))
            }
        }

        if (prompts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 110.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .musesGlassSurface(
                            shape = glassCardShape(20.dp),
                            isDark = isDark,
                            accentColor = accent,
                            reduceTransparency = settings.reduceTransparency,
                            glassDiffusion = settings.glassDiffusion,
                            quality = quality,
                            cornerRadiusDp = 20.dp,
                            useElevation = quality == GlassQuality.RICH,
                        )
                        .padding(24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(38.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = AppLang.tr(locale, "暂无快捷指令", "No prompts yet", "프롬프트가 없습니다", "Промптов пока нет"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 116.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                items(prompts, key = { it.id }) { raw ->
                    val prompt = raw.localizedFor(locale)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .musesGlassSurface(
                                shape = glassCardShape(18.dp),
                                isDark = isDark,
                                accentColor = accent,
                                reduceTransparency = settings.reduceTransparency,
                                glassDiffusion = settings.glassDiffusion,
                                quality = quality,
                                cornerRadiusDp = 18.dp,
                                useElevation = quality == GlassQuality.RICH,
                            )
                            .clickable { onInsertPrompt(prompt) }
                            .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prompt.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = prompt.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = {
                                onSavePrompts(prompts.filterNot { it.id == raw.id })
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = AppLang.tr(locale, "删除", "Delete", "삭제", "Удалить"),
                                    tint = AtelierDanger,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(AppLang.tr(locale, "新建快捷指令", "New Quick Prompt", "새 프롬프트", "Новый промпт")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newLabel,
                        onValueChange = { newLabel = it },
                        label = { Text(AppLang.tr(locale, "标题", "Title", "제목", "Название")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = newContent,
                        onValueChange = { newContent = it },
                        label = { Text(AppLang.tr(locale, "内容", "Prompt text", "내용", "Текст промпта")) },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newLabel.isNotBlank() && newContent.isNotBlank(),
                    onClick = {
                        val added = QuickPromptRecord(
                            id = "qp-${UUID.randomUUID().toString().take(8)}",
                            label = newLabel.trim(),
                            content = newContent.trim(),
                        )
                        onSavePrompts(prompts + added)
                        showAddDialog = false
                    },
                ) {
                    Text(AppLang.tr(locale, "保存", "Save", "저장", "Сохранить"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(AppLang.tr(locale, "取消", "Cancel", "취소", "Отмена"))
                }
            },
        )
    }
}
