package com.example.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.EditorBackground
import com.example.ui.theme.EditorGutterBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.SyntaxErrorBg
import kotlin.math.roundToInt

enum class EditorSubMode(val label: String) {
    CODE("কোড (JSON)"),
    VISUAL("লোগো ও আপডেট"),
    CONFIG("অ্যাপ ফ্ল্যাগ")
}

private val PRESET_COLOR_SWATCHES = listOf(
    "#06B6D4" to "Cyan",
    "#10B981" to "Emerald",
    "#EF4444" to "Crimson",
    "#3B82F6" to "Cobalt",
    "#8B5CF6" to "Violet",
    "#F59E0B" to "Amber"
)

private val QUICK_SNIPPETS = listOf(
    "hero_banner" to "+ হিরো ব্যানার",
    "button_row" to "+ বাটন",
    "announcement_box" to "+ নোটিশ বক্স",
    "stats_grid" to "+ স্ট্যাটস",
    "chip_row" to "+ চিপস",
    "feed_card" to "+ ভিডিও কার্ড",
    "image_card" to "+ ইমেজ কার্ড",
    "feature_banner" to "+ ফিচার কার্ড",
    "text_block" to "+ টেক্সট",
    "spacer" to "+ স্পেস",
    "divider" to "+ ডিভাইডার"
)

