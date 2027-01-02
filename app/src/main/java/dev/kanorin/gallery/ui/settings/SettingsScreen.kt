package dev.kanorin.gallery.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.kanorin.gallery.BuildConfig
import dev.kanorin.gallery.R
import dev.kanorin.gallery.settings.AppLanguage
import dev.kanorin.gallery.settings.DeleteChoice
import dev.kanorin.gallery.settings.Settings
import dev.kanorin.gallery.settings.ViewerTransition
import dev.kanorin.gallery.ui.common.BigBarButton
import dev.kanorin.gallery.ui.common.GalleryIcons
import dev.kanorin.gallery.ui.common.descRes
import dev.kanorin.gallery.ui.common.labelRes
import dev.kanorin.gallery.ui.folder.INSIDE_COLUMN_RANGE
import dev.kanorin.gallery.ui.folders.FOLDER_COLUMN_RANGE
import dev.kanorin.gallery.ui.permission.PermissionCard
import dev.kanorin.gallery.ui.permission.PermissionState
import dev.kanorin.gallery.ui.permission.launchAllFilesAccess
import dev.kanorin.gallery.ui.permission.launchManageMedia
import dev.kanorin.gallery.ui.permission.readPermissionState
import dev.kanorin.gallery.ui.theme.GalleryColors
import kotlinx.coroutines.launch

const val SETTINGS_ROUTE = "settings"
const val PERMISSIONS_ROUTE = "settings/permissions"

const val SETTINGS_BACK_TAG = "settings-back"
const val DELETE_ASKS_TAG = "settings-delete-asks"
const val SHOW_HIDDEN_TAG = "settings-show-hidden"
const val PERMISSIONS_ROW_TAG = "settings-permissions"
const val GRID_ALL_TAG = "settings-grid-all"
const val GRID_FOLDERS_TAG = "settings-grid-folders"
const val GRID_INSIDE_TAG = "settings-grid-inside"
const val ALL_FILES_BUTTON_TAG = "permissions-all-files"
const val MANAGE_MEDIA_BUTTON_TAG = "permissions-manage-media"
fun skipTag(seconds: Int) = "settings-skip-$seconds"
fun holdTag(speed: Float) = "settings-hold-$speed"
fun plusTag(stepper: String) = "$stepper-plus"
fun minusTag(stepper: String) = "$stepper-minus"
fun valueTag(stepper: String) = "$stepper-value"

