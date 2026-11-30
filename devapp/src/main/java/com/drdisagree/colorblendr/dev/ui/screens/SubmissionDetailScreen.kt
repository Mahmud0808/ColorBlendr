package com.drdisagree.colorblendr.dev.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.MatchResult
import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.SimilarityLevel
import com.drdisagree.colorblendr.dev.ui.components.BlockReasonDialog
import com.drdisagree.colorblendr.dev.ui.components.ConfirmDialog
import com.drdisagree.colorblendr.dev.ui.components.EditDetailsDialog
import com.drdisagree.colorblendr.dev.ui.components.detail.ChecksCard
import com.drdisagree.colorblendr.dev.ui.components.detail.ColorInspectorSheet
import com.drdisagree.colorblendr.dev.ui.components.detail.GenerationSection
import com.drdisagree.colorblendr.dev.ui.components.detail.OverridesSection
import com.drdisagree.colorblendr.dev.ui.components.detail.PaletteHero
import com.drdisagree.colorblendr.dev.ui.components.detail.PayloadSheet
import com.drdisagree.colorblendr.dev.ui.components.detail.SectionHeader
import com.drdisagree.colorblendr.dev.ui.components.detail.SimilarThemesSection
import com.drdisagree.colorblendr.dev.ui.components.detail.TechnicalSection
import com.drdisagree.colorblendr.dev.ui.components.detail.animatedItem
import com.drdisagree.colorblendr.dev.ui.components.detail.ToolbarAction
import com.drdisagree.colorblendr.dev.ui.components.detail.authorLabel
import com.drdisagree.colorblendr.dev.ui.components.detail.rememberCopyAction
import com.drdisagree.colorblendr.dev.ui.components.detail.screenContentPadding
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ThemePayloadDecoder
import com.drdisagree.colorblendr.dev.utils.ThemeValidator

