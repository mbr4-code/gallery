package dev.kanorin.gallery.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kanorin.gallery.R
import dev.kanorin.gallery.logic.GroupBy
import dev.kanorin.gallery.logic.MediaFilter
import dev.kanorin.gallery.logic.ShowChip
import dev.kanorin.gallery.logic.SortField
import dev.kanorin.gallery.logic.SortText
import dev.kanorin.gallery.ui.common.GalleryIcons
import dev.kanorin.gallery.ui.common.orderRes
import dev.kanorin.gallery.ui.common.titleRes
import dev.kanorin.gallery.ui.theme.GalleryColors

fun sortTag(field: SortField) = "sheet-sort-${field.name}"
const val SORT_ORDER_TAG = "sheet-sort-order"
fun chipTag(chip: ShowChip) = "sheet-chip-${chip.name}"
fun groupTag(by: GroupBy) = "sheet-group-${by.name}"
const val BIN_ROW_TAG = "sheet-row-bin"
const val HIDDEN_ROW_TAG = "sheet-row-hidden"
const val SETTINGS_ROW_TAG = "sheet-row-settings"

private val HeadingStyle = TextStyle(color = GalleryColors.Muted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
private val OptionStyle = TextStyle(color = GalleryColors.Text, fontSize = 14.sp)
private val SideStyle = TextStyle(color = GalleryColors.Muted, fontSize = 12.sp)
private val ChipStyle = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
private val SegStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
private val SheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val CardShape = RoundedCornerShape(16.dp)
private val SortFields = listOf(SortField.DATE_TAKEN, SortField.DATE_MODIFIED, SortField.NAME, SortField.SIZE, SortField.DURATION)
private val GroupLabels = listOf(
    GroupBy.DAY to R.string.group_day,
    GroupBy.MONTH to R.string.group_month,
    GroupBy.YEAR to R.string.group_year,
    GroupBy.NONE to R.string.group_none,
)
private val ChipLabels = listOf(
    ShowChip.PHOTOS to R.string.chip_photos,
    ShowChip.VIDEOS to R.string.chip_videos,
    ShowChip.GIFS to R.string.chip_gifs,
    ShowChip.SCREENSHOTS to R.string.chip_screenshots,
    ShowChip.FAVOURITES to R.string.chip_favourites,
)

/** The sheet behind the pill's menu button (spec 5.4), fully localized with grouped card styling. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MenuSheet(
    filter: MediaFilter,
    binCount: Int?,
    hiddenCount: Int?,
    onSort: (SortField) -> Unit,
    onFlipOrder: () -> Unit,
    onChip: (ShowChip, Boolean) -> Unit,
    onGroup: (GroupBy) -> Unit,
    onBin: () -> Unit,
    onHiddenFolders: () -> Unit,
    onSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = GalleryColors.Surface,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = {
            Box(Modifier.padding(vertical = 10.dp).size(width = 40.dp, height = 4.dp).clip(CircleShape).background(GalleryColors.SheetGrab))
        },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 22.dp)) {
            Heading(stringResource(R.string.menu_sort_by), first = true)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(GalleryColors.Surface2.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                SortFields.forEach { field ->
                    val on = filter.sort == field
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .selectable(on, role = Role.RadioButton, onClick = { onSort(field) })
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .testTag(sortTag(field)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RadioDot(on)
                        Text(stringResource(field.titleRes()), style = OptionStyle)
                        Spacer(Modifier.weight(1f))
                        val orderText = stringResource(
                            field.orderRes(if (on) filter.descending else SortText.defaultDescending(field)),
                        )
                        Text(
                            orderText,
                            style = SideStyle.copy(color = if (on) GalleryColors.Accent else GalleryColors.Muted),
                            modifier = if (on) {
                                Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onFlipOrder)
                                    .background(GalleryColors.ChipOn.copy(alpha = 0.5f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp).testTag(SORT_ORDER_TAG)
                            } else {
                                Modifier.alpha(0f).clearAndSetSemantics {}.padding(horizontal = 8.dp, vertical = 4.dp)
                            },
                        )
                    }
                }
            }

            Heading(stringResource(R.string.menu_show))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                ChipLabels.forEach { (chip, labelRes) ->
                    ShowChipView(stringResource(labelRes), filter.isOn(chip), chipTag(chip), enabled = !filter.isLastKindOn(chip)) { onChip(chip, it) }
                }
            }

            Heading(stringResource(R.string.menu_group_by))
            val groupable = filter.sort == SortField.DATE_TAKEN || filter.sort == SortField.DATE_MODIFIED
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(GalleryColors.Surface2).padding(4.dp)) {
                GroupLabels.forEach { (by, labelRes) ->
                    val on = filter.effectiveGroupBy == by
                    val bg by animateColorAsState(if (on) GalleryColors.Surface3 else Color.Transparent, tween(180), label = "group-bg")
                    val textColor by animateColorAsState(if (on) GalleryColors.Text else GalleryColors.Muted, tween(180), label = "group-fg")
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .alpha(if (groupable) 1f else 0.4f)
                            .selectable(on, enabled = groupable, role = Role.RadioButton, onClick = { onGroup(by) })
                            .padding(vertical = 8.dp)
                            .testTag(groupTag(by)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(stringResource(labelRes), style = SegStyle.copy(color = textColor))
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            val itemWord = stringResource(if (binCount == 1) R.string.item_singular else R.string.item_plural)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(GalleryColors.Surface2.copy(alpha = 0.7f)),
            ) {
                MenuRow(
                    GalleryIcons.Trash,
                    stringResource(R.string.menu_recycle_bin),
                    binCount?.let { "$it $itemWord" } ?: "",
                    BIN_ROW_TAG,
                    showDivider = false,
                    onClick = onBin,
                )
                MenuRow(
                    GalleryIcons.EyeOff,
                    stringResource(R.string.menu_hidden_folders),
                    hiddenCount?.toString() ?: "",
                    HIDDEN_ROW_TAG,
                    showDivider = true,
                    onClick = onHiddenFolders,
                )
                MenuRow(
                    GalleryIcons.Gear,
                    stringResource(R.string.menu_settings),
                    "",
                    SETTINGS_ROW_TAG,
                    showDivider = true,
                    onClick = onSettings,
                )
            }
        }
    }
}

@Composable
private fun Heading(text: String, first: Boolean = false) {
    Text(text, style = HeadingStyle, modifier = Modifier.padding(top = if (first) 4.dp else 16.dp, bottom = 8.dp, start = 4.dp))
}

@Composable
private fun RadioDot(on: Boolean) {
    val border by animateColorAsState(if (on) GalleryColors.Accent else GalleryColors.CheckboxBorder, tween(180), label = "radio-border")
    val dotSize by animateDpAsState(if (on) 8.dp else 0.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "radio-dot")
    Box(
        Modifier.size(18.dp).border(2.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (dotSize > 0.dp) Box(Modifier.size(dotSize).clip(CircleShape).background(GalleryColors.Accent))
    }
}

@Composable
private fun ShowChipView(label: String, on: Boolean, tag: String, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val bg by animateColorAsState(if (on) GalleryColors.ChipOn else GalleryColors.Surface2, tween(180), label = "chip-bg")
    val fg by animateColorAsState(if (on) GalleryColors.Accent else GalleryColors.ChipText, tween(180), label = "chip-fg")
    Box(
        Modifier.clip(RoundedCornerShape(16.dp))
            .background(bg)
            .alpha(if (enabled) 1f else 0.4f)
            .toggleable(on, enabled = enabled, role = Role.Checkbox, onValueChange = onChange)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(tag),
    ) {
        val style = ChipStyle.copy(color = fg)
        Row {
            Text("✓ ", style = style, modifier = Modifier.alpha(if (on) 1f else 0f).clearAndSetSemantics {})
            Text(label, style = style)
        }
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    label: String,
    side: String,
    tag: String,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).testTag(tag)) {
        if (showDivider) Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(1.dp).background(GalleryColors.RowDivider))
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = GalleryColors.Text, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, style = OptionStyle)
            Spacer(Modifier.weight(1f))
            if (side.isNotEmpty()) {
                Text(side, style = SideStyle, modifier = Modifier.padding(end = 6.dp))
            }
            Text("›", style = SideStyle.copy(fontSize = 18.sp))
        }
    }
}