private val TitleStyle = TextStyle(color = GalleryColors.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
private val SectionStyle = TextStyle(color = GalleryColors.Accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
private val RowTitleStyle = TextStyle(color = GalleryColors.Text, fontSize = 15.sp)
private val SubStyle = TextStyle(color = GalleryColors.Muted, fontSize = 12.sp)
private val ChoiceStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
private val ValueStyle = TextStyle(color = GalleryColors.Text, fontSize = 15.sp, textAlign = TextAlign.Center)
private val ChoiceShape = RoundedCornerShape(16.dp)
private val CardShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(settings: Settings, onBack: () -> Unit, onPermissions: () -> Unit) {
    val scope = rememberCoroutineScope()
    val appLanguage by settings.appLanguage.collectAsState(Settings.DEFAULT_LANGUAGE)
    val transition by settings.viewerTransition.collectAsState(Settings.DEFAULT_TRANSITION)
    val skip by settings.skipSeconds.collectAsState(Settings.DEFAULT_SKIP_SECONDS)
    val hold by settings.holdSpeed.collectAsState(Settings.DEFAULT_HOLD_SPEED)
    val choice by settings.rememberedDeleteChoice.collectAsState(null)
    val gridAll by settings.gridAll.collectAsState(Settings.DEFAULT_GRID_ALL)
    val gridFolders by settings.gridFolders.collectAsState(Settings.DEFAULT_GRID_FOLDERS)
    val gridInside by settings.gridInside.collectAsState(Settings.DEFAULT_GRID_INSIDE)
    val showHidden by settings.showHidden.collectAsState(Settings.DEFAULT_SHOW_HIDDEN)

    SettingsFrame(stringResource(R.string.settings_title), onBack) {
        // Language switcher (instant in-app switching)
        Section(stringResource(R.string.settings_language))
        SettingsCard {
            Text(stringResource(R.string.settings_language_desc), style = SubStyle, modifier = Modifier.padding(bottom = 10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { option ->
                    ChoiceChip(
                        label = stringResource(option.labelRes()),
                        selected = appLanguage == option,
                        tag = "settings-lang-${option.name}",
                        onClick = { scope.launch { settings.setAppLanguage(option) } },
                    )
                }
            }
        }

        // Photo viewer swipe transitions
        Section(stringResource(R.string.settings_display))
        SettingsCard {
            Text(stringResource(R.string.settings_viewer_transition), style = RowTitleStyle)
            Text(
                stringResource(transition.descRes()),
                style = SubStyle,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ViewerTransition.entries.forEach { option ->
                    ChoiceChip(
                        label = stringResource(option.labelRes()),
                        selected = transition == option,
                        tag = "settings-transition-${option.name}",
                        onClick = { scope.launch { settings.setViewerTransition(option) } },
                    )
                }
            }
        }

        Section(stringResource(R.string.settings_video))
        SettingsCard {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.settings_skip_double_tap), style = RowTitleStyle, modifier = Modifier.weight(1f))
                Choices(
                    Settings.SKIP_SECONDS_OPTIONS,
                    skip,
                    { stringResource(R.string.settings_seconds, it) },
                    { skipTag(it) },
                ) { scope.launch { settings.setSkipSeconds(it) } }
            }
            CardDivider()
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.settings_hold_speed), style = RowTitleStyle, modifier = Modifier.weight(1f))
                Choices(Settings.HOLD_SPEED_OPTIONS, hold, { speedLabel(it) }, { holdTag(it) }) { scope.launch { settings.setHoldSpeed(it) } }
            }
        }

        Section(stringResource(R.string.settings_delete))
        val remembered = choice
        SettingsCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_delete_asks), style = RowTitleStyle)
                    when (remembered) {
                        DeleteChoice.BIN -> Text(stringResource(R.string.settings_delete_always_bin), style = SubStyle)
                        DeleteChoice.PERMANENT -> Text(stringResource(R.string.settings_delete_always_perm), style = SubStyle)
                        null -> Unit
                    }
                }
                GallerySwitch(
                    checked = remembered == null, enabled = remembered != null, tag = DELETE_ASKS_TAG,
                ) { if (it) scope.launch { settings.setRememberedDeleteChoice(null) } }
            }
        }

        Section(stringResource(R.string.settings_grid))
        SettingsCard {
            Text(stringResource(R.string.settings_default_grid_size), style = RowTitleStyle)
            Text(
                stringResource(R.string.settings_default_grid_desc),
                style = SubStyle,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
            )
            Stepper(stringResource(R.string.settings_grid_all), GRID_ALL_TAG, gridAll, Settings.GRID_ALL_RANGE) {
                scope.launch { settings.setGridAll(it) }
            }
            Stepper(stringResource(R.string.settings_grid_folders), GRID_FOLDERS_TAG, gridFolders, FOLDER_COLUMN_RANGE) {
                scope.launch { settings.setGridFolders(it) }
            }
            Stepper(stringResource(R.string.settings_grid_inside), GRID_INSIDE_TAG, gridInside, INSIDE_COLUMN_RANGE) {
                scope.launch { settings.setGridInside(it) }
            }
        }

        Section(stringResource(R.string.settings_folders))
        SettingsCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.settings_show_hidden), style = RowTitleStyle, modifier = Modifier.weight(1f))
                GallerySwitch(checked = showHidden, enabled = true, tag = SHOW_HIDDEN_TAG) { scope.launch { settings.setShowHidden(it) } }
            }
        }

        Section(stringResource(R.string.settings_permissions))
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onPermissions)
                    .padding(vertical = 4.dp).testTag(PERMISSIONS_ROW_TAG),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_permissions), style = RowTitleStyle, modifier = Modifier.weight(1f))
                Text("›", style = RowTitleStyle.copy(color = GalleryColors.Muted, fontSize = 20.sp))
            }
        }

        Text(
            "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}",
            style = SubStyle,
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            textAlign = TextAlign.Center,
        )
    }
}

