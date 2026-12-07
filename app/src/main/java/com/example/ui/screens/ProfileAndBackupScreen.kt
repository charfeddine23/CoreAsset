package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.SessionState
import com.example.data.local.EquipmentLogEntity
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipSecondaryPillButton
import com.example.ui.components.EquipTopHeader
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileAndBackupScreen(
    sessionState: SessionState,
    totalCategories: Int,
    totalDepartments: Int,
    totalEquipment: Int,
    recentLogs: List<EquipmentLogEntity>,
    onLinkGuestAccount: () -> Unit,
    onSignOut: () -> Unit,
    onExportJsonClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    onImportXlsxClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val sectionSpacing = dimensionResource(R.dimen.section_spacing)
    val gridSpacing = dimensionResource(R.dimen.grid_spacing)
    val bottomPad = dimensionResource(R.dimen.bottom_list_padding)

    AuroraBackdrop(modifier = modifier) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)
            val isWide = widthClass != AdaptiveWidthClass.COMPACT

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomPad),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
                item {
                    EquipTopHeader(
                        title = "الحساب والنسخ الاحتياطي",
                        subtitle = "Profile, Backup & Offline Storage",
                        leadingBadgeIcon = Icons.Rounded.Person
                    )
                }

                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                            ) {
                                SessionProfileCard(
                                    sessionState = sessionState,
                                    onLinkGuestAccount = onLinkGuestAccount,
                                    onSignOut = onSignOut
                                )
                                BackupStorageCard(
                                    totalCategories = totalCategories,
                                    totalDepartments = totalDepartments,
                                    totalEquipment = totalEquipment,
                                    onImportXlsxClick = onImportXlsxClick,
                                    onExportJsonClick = onExportJsonClick,
                                    onImportJsonClick = onImportJsonClick
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                            ) {
                                DeveloperAttributionCard()
                                AuditLogSectionHeader()
                                if (recentLogs.isEmpty()) {
                                    EmptyAuditLogCard()
                                } else {
                                    recentLogs.take(15).forEach { log ->
                                        AuditLogCard(log = log, dateFormatter = dateFormatter)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        SessionProfileCard(
                            sessionState = sessionState,
                            onLinkGuestAccount = onLinkGuestAccount,
                            onSignOut = onSignOut,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                    item {
                        BackupStorageCard(
                            totalCategories = totalCategories,
                            totalDepartments = totalDepartments,
                            totalEquipment = totalEquipment,
                            onImportXlsxClick = onImportXlsxClick,
                            onExportJsonClick = onExportJsonClick,
                            onImportJsonClick = onImportJsonClick,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                    item {
                        DeveloperAttributionCard(
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                    item {
                        AuditLogSectionHeader(
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                    if (recentLogs.isEmpty()) {
                        item {
                            EmptyAuditLogCard(
                                modifier = Modifier.padding(horizontal = horizontalPad)
                            )
                        }
                    } else {
                        items(recentLogs.take(20), key = { "recent_log_${it.id}" }) { log ->
                            AuditLogCard(
                                log = log,
                                dateFormatter = dateFormatter,
                                modifier = Modifier.padding(horizontal = horizontalPad)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionProfileCard(
    sessionState: SessionState,
    onLinkGuestAccount: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardPad = dimensionResource(R.dimen.card_padding_large)
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius_large),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(cardPad)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(EquipColors.PrimaryGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = when (sessionState) {
                                is SessionState.Authenticated -> sessionState.displayName
                                is SessionState.Guest -> "وضع الضيف • Guest Mode"
                                else -> "Session"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (sessionState) {
                                is SessionState.Authenticated -> sessionState.email
                                is SessionState.Guest -> "تخزين محلي فوري • Local Room Scope"
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.TextMuted
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (sessionState.isGuestMode) EquipColors.MaintenanceBg else EquipColors.OperationalBg
                ) {
                    Text(
                        text = if (sessionState.isGuestMode) "Guest" else "Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sessionState.isGuestMode) EquipColors.MaintenanceFg else EquipColors.OperationalFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (sessionState is SessionState.Authenticated && sessionState.departmentNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "الدور / القسم: ${sessionState.departmentNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EquipColors.VioletDeep,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (sessionState.isGuestMode) {
                EquipPrimaryPillButton(
                    text = "إنشاء / ربط حساب الآن • Link Account",
                    icon = Icons.Rounded.PersonAdd,
                    onClick = onLinkGuestAccount,
                    modifier = Modifier.testTag("profile_link_account_btn")
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            EquipSecondaryPillButton(
                text = if (sessionState.isGuestMode) "العودة لشاشة الدخول • Switch User" else "تسجيل الخروج • Sign Out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                onClick = onSignOut,
                modifier = Modifier.testTag("profile_sign_out_btn")
            )
        }
    }
}

@Composable
private fun BackupStorageCard(
    totalCategories: Int,
    totalDepartments: Int,
    totalEquipment: Int,
    onImportXlsxClick: () -> Unit,
    onExportJsonClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardPad = dimensionResource(R.dimen.card_padding_large)
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius_large),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(cardPad),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EquipColors.SoftVioletChip),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = EquipColors.VioletPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "قاعدة البيانات والنسخ الاحتياطي",
                        style = MaterialTheme.typography.titleMedium,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Room WAL Mode • $totalCategories فئات • $totalDepartments أقسام • $totalEquipment جهاز",
                        style = MaterialTheme.typography.bodySmall,
                        color = EquipColors.TextMuted
                    )
                }
            }

            EquipPrimaryPillButton(
                text = "استيراد ملف Excel (.xlsx) • Import Workbook",
                icon = Icons.Rounded.TableChart,
                onClick = onImportXlsxClick,
                modifier = Modifier.testTag("profile_import_xlsx_btn")
            )

            EquipSecondaryPillButton(
                text = "تصدير نسخة JSON • Export Backup",
                icon = Icons.Rounded.Download,
                onClick = onExportJsonClick,
                modifier = Modifier.testTag("profile_export_json_btn")
            )

            EquipSecondaryPillButton(
                text = "استعادة نسخة JSON • Import Backup",
                icon = Icons.Rounded.UploadFile,
                onClick = onImportJsonClick,
                modifier = Modifier.testTag("profile_import_json_btn")
            )
        }
    }
}

@Composable
private fun DeveloperAttributionCard(
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(EquipColors.PrimaryGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Developed by Charfeddine Ka",
                    style = MaterialTheme.typography.titleSmall,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Offline-First Room (WAL) • Firebase-Ready Auth Architecture",
                    style = MaterialTheme.typography.bodySmall,
                    color = EquipColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun AuditLogSectionHeader(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = EquipColors.VioletPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "سجل التغييرات الأخير • Recent Audit Log",
            style = MaterialTheme.typography.titleMedium,
            color = EquipColors.TextInk,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyAuditLogCard(
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "لا توجد حركات مسجلة بعد • No equipment history recorded yet",
            style = MaterialTheme.typography.bodySmall,
            color = EquipColors.TextMuted,
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))
        )
    }
}

@Composable
private fun AuditLogCard(
    log: EquipmentLogEntity,
    dateFormatter: SimpleDateFormat,
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(
        cornerRadius = 18.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${log.actionType.labelAr} • ${log.actionType.labelEn}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                val detail = buildString {
                    if (log.fromValue.isNotBlank()) append("${log.fromValue} → ")
                    append(log.toValue)
                    if (log.note.isNotBlank()) append(" (${log.note})")
                }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = EquipColors.TextMuted
                )
            }
            Text(
                text = dateFormatter.format(Date(log.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = EquipColors.VioletPrimary
            )
        }
    }
}
