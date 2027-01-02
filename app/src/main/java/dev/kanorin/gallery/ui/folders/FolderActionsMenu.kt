package dev.kanorin.gallery.ui.folders

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.kanorin.gallery.ui.theme.GalleryColors

const val MENU_PIN_TAG = "folder-menu-pin"
const val MENU_HIDE_TAG = "folder-menu-hide"
const val MENU_RENAME_TAG = "folder-menu-rename"

/** Long-press menu of a folder card (spec 5.3). Rename is offered only when [canRename]. Anchored to the composable it sits in. */
@Composable
fun FolderActionsMenu(
    expanded: Boolean,
    pinned: Boolean,
    hidden: Boolean,
    canRename: Boolean,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onHide: () -> Unit,
    onRename: () -> Unit,
) {
    DropdownMenu(expanded, onDismissRequest = onDismiss, containerColor = GalleryColors.Surface2) {
        DropdownMenuItem(
            text = {
                androidx.compose.material3.Text(
                    androidx.compose.ui.res.stringResource(
                        if (pinned) dev.kanorin.gallery.R.string.folder_unpin else dev.kanorin.gallery.R.string.folder_pin,
                    ),
                )
            },
            onClick = onTogglePin,
            modifier = Modifier.testTag(MENU_PIN_TAG),
        )
        DropdownMenuItem(
            text = {
                androidx.compose.material3.Text(
                    androidx.compose.ui.res.stringResource(
                        if (hidden) dev.kanorin.gallery.R.string.folder_unhide else dev.kanorin.gallery.R.string.folder_hide,
                    ),
                )
            },
            onClick = onHide,
            modifier = Modifier.testTag(MENU_HIDE_TAG),
        )
        if (canRename) {
            DropdownMenuItem(
                text = { androidx.compose.material3.Text(androidx.compose.ui.res.stringResource(dev.kanorin.gallery.R.string.folder_rename)) },
                onClick = onRename,
                modifier = Modifier.testTag(MENU_RENAME_TAG),
            )
        }
    }
}