@Composable
fun SubmissionDetailScreen(
    item: PendingSubmission,
    matches: List<MatchResult>?,
    publishedAvailable: Boolean,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    onCompare: (MatchResult) -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onBlock: (String) -> Unit,
    onEdit: (String, String, String) -> Unit
) {
    val payload = remember(item.payloadJson) { ThemePayloadDecoder.decode(item.payloadJson) }
    val issues = remember(item.payloadJson, item.name) { ThemeValidator.validate(item) }
    val description = payload?.description?.takeIf { it.isNotBlank() }
    val topMatch = matches?.firstOrNull()?.takeIf { it.isDuplicate }

    var confirmApprove by rememberSaveable { mutableStateOf(false) }
    var confirmReject by rememberSaveable { mutableStateOf(false) }
    var showBlock by rememberSaveable { mutableStateOf(false) }
    var showEdit by rememberSaveable { mutableStateOf(false) }
    var showPayload by rememberSaveable { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var inspectTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var inspectColor by rememberSaveable { mutableStateOf<Int?>(null) }

    val copy = rememberCopyAction()
    val haptics = LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val onInspect: (String, Int) -> Unit = { title, color ->
        inspectTitle = title
        inspectColor = color
    }

    val title = inspectTitle
    val color = inspectColor
    if (title != null && color != null) {
        ColorInspectorSheet(
            title = title,
            color = color,
            onDismiss = {
                inspectTitle = null
                inspectColor = null
            }
        )
    }

    if (showPayload) {
        PayloadSheet(payloadJson = item.payloadJson, onDismiss = { showPayload = false })
    }

    if (showBlock) {
        BlockReasonDialog(
            target = item,
            onDismiss = { showBlock = false },
            onConfirm = { reason ->
                showBlock = false
                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                onBlock(reason)
            }
        )
    }

    if (showEdit) {
        EditDetailsDialog(
            target = item,
            description = payload?.description.orEmpty(),
            onDismiss = { showEdit = false },
            onConfirm = { name, description, author ->
                showEdit = false
                onEdit(name, description, author)
            }
        )
    }

    if (confirmApprove) {
        val duplicateNote = topMatch?.let { match ->
            if (match.level == SimilarityLevel.IDENTICAL) {
                stringResource(
                    R.string.duplicate_warning_exact,
                    match.matchedTheme.name,
                    authorLabel(match.matchedTheme.author)
                )
            } else {
                stringResource(
                    R.string.duplicate_warning,
                    match.percentage,
                    match.matchedTheme.name,
                    authorLabel(match.matchedTheme.author)
                )
            }
        }
        ConfirmDialog(
            title = stringResource(R.string.confirm_approve_title),
            message = listOfNotNull(stringResource(R.string.confirm_approve_message), duplicateNote)
                .joinToString("\n\n"),
            confirmLabel = stringResource(R.string.approve),
            destructive = false,
            onConfirm = {
                confirmApprove = false
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onApprove()
            },
            onDismiss = { confirmApprove = false }
        )
    }

    if (confirmReject) {
        ConfirmDialog(
            title = stringResource(R.string.confirm_reject_title),
            message = stringResource(R.string.confirm_reject_message),
            confirmLabel = stringResource(R.string.reject),
            destructive = true,
            onConfirm = {
                confirmReject = false
                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                onReject()
            },
            onDismiss = { confirmReject = false }
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(text = item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                subtitle = {
                    val meta = stringResource(
                        R.string.submission_meta,
                        stringResource(R.string.by_author, authorLabel(item.author)),
                        DateUtils.getRelativeTimeSpanString(
                            item.created,
                            System.currentTimeMillis(),
                            DateUtils.MINUTE_IN_MILLIS
                        ).toString()
                    )
                    Text(
                        text = if (item.edited) {
                            stringResource(R.string.dot_join, meta, stringResource(R.string.edited))
                        } else {
                            meta
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            painter = rememberVectorPainter(Icons.AutoMirrored.Rounded.ArrowBack),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEdit = true }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            painter = rememberVectorPainter(Icons.Rounded.Edit),
                            contentDescription = stringResource(R.string.edit_details)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Rounded.MoreVert),
                                contentDescription = stringResource(R.string.more_options)
                            )
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            MenuItem(stringResource(R.string.view_payload), Icons.Rounded.Code) {
                                showMenu = false
                                showPayload = true
                            }
                            MenuItem(stringResource(R.string.copy_id), Icons.Rounded.ContentCopy) {
                                showMenu = false
                                copy(item.id)
                            }
                            MenuItem(stringResource(R.string.block_uploader), Icons.Rounded.Block, destructive = true) {
                                showMenu = false
                                showBlock = true
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = screenContentPadding(innerPadding, LocalLayoutDirection.current),
                modifier = Modifier.fillMaxSize()
            ) {
                animatedItem(key = "hero") {
                    PaletteHero(item = item, payload = payload, onInspect = onInspect)
                }

                if (issues.isNotEmpty()) {
                    animatedItem(key = "checks") {
                        ChecksCard(issues = issues, modifier = Modifier.padding(top = 12.dp))
                    }
                }

                if (description != null) {
                    animatedItem(key = "about") {
                        SectionHeader(title = stringResource(R.string.section_about))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                animatedItem(key = "similar") {
                    SectionHeader(title = stringResource(R.string.section_similar))
                    SimilarThemesSection(
                        matches = matches,
                        publishedAvailable = publishedAvailable,
                        onCompare = onCompare
                    )
                }

                if (payload != null) {
                    animatedItem(key = "generation") {
                        SectionHeader(title = stringResource(R.string.section_generation))
                        GenerationSection(payload = payload)
                    }
                }

                if (payload != null && (payload.colorOverrides.isNotEmpty() || payload.tokenOverrides.isNotEmpty())) {
                    animatedItem(key = "overrides") {
                        Spacer(modifier = Modifier.height(28.dp))
                        OverridesSection(payload = payload, onInspect = onInspect)
                    }
                }

                animatedItem(key = "technical") {
                    Spacer(modifier = Modifier.height(12.dp))
                    TechnicalSection(
                        item = item,
                        payload = payload,
                        onViewPayload = { showPayload = true }
                    )
                }
            }

            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = { confirmApprove = true }) {
                        Icon(
                            painter = rememberVectorPainter(Icons.Rounded.Check),
                            contentDescription = stringResource(R.string.approve)
                        )
                    }
                },
                colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .offset(y = -FloatingToolbarDefaults.ScreenOffset)
            ) {
                ToolbarAction(
                    label = stringResource(R.string.preview),
                    icon = Icons.Rounded.Visibility,
                    onClick = onPreview
                )
                FilledTonalButton(
                    onClick = { confirmReject = true },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Icon(
                        painter = rememberVectorPainter(Icons.Rounded.Close),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.reject))
                }
            }
        }
    }
}

@Composable
private fun MenuItem(
    label: String,
    icon: ImageVector,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    val color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(text = label, color = color) },
        leadingIcon = { Icon(painter = rememberVectorPainter(icon), contentDescription = null, tint = color) },
        onClick = onClick
    )
}

@Preview
@Composable
private fun SubmissionDetailScreenPreview() {
    DevTheme {
        SubmissionDetailScreen(
            item = PendingSubmission(
                id = "ocean-breeze-abc123",
                name = "Ocean Breeze",
                author = "DrDisagree",
                device = "a1b2c3d4e5f6",
                created = 1752800000000L,
                seedColor = 0xFF51BDFF.toInt(),
                secondaryColor = 0xFF7C4DFF.toInt(),
                tertiaryColor = 0xFF26A69A.toInt(),
                payloadJson = """
                    {"schemaVersion":1,"description":"Cool ocean tones","style":"TONAL_SPOT",
                    "seedColor":"#51BDFF","colorSpecVersion":2,"accentSaturation":120,
                    "backgroundSaturation":90,"backgroundLightness":100,"pitchBlack":true,
                    "tintText":true,"accurateShades":true}
                """.trimIndent()
            ),
            matches = emptyList(),
            publishedAvailable = true,
            onBack = {},
            onPreview = {},
            onCompare = {},
            onApprove = {},
            onReject = {},
            onBlock = {},
            onEdit = { _, _, _ -> }
        )
    }
}
