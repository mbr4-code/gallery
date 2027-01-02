package dev.kanorin.gallery.ui.common

import androidx.annotation.StringRes
import dev.kanorin.gallery.R
import dev.kanorin.gallery.logic.SortField
import dev.kanorin.gallery.settings.AppLanguage
import dev.kanorin.gallery.settings.ViewerTransition

@StringRes
fun SortField.titleRes(): Int = when (this) {
    SortField.DATE_TAKEN -> R.string.sort_date_taken
    SortField.DATE_MODIFIED -> R.string.sort_date_modified
    SortField.NAME -> R.string.sort_name
    SortField.SIZE -> R.string.sort_size
    SortField.DURATION -> R.string.sort_duration
}

@StringRes
fun SortField.orderRes(descending: Boolean): Int = when (this) {
    SortField.DATE_TAKEN, SortField.DATE_MODIFIED -> if (descending) R.string.sort_newest_first else R.string.sort_oldest_first
    SortField.NAME -> if (descending) R.string.sort_z_to_a else R.string.sort_a_to_z
    SortField.SIZE -> if (descending) R.string.sort_largest_first else R.string.sort_smallest_first
    SortField.DURATION -> if (descending) R.string.sort_longest_first else R.string.sort_shortest_first
}

@StringRes
fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.lang_system
    AppLanguage.AR -> R.string.lang_ar
    AppLanguage.EN -> R.string.lang_en
}

@StringRes
fun ViewerTransition.labelRes(): Int = when (this) {
    ViewerTransition.SLIDE -> R.string.transition_slide
    ViewerTransition.FADE -> R.string.transition_fade
    ViewerTransition.DEPTH -> R.string.transition_depth
    ViewerTransition.CUBE -> R.string.transition_cube
    ViewerTransition.PARALLAX -> R.string.transition_parallax
    ViewerTransition.STACK -> R.string.transition_stack
}

@StringRes
fun ViewerTransition.descRes(): Int = when (this) {
    ViewerTransition.SLIDE -> R.string.transition_slide_desc
    ViewerTransition.FADE -> R.string.transition_fade_desc
    ViewerTransition.DEPTH -> R.string.transition_depth_desc
    ViewerTransition.CUBE -> R.string.transition_cube_desc
    ViewerTransition.PARALLAX -> R.string.transition_parallax_desc
    ViewerTransition.STACK -> R.string.transition_stack_desc
}