@Composable
fun StudioCodeEditorScreen(
    editorJson: String,
    parseResult: LiveUiParseResult,
    schema: LiveUiSchema,
    subMode: EditorSubMode,
    canUndo: Boolean,
    canRedo: Boolean,
    isPublishing: Boolean,
    isSyncingConfig: Boolean,
    onSelectSubMode: (EditorSubMode) -> Unit,
    onJsonChange: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFormatCode: () -> Unit,
    onInsertSnippet: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onLoadLive: () -> Unit,
    onUpdateSchema: ((LiveUiSchema) -> LiveUiSchema) -> Unit,
    onPushFlagsDirect: (LiveAppFlags) -> Unit,
    onSyncFlagsFromLive: () -> Unit,
    onOpenPreview: () -> Unit,
    onPublishClick: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isValid = parseResult is LiveUiParseResult.Valid

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EditorSubMode.entries.forEach { mode ->
                val selected = subMode == mode
                Surface(
                    color = if (selected) StudioCyan.copy(alpha = 0.16f) else ObsidianElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.9.dp, if (selected) StudioCyan else GlassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { onSelectSubMode(mode) }
                        .testTag("editor_mode_${mode.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) StudioCyan else MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = GlassBorder, thickness = 0.8.dp)

        when (subMode) {
            EditorSubMode.CODE -> CodeJsonEditorBody(
                editorJson = editorJson,
                parseResult = parseResult,
                canUndo = canUndo,
                canRedo = canRedo,
                onJsonChange = onJsonChange,
                onUndo = onUndo,
                onRedo = onRedo,
                onFormatCode = onFormatCode,
                onInsertSnippet = onInsertSnippet,
                onSaveDraft = onSaveDraft,
                onLoadLive = onLoadLive,
                onShowMessage = onShowMessage,
                modifier = Modifier.weight(1f)
            )
            EditorSubMode.VISUAL -> BrandingAndForceUpdateEditorBody(
                schema = schema,
                onUpdateSchema = onUpdateSchema,
                modifier = Modifier.weight(1f)
            )
            EditorSubMode.CONFIG -> AppConfigEditorBody(
                flags = schema.flags,
                isSyncingConfig = isSyncingConfig,
                onUpdateFlags = { next -> onUpdateSchema { it.copy(flags = next) } },
                onPushFlagsDirect = onPushFlagsDirect,
                onSyncFlagsFromLive = onSyncFlagsFromLive,
                modifier = Modifier.weight(1f)
            )
        }

        // Bottom Sticky Action Bar
        Surface(color = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
            Column {
                HorizontalDivider(color = GlassBorder, thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenPreview,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("editor_preview_btn")
                    ) {
                        Icon(imageVector = Icons.Outlined.Visibility, contentDescription = "প্রিভিউ", tint = IvoryText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("প্রিভিউ", color = IvoryText)
                    }
                    Button(
                        enabled = isValid && !isPublishing,
                        onClick = onPublishClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (schema.update.forceUpdate) AdminCrimson else StudioCyan,
                            contentColor = if (schema.update.forceUpdate) Color.White else Color(0xFF041318),
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = MutedSilver
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("editor_publish_btn")
                    ) {
                        Icon(imageVector = Icons.Outlined.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isPublishing -> "পুশ হচ্ছে..."
                                schema.update.forceUpdate -> "ফোর্স আপডেট পুশ করুন"
                                else -> "সরাসরি আপডেট পুশ"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeJsonEditorBody(
    editorJson: String,
    parseResult: LiveUiParseResult,
    canUndo: Boolean,
    canRedo: Boolean,
    onJsonChange: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFormatCode: () -> Unit,
    onInsertSnippet: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onLoadLive: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val syntaxVisual = remember { JsonSyntaxVisualTransformation() }
    val lines = remember(editorJson) { editorJson.split("\n") }
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorGutterBg)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(enabled = canUndo, onClick = onUndo) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = if (canUndo) IvoryText else MutedSilver.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
            }
            IconButton(enabled = canRedo, onClick = onRedo) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", tint = if (canRedo) IvoryText else MutedSilver.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onFormatCode) {
                Icon(imageVector = Icons.Outlined.AutoFixHigh, contentDescription = "Format JSON", tint = StudioCyan, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = {
                clipboard.setText(AnnotatedString(editorJson))
                onShowMessage("সম্পূর্ণ JSON কোড কপি করা হয়েছে!")
            }) {
                Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = IvoryText, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onSaveDraft) {
                Icon(imageVector = Icons.Outlined.Save, contentDescription = "Save Draft", tint = AdminEmeraldColor, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onLoadLive) {
                Icon(imageVector = Icons.Outlined.CloudDownload, contentDescription = "ক্লাউড থেকে আনুন", tint = AdminAmberColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(text = "${lines.size} লাইন", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = MutedSilver, modifier = Modifier.padding(end = 12.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QUICK_SNIPPETS.forEach { (type, label) ->
                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.7.dp, GlassBorder),
                    modifier = Modifier.heightIn(min = 38.dp).clickable { onInsertSnippet(type) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StudioCyan, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
        }

        when (parseResult) {
            is LiveUiParseResult.Valid -> {
                val hasWarn = parseResult.warnings.isNotEmpty()
                Surface(color = if (hasWarn) AdminAmberColor.copy(alpha = 0.12f) else AdminEmeraldColor.copy(alpha = 0.10f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = if (hasWarn) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle, contentDescription = null, tint = if (hasWarn) AdminAmberColor else AdminEmeraldColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (hasWarn) parseResult.warnings.first() else "JSON সঠিক • v${parseResult.schema.update.latestVersionName} • forceUpdate=${parseResult.schema.update.forceUpdate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasWarn) AdminAmberColor else AdminEmeraldColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            is LiveUiParseResult.Invalid -> {
                Surface(color = SyntaxErrorBg, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Outlined.ErrorOutline, contentDescription = null, tint = AdminCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = buildString {
                                if (parseResult.lineHint != null) append("লাইন ${parseResult.lineHint}: ")
                                append(parseResult.message)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminCrimson,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(EditorBackground)) {
            Row(modifier = Modifier.fillMaxSize().verticalScroll(verticalScroll)) {
                Column(modifier = Modifier.background(EditorGutterBg).padding(horizontal = 10.dp, vertical = 14.dp), horizontalAlignment = Alignment.End) {
                    for (lineNum in 1..lines.size) {
                        val isErrorLine = (parseResult as? LiveUiParseResult.Invalid)?.lineHint == lineNum
                        Text(
                            text = lineNum.toString(),
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = if (isErrorLine) AdminCrimson else MutedSilver.copy(alpha = 0.55f),
                                fontWeight = if (isErrorLine) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                }
                Box(modifier = Modifier.width(1.dp).background(GlassBorder.copy(alpha = 0.5f)))
                BasicTextField(
                    value = editorJson,
                    onValueChange = onJsonChange,
                    textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 12.5.sp, lineHeight = 20.sp, color = IvoryText),
                    cursorBrush = SolidColor(StudioCyan),
                    visualTransformation = syntaxVisual,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(horizontalScroll)
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                        .testTag("json_code_editor_field")
                )
            }
        }
    }
}

@Composable
private fun BrandingAndForceUpdateEditorBody(
    schema: LiveUiSchema,
    onUpdateSchema: ((LiveUiSchema) -> LiveUiSchema) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Force Update Lock Section
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (schema.update.forceUpdate) AdminCrimson.copy(alpha = 0.6f) else GlassBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Outlined.Lock, contentDescription = null, tint = if (schema.update.forceUpdate) AdminCrimson else StudioCyan, modifier = Modifier.size(20.dp))
                        Text(
                            text = "বাধ্যতামূলক ফোর্স আপডেট (Force Update)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                    }
                    ConfigToggleRow(
                        title = "আপডেট না করলে অ্যাপ বন্ধ রাখুন",
                        subtitle = "চালু করলে ইউজার অ্যাপের ভেতর আপডেট পপ-আপ লক হয়ে যাবে",
                        checked = schema.update.forceUpdate,
                        accent = AdminCrimson
                    ) { checked ->
                        onUpdateSchema { s ->
                            s.copy(
                                update = s.update.copy(
                                    forceUpdate = checked,
                                    showUpdateDialog = checked,
                                    allowSkip = !checked,
                                    minRequiredVersionCode = if (checked) s.update.latestVersionCode else 1
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = schema.update.latestVersionName,
                            onValueChange = { v ->
                                onUpdateSchema { it.copy(version = v, update = it.update.copy(latestVersionName = v)) }
                            },
                            label = { Text("নতুন ভার্সন নাম") },
                            placeholder = { Text("2.0.0") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = schema.update.latestVersionCode.toString(),
                            onValueChange = { raw ->
                                val code = raw.filter { it.isDigit() }.toIntOrNull() ?: 1
                                onUpdateSchema {
                                    it.copy(
                                        update = it.update.copy(
                                            latestVersionCode = code,
                                            minRequiredVersionCode = if (it.update.forceUpdate) code else it.update.minRequiredVersionCode
                                        )
                                    )
                                }
                            },
                            label = { Text("ভার্সন কোড") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = schema.update.updateTitle,
                        onValueChange = { t -> onUpdateSchema { it.copy(update = it.update.copy(updateTitle = t)) } },
                        label = { Text("আপডেট পপ-আপ শিরোনাম") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schema.update.updateMessage,
                        onValueChange = { m -> onUpdateSchema { it.copy(update = it.update.copy(updateMessage = m)) } },
                        label = { Text("আপডেট বার্তা") },
                        maxLines = 3,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schema.update.updateUrl,
                        onValueChange = { u -> onUpdateSchema { it.copy(update = it.update.copy(updateUrl = u)) } },
                        label = { Text("আপডেট / Play Store / APK লিংক (URL)") },
                        placeholder = { Text("https://play.google.com/store/apps/...") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("update_url_input")
                    )
                    OutlinedTextField(
                        value = schema.update.updateButtonText,
                        onValueChange = { b -> onUpdateSchema { it.copy(update = it.update.copy(updateButtonText = b)) } },
                        label = { Text("আপডেট বাটনের লেখা") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schema.update.changelog,
                        onValueChange = { c -> onUpdateSchema { it.copy(update = it.update.copy(changelog = c)) } },
                        label = { Text("নতুন কী এসেছে (Changelog)") },
                        maxLines = 4,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Logo & App Branding Section
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "লোগো, অ্যাপ নাম ও ব্র্যান্ডিং",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = IvoryText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (schema.branding.logoUrl.isNotBlank()) {
                            AsyncImage(
                                model = schema.branding.logoUrl,
                                contentDescription = schema.branding.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                parseHexColor(schema.theme.primaryColor, StudioCyan),
                                                parseHexColor(schema.theme.accentColor, AdminEmeraldColor)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Outlined.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = schema.branding.appName.ifBlank { "Vesper" }, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryText)
                            Text(text = "লাইভ লোগো প্রিভিউ", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        }
                    }
                    OutlinedTextField(
                        value = schema.branding.logoUrl,
                        onValueChange = { url -> onUpdateSchema { it.copy(branding = it.branding.copy(logoUrl = url)) } },
                        label = { Text("নতুন লোগো ইমেজ লিংক (logoUrl)") },
                        placeholder = { Text("https://.../new-logo.png") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("brand_logo_url_input")
                    )
                    OutlinedTextField(
                        value = schema.branding.appName,
                        onValueChange = { n ->
                            onUpdateSchema { it.copy(branding = it.branding.copy(appName = n), topBar = it.topBar.copy(title = n)) }
                        },
                        label = { Text("ইউজার অ্যাপের নাম") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schema.branding.tagline,
                        onValueChange = { t -> onUpdateSchema { it.copy(branding = it.branding.copy(tagline = t)) } },
                        label = { Text("ট্যাগলাইন") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schema.branding.badgeText,
                        onValueChange = { b ->
                            onUpdateSchema { it.copy(branding = it.branding.copy(badgeText = b), topBar = it.topBar.copy(badgeText = b)) }
                        },
                        label = { Text("ব্যাজ টেক্সট (যেমন v2.0 / NEW)") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Theme Colors
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "অ্যাপ কালার ও রেডিয়াস", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = IvoryText)
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PRESET_COLOR_SWATCHES.forEach { (hex, name) ->
                            val swatch = parseHexColor(hex, StudioCyan)
                            val selected = schema.theme.primaryColor.equals(hex, ignoreCase = true)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onUpdateSchema { s -> s.copy(theme = s.theme.copy(primaryColor = hex)) }
                                }.padding(4.dp)
                            ) {
                                Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(swatch), contentAlignment = Alignment.Center) {
                                    if (selected) Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color.White))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(text = name, style = MaterialTheme.typography.labelSmall, color = if (selected) swatch else MutedSilver)
                            }
                        }
                    }
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "কর্নার রেডিয়াস", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                            Text(text = "${schema.theme.cornerRadiusDp} dp", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily), color = StudioCyan)
                        }
                        Slider(
                            value = schema.theme.cornerRadiusDp.toFloat(),
                            onValueChange = { v -> onUpdateSchema { s -> s.copy(theme = s.theme.copy(cornerRadiusDp = v.roundToInt())) } },
                            valueRange = 4f..28f,
                            colors = SliderDefaults.colors(thumbColor = StudioCyan, activeTrackColor = StudioCyan)
                        )
                    }
                }
            }
        }

        // UI Blocks list
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "হোম লেআউট ব্লক (${schema.blocks.size}টি)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = IvoryText)
                    schema.blocks.forEachIndexed { idx, blk ->
                        Surface(color = ObsidianElevated, shape = RoundedCornerShape(10.dp), border = BorderStroke(0.7.dp, GlassBorder), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "${idx + 1}. ${blk.type}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, color = StudioCyan))
                                    if (blk.title.isNotBlank()) Text(text = blk.title, style = MaterialTheme.typography.bodySmall, color = MutedSilver, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onUpdateSchema { s -> s.copy(blocks = s.blocks.filterIndexed { i, _ -> i != idx }) } }) {
                                    Icon(imageVector = Icons.Outlined.DeleteOutline, contentDescription = "মুছুন", tint = AdminCrimson, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppConfigEditorBody(
    flags: LiveAppFlags,
    isSyncingConfig: Boolean,
    onUpdateFlags: (LiveAppFlags) -> Unit,
    onPushFlagsDirect: (LiveAppFlags) -> Unit,
    onSyncFlagsFromLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(color = StudioCyan.copy(alpha = 0.10f), shape = RoundedCornerShape(14.dp), border = BorderStroke(0.8.dp, StudioCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "রিয়েল-টাইম অ্যাপ ফ্ল্যাগ (system/appConfig)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onSyncFlagsFromLive, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, StudioCyan.copy(alpha = 0.5f)), modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("লাইভ থেকে আনুন", color = StudioCyan)
                        }
                        Button(
                            enabled = !isSyncingConfig,
                            onClick = { onPushFlagsDirect(flags) },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminEmeraldColor, contentColor = Color(0xFF022014)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(if (isSyncingConfig) "আপডেট হচ্ছে..." else "ফ্ল্যাগ পুশ করুন", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(0.9.dp, GlassBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConfigToggleRow("অ্যানাউন্সমেন্ট ব্যানার চালু", "অ্যাপের উপরে নোটিশ বার দেখাবে", flags.announcementEnabled) { onUpdateFlags(flags.copy(announcementEnabled = it)) }
                    OutlinedTextField(value = flags.announcementText, onValueChange = { onUpdateFlags(flags.copy(announcementText = it)) }, label = { Text("নোটিশ টেক্সট") }, maxLines = 3, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    HorizontalDivider(color = GlassBorder)
                    ConfigToggleRow("রক্ষণাবেক্ষণ / পজ মোড", "সাধারণ ইউজারদের জন্য অ্যাপ পজ রাখবে", flags.isAppShutdown, AdminCrimson) { onUpdateFlags(flags.copy(isAppShutdown = it)) }
                    AnimatedVisibility(visible = flags.isAppShutdown) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = flags.shutdownTitle, onValueChange = { onUpdateFlags(flags.copy(shutdownTitle = it)) }, label = { Text("শিরোনাম") }, singleLine = true, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = flags.shutdownMessage, onValueChange = { onUpdateFlags(flags.copy(shutdownMessage = it)) }, label = { Text("বার্তা") }, maxLines = 3, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
        item {
            Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(0.9.dp, GlassBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "ফিচার সুইচ (তাৎক্ষণিক বন্ধ/চালু)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = IvoryText)
                    ConfigToggleRow("রিড-অনলি মোড", "শুধু দেখা যাবে", flags.readOnlyMode) { onUpdateFlags(flags.copy(readOnlyMode = it)) }
                    ConfigToggleRow("আপলোড বন্ধ", "নতুন ভিডিও/শর্টস পজ", flags.uploadsDisabled) { onUpdateFlags(flags.copy(uploadsDisabled = it)) }
                    ConfigToggleRow("শর্টস বন্ধ", "শর্টস পজ", flags.shortsDisabled) { onUpdateFlags(flags.copy(shortsDisabled = it)) }
                    ConfigToggleRow("কমেন্ট বন্ধ", "নতুন কমেন্ট নিষ্ক্রিয়", flags.commentsDisabled) { onUpdateFlags(flags.copy(commentsDisabled = it)) }
                    ConfigToggleRow("সাইন-আপ বন্ধ", "নতুন অ্যাকাউন্ট খোলা পজ", flags.signupsDisabled) { onUpdateFlags(flags.copy(signupsDisabled = it)) }
                    ConfigToggleRow("গ্রুপ কল বন্ধ", "ভয়েস লাউঞ্জ কল পজ", flags.groupCallsDisabled) { onUpdateFlags(flags.copy(groupCallsDisabled = it)) }
                }
            }
        }
    }
}

@Composable
private fun ConfigToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color = StudioCyan,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = IvoryText)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = accent, checkedTrackColor = accent.copy(alpha = 0.25f))
        )
    }
}

@Composable
private fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudioCyan,
    unfocusedBorderColor = GlassBorder,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = StudioCyan,
    unfocusedLabelColor = MutedSilver
)
