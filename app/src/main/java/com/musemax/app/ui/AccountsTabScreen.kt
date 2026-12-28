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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.musemax.app.data.AccountRecord
import com.musemax.app.data.AccountRouting
import com.musemax.app.data.AppSettings
import com.musemax.app.data.ReleaseUpdateInfo
import com.musemax.app.ui.glasmio.GlassQuality
import com.musemax.app.ui.glasmio.glassCardShape
import com.musemax.app.ui.glasmio.musesGlassSurface
import com.musemax.app.ui.theme.AtelierDanger
import com.musemax.app.ui.theme.AtelierOnline
import com.musemax.app.ui.theme.AtelierWarn

/**
 * Full-screen Accounts tab replacing the old left slide-out drawer so the
 * Glasmio bottom navigation bar stays permanently visible.
 */
@Composable
fun AccountsTabScreen(
    accounts: List<AccountRecord>,
    activeAccountId: String?,
    settings: AppSettings,
    locale: UiLocale,
    updateInfo: ReleaseUpdateInfo?,
    onOpenUpdateDialog: () -> Unit,
    onSelectAccount: (AccountRecord) -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (AccountRecord) -> Unit,
    onTogglePin: (AccountRecord) -> Unit,
    onDeleteAccount: (AccountRecord) -> Unit,
    onSwitchBestQuota: () -> Unit,
    onContinueHandoff: () -> Unit,
    onImportBackup: () -> Unit,
) {
    val sortedAccounts = accounts.sortedWith(
        compareByDescending<AccountRecord> { it.pinned }.thenBy { it.createdAtMs },
    )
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
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppLang.tr(locale, "账号容器", "Accounts", "계정", "Аккаунты"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = AppLang.tr(
                            locale,
                            "${accounts.size} 个独立 WebView 容器",
                            "${accounts.size} isolated containers",
                            "독립 컨테이너 ${accounts.size}개",
                            "Изолированных контейнеров: ${accounts.size}",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (updateInfo?.hasUpdate == true) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenUpdateDialog() },
                ) {
                    Text(
                        text = AppLang.tr(
                            locale,
                            "MuseMax 新版本 ${updateInfo.tagName} 可用 · 点击更新",
                            "MuseMax ${updateInfo.tagName} available · Tap to update",
                            "MuseMax ${updateInfo.tagName} 업데이트 가능 · 눌러서 설치",
                            "Доступна версия MuseMax ${updateInfo.tagName} · Нажмите",
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onAddAccount,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(AppLang.tr(locale, "新增账号", "Add Account", "계정 추가", "Добавить"))
                }
                OutlinedButton(
                    onClick = onImportBackup,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(AppLang.tr(locale, "导入备份", "Import", "가져오기", "Импорт"))
                }
            }

            if (sortedAccounts.size >= 2) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onSwitchBestQuota,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppLang.tr(locale, "最佳额度", "Best Quota", "최대 잔여량", "Макс. квота"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onContinueHandoff,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Forward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(AppLang.tr(locale, "跨号续聊", "Continue", "이어서 대화", "Продолжить"), maxLines = 1)
                    }
                }
            }
        }

        if (sortedAccounts.isEmpty()) {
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
                        imageVector = Icons.Outlined.Layers,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = AppLang.tr(locale, "还没有账号容器", "No accounts yet", "계정이 없습니다", "Аккаунтов пока нет"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = AppLang.tr(
                            locale,
                            "点击上方「新增账号」创建首个独立隔离容器，或导入 .musebackup 备份。",
                            "Tap \"Add Account\" above to create your first isolated container or import a .musebackup file.",
                            "위 '계정 추가'를 눌러 첫 번째 독립 컨테이너를 만들거나 .musebackup을 가져오세요.",
                            "Нажмите «Добавить» выше, чтобы создать первый контейнер или импортировать .musebackup.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                items(sortedAccounts, key = { it.id }) { acc ->
                    GlassAccountCard(
                        account = acc,
                        isActive = acc.id == activeAccountId,
                        settings = settings,
                        locale = locale,
                        onSelect = { onSelectAccount(acc) },
                        onEdit = { onEditAccount(acc) },
                        onTogglePin = { onTogglePin(acc) },
                        onDelete = { onDeleteAccount(acc) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassAccountCard(
    account: AccountRecord,
    isActive: Boolean,
    settings: AppSettings,
    locale: UiLocale,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = MaterialTheme.colorScheme.primary
    val quality = GlassQuality.fromKey(settings.glassQuality)
    val remPct = AccountRouting.remainingQuotaPercent(account)
    val usedFraction = remPct?.let { ((100 - it).coerceIn(0, 100)) / 100f }
    val avatarBg = runCatching { Color(android.graphics.Color.parseColor(account.avatarColor)) }.getOrDefault(accent)
    val statusColor = when {
        account.botState == "needs_auth" -> AtelierWarn
        account.authState == "logged_out" -> AtelierDanger
        account.botState == "working" -> accent
        account.authState == "authenticated" || account.authState == "ok" -> AtelierOnline
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .musesGlassSurface(
                shape = glassCardShape(18.dp),
                isDark = isDark,
                accentColor = if (isActive) accent else MaterialTheme.colorScheme.outline,
                reduceTransparency = settings.reduceTransparency,
                glassDiffusion = if (isActive) (settings.glassDiffusion + 0.14f).coerceAtMost(1f) else settings.glassDiffusion,
                quality = quality,
                cornerRadiusDp = 18.dp,
                useElevation = quality == GlassQuality.RICH,
            )
            .clickable { onSelect() }
            .padding(14.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(avatarBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = account.alias.trim().take(1).uppercase().ifEmpty { "M" },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = account.alias,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (account.pinned) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        if (isActive) {
                            Surface(
                                color = accent.copy(alpha = 0.18f),
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = AppLang.tr(locale, "当前", "Active", "활성", "Актив."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = account.email?.takeIf { it.isNotBlank() }
                                ?: account.note.takeIf { it.isNotBlank() }
                                ?: AppLang.tr(locale, "独立隔离容器", "Isolated container", "독립 컨테이너", "Изолированный контейнер"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (remPct != null && usedFraction != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = AppLang.tr(locale, "剩余额度", "Quota remaining", "남은 사용량", "Остаток квоты"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$remPct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            remPct <= 15 -> AtelierDanger
                            remPct >= 60 -> AtelierOnline
                            else -> accent
                        },
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { usedFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = AppLang.tr(locale, "置顶", "Pin", "고정", "Закрепить"),
                        tint = if (account.pinned) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = AppLang.tr(locale, "编辑", "Edit", "편집", "Изменить"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = AppLang.tr(locale, "删除", "Delete", "삭제", "Удалить"),
                        tint = AtelierDanger,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}
