package dev.kanorin.gallery.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kanorin.gallery.R
import dev.kanorin.gallery.ui.theme.GalleryColors

enum class MainMode { ALL, FOLDERS }

const val PILL_MENU_TAG = "pill-menu"

private val PillShape = RoundedCornerShape(24.dp)
private val QueryStyle = TextStyle(color = GalleryColors.Text, fontSize = 14.sp, textDirection = TextDirection.Content)
private val PlaceholderStyle = QueryStyle.copy(color = GalleryColors.Muted)
private val ModeStyle = TextStyle(color = GalleryColors.Text, fontSize = 12.sp)

/**
 * Clean floating search pill: `[ 🔍 search input (✕) | mode | ⋮ ]`.
 * Keeps the outer chrome consistently structured so the 3-dots menu stays firmly on the right
 * and the search icon on the left in both Arabic and English, while text input flows naturally
 * by content direction (`TextDirection.Content`).
 */
@Composable
fun SearchPill(
    mode: MainMode,
    query: String,
    onQuery: (String) -> Unit,
    onToggleMode: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(PillShape)
                .background(GalleryColors.Surface2)
                .border(1.dp, GalleryColors.PillDivider.copy(alpha = 0.4f), PillShape)
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QueryField(mode, query, onQuery, Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(width = 1.dp, height = 22.dp).background(GalleryColors.PillDivider.copy(alpha = 0.7f)))
            Spacer(Modifier.width(8.dp))
            ModeButton(mode, onToggleMode)
            Spacer(Modifier.width(2.dp))
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onMenu)
                    .testTag(PILL_MENU_TAG),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    GalleryIcons.Dots,
                    contentDescription = stringResource(R.string.menu),
                    tint = GalleryColors.Text,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun QueryField(mode: MainMode, query: String, onQuery: (String) -> Unit, modifier: Modifier) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(GalleryIcons.Search, contentDescription = null, tint = GalleryColors.Muted, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            textStyle = QueryStyle,
            cursorBrush = SolidColor(GalleryColors.Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide(); focus.clearFocus(force = true) }),
            modifier = Modifier.weight(1f),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(if (mode == MainMode.ALL) R.string.search_photos else R.string.search_folders),
                            style = PlaceholderStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    field()
                }
            },
        )
        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.7f),
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = { onQuery("") }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    GalleryIcons.Close,
                    contentDescription = stringResource(R.string.action_clear),
                    tint = GalleryColors.Muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ModeButton(mode: MainMode, onToggleMode: () -> Unit) {
    Row(
        Modifier
            .height(34.dp)
            .defaultMinSize(minWidth = 36.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(GalleryColors.Surface3)
            .clickable(role = Role.Button, onClick = onToggleMode)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.85f)) },
            label = "mode-toggle",
        ) { target ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    if (target == MainMode.ALL) GalleryIcons.Grid else GalleryIcons.Folder,
                    contentDescription = null,
                    tint = GalleryColors.Text,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    stringResource(if (target == MainMode.ALL) R.string.mode_all else R.string.mode_folders),
                    style = ModeStyle,
                    maxLines = 1,
                )
            }
        }
    }
}