/** What "All files access" and "Media management" are now, each with a button that reopens its system page. */
@Composable
fun PermissionsSettingsScreen(
    onBack: () -> Unit,
    readState: (() -> PermissionState)? = null,
    onOpenAllFiles: (() -> Unit)? = null,
    onOpenManageMedia: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val read = readState ?: { readPermissionState(context) }
    val openAllFiles = onOpenAllFiles ?: { launchAllFilesAccess(context) }
    val openManageMedia = onOpenManageMedia ?: { launchManageMedia(context) }
    var state by remember { mutableStateOf(read()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { state = read() }
    val allowed = stringResource(R.string.perm_allowed)
    val notAllowed = stringResource(R.string.perm_not_allowed)
    val openSettings = stringResource(R.string.perm_open_settings)
    SettingsFrame(stringResource(R.string.settings_permissions), onBack) {
        Box(Modifier.padding(16.dp)) {
            PermissionCard(
                text = stringResource(R.string.perm_all_files_status, if (state.allFiles) allowed else notAllowed),
                button = openSettings, onClick = openAllFiles, buttonTag = ALL_FILES_BUTTON_TAG,
            )
        }
        Box(Modifier.padding(horizontal = 16.dp)) {
            PermissionCard(
                text = stringResource(R.string.perm_manage_media_status, if (state.manageMedia) allowed else notAllowed),
                button = openSettings, onClick = openManageMedia, buttonTag = MANAGE_MEDIA_BUTTON_TAG,
            )
        }
    }
}

@Composable
private fun SettingsFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(GalleryColors.Bg)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            BigBarButton(GalleryIcons.Back, stringResource(R.string.action_back), onBack, Modifier.testTag(SETTINGS_BACK_TAG))
            Text(title, style = TitleStyle, modifier = Modifier.padding(start = 6.dp))
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) { content() }
    }
}

@Composable
private fun Section(label: String) {
    Text(label, style = SectionStyle, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp))
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(CardShape)
            .background(GalleryColors.Surface)
            .border(1.dp, GalleryColors.RowDivider, CardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) { content() }
}

@Composable
private fun CardDivider() {
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(GalleryColors.RowDivider))
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) GalleryColors.ChipOn else GalleryColors.Surface2, tween(180), label = "set-chip-bg")
    val fg by animateColorAsState(if (selected) GalleryColors.Accent else GalleryColors.ChipText, tween(180), label = "set-chip-fg")
    Box(
        Modifier
            .clip(ChoiceShape)
            .background(bg)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp)
            .testTag(tag),
    ) {
        Text(label, style = ChoiceStyle.copy(color = fg))
    }
}

/** A segmented control: one chip per option, the current one lit. */
@Composable
private fun <T> Choices(options: List<T>, current: T, label: @Composable (T) -> String, tag: (T) -> String, onPick: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            ChoiceChip(
                label = label(option),
                selected = option == current,
                tag = tag(option),
                onClick = { onPick(option) },
            )
        }
    }
}

@Composable
private fun GallerySwitch(checked: Boolean, enabled: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked, onCheckedChange = onChange, enabled = enabled, modifier = Modifier.testTag(tag),
        colors = SwitchDefaults.colors(
            checkedThumbColor = GalleryColors.OnAccent, checkedTrackColor = GalleryColors.Accent,
            uncheckedThumbColor = GalleryColors.Muted, uncheckedTrackColor = GalleryColors.Surface3,
            uncheckedBorderColor = GalleryColors.CheckboxBorder,
            disabledCheckedThumbColor = GalleryColors.OnAccent, disabledCheckedTrackColor = GalleryColors.ChipOn,
        ),
    )
}

@Composable
private fun Stepper(label: String, tag: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = RowTitleStyle.copy(color = GalleryColors.ChipText), modifier = Modifier.weight(1f))
        StepButton("−", enabled = value > range.first, tag = minusTag(tag)) { onChange(value - 1) }
        Text(value.toString(), style = ValueStyle, modifier = Modifier.widthIn(min = 36.dp).testTag(valueTag(tag)))
        StepButton("+", enabled = value < range.last, tag = plusTag(tag)) { onChange(value + 1) }
    }
}

@Composable
private fun StepButton(glyph: String, enabled: Boolean, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(GalleryColors.Surface2)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, style = RowTitleStyle.copy(color = if (enabled) GalleryColors.Text else GalleryColors.EmptyGlyph, fontSize = 20.sp))
    }
}

// 1.5× / 2× / 3×: whole speeds drop the ".0".
private fun speedLabel(speed: Float) = if (speed % 1f == 0f) "${speed.toInt()}×" else "$speed×"
