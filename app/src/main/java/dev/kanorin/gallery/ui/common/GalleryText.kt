package dev.kanorin.gallery.ui.common

import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import dev.kanorin.gallery.settings.AppLanguage
import androidx.compose.material3.LocalTextStyle

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

private val arabic = mapOf(
    "Today" to "اليوم", "Yesterday" to "أمس", "This week" to "هذا الأسبوع", "Earlier" to "سابقاً",
    "Last day" to "اليوم الأخير",
    "Search photos" to "البحث في الصور", "Search folders" to "البحث في المجلدات",
    "All" to "الكل", "Grid" to "الشبكة", "New folder" to "مجلد جديد",
    "Settings" to "الإعدادات", "Language" to "اللغة", "App language" to "لغة التطبيق",
    "Video" to "الفيديو", "Skip on double-tap" to "التقديم بالنقر المزدوج", "Hold speed" to "سرعة الضغط المطوّل",
    "Delete" to "الحذف", "Delete asks every time" to "طلب التأكيد عند كل حذف",
    "Always moves to Recycle bin" to "النقل دائماً إلى سلة المحذوفات",
    "Always deletes permanently" to "الحذف نهائياً دائماً",
    "Default grid size" to "حجم الشبكة الافتراضي", "Folders with their own saved size keep it." to "المجلدات التي لها حجم محفوظ ستحتفظ به.",
    "All photos" to "كل الصور", "Folders" to "المجلدات", "Inside a folder" to "داخل مجلد",
    "Show hidden folders" to "إظهار المجلدات المخفية", "Permissions" to "الأذونات",
    "Gallery" to "المعرض", "Back" to "رجوع", "Close" to "إغلاق", "Select all" to "تحديد الكل",
    "Recycle bin" to "سلة المحذوفات", "Recycle bin is empty" to "سلة المحذوفات فارغة",
    "Empty bin" to "إفراغ السلة", "Empty the Recycle bin?" to "هل تريد إفراغ سلة المحذوفات؟",
    "Restore" to "استعادة", "Delete forever" to "حذف نهائياً", "Hidden folders" to "المجلدات المخفية",
    "No hidden folders" to "لا توجد مجلدات مخفية", "Pin" to "تثبيت", "Unpin" to "إلغاء التثبيت",
    "Hide" to "إخفاء", "Unhide" to "إظهار", "Rename" to "إعادة تسمية", "Rename folder" to "إعادة تسمية المجلد",
    "Folder name" to "اسم المجلد", "Create" to "إنشاء", "Cancel" to "إلغاء",
    "Created in Pictures/ on your phone" to "سيتم إنشاؤه داخل Pictures/ في هاتفك",
    "Sort by" to "ترتيب حسب", "Show" to "عرض", "Group by" to "تجميع حسب",
    "SORT BY" to "ترتيب حسب", "SHOW" to "عرض", "GROUP BY" to "تجميع حسب",
    "PLAYBACK SPEED" to "سرعة التشغيل",
    "Day" to "اليوم", "Month" to "الشهر", "Year" to "السنة", "None" to "بدون",
    "Photos" to "الصور", "Videos" to "الفيديوهات", "GIFs" to "صور متحركة GIF",
    "Screenshots" to "لقطات الشاشة", "Favourites" to "المفضلة", "Date taken" to "تاريخ الالتقاط",
    "Date modified" to "تاريخ التعديل", "Name" to "الاسم", "Size" to "الحجم", "Length" to "المدة",
    "newest first ↓" to "الأحدث أولاً ↓", "oldest first ↑" to "الأقدم أولاً ↑",
    "largest first ↓" to "الأكبر أولاً ↓", "smallest first ↑" to "الأصغر أولاً ↑",
    "longest first ↓" to "الأطول أولاً ↓", "shortest first ↑" to "الأقصر أولاً ↑",
    "A to Z ↓" to "أ إلى ي ↓", "Z to A ↑" to "ي إلى أ ↑",
    "Move to Recycle bin" to "نقل إلى سلة المحذوفات",
    "Restore any time within" to "يمكن الاستعادة خلال", "Delete permanently" to "حذف نهائياً",
    "Gone from the phone. Can't be undone" to "سيُحذف من الهاتف نهائياً ولا يمكن التراجع",
    "Remember my choice" to "تذكّر اختياري", "Allow all files access" to "السماح بالوصول إلى كل الملفات",
    "Allow media management" to "السماح بإدارة الوسائط", "Not now" to "ليس الآن",
    "Open settings" to "فتح الإعدادات", "All files access" to "الوصول إلى كل الملفات",
    "Media management" to "إدارة الوسائط", "Allowed" to "مسموح", "Not allowed" to "غير مسموح",
    "Search this folder" to "البحث في هذا المجلد", "Grid size" to "حجم الشبكة",
    "Play" to "تشغيل", "Pause" to "إيقاف مؤقت", "Playback speed" to "سرعة التشغيل",
    "Can't play this video" to "تعذّر تشغيل هذا الفيديو", "File no longer exists" to "الملف لم يعد موجوداً",
    "Camera" to "الكاميرا", "Location hidden by Android" to "تم إخفاء الموقع بواسطة أندرويد",
    "Taken" to "تاريخ الالتقاط", "flash" to "فلاش", "no flash" to "بدون فلاش",
    "Normal" to "عادي", "The SD card isn't available" to "بطاقة الذاكرة غير متاحة",
    "Rotation locked" to "تم قفل تدوير الشاشة", "Rotation unlocked" to "تم إلغاء قفل تدوير الشاشة",
    "Duration" to "المدة", "Resolution" to "الدقة", "Codec" to "الترميز", "Path" to "المسار",
    "Unlock rotation" to "إلغاء قفل التدوير", "Lock rotation" to "قفل التدوير", "Rotate" to "تدوير",
    "Couldn't open it" to "تعذّر فتح العنصر", "Couldn't open the editor" to "تعذّر فتح المحرر",
    "couldn't ask for media location" to "تعذّر طلب إذن موقع الوسائط",
    "More options" to "خيارات إضافية", "Share" to "مشاركة", "Favourite" to "إضافة للمفضلة",
    "Edit" to "تعديل", "More" to "المزيد", "Info" to "معلومات", "Open with" to "فتح باستخدام",
    "Copy to folder" to "نسخ إلى مجلد", "Move to folder" to "نقل إلى مجلد",
    "Select" to "تحديد", "Delete forever?" to "حذف نهائياً؟",
    "Search" to "بحث", "No media found" to "لم يتم العثور على وسائط",
    "Couldn't select the group" to "تعذّر تحديد المجموعة",
    "Couldn't create the folder" to "تعذّر إنشاء المجلد",
    "Couldn't unpin the folder" to "تعذّر إلغاء تثبيت المجلد",
    "Couldn't pin the folder" to "تعذّر تثبيت المجلد",
    "Couldn't unhide the folder" to "تعذّر إظهار المجلد",
    "Couldn't hide the folder" to "تعذّر إخفاء المجلد",
    "Couldn't rename the folder" to "تعذّرت إعادة تسمية المجلد",
    "Couldn't open sharing" to "تعذّر فتح المشاركة",
    "No matching items" to "لا توجد عناصر مطابقة", "No photos yet" to "لا توجد صور بعد",
    "This folder is empty" to "هذا المجلد فارغ",
    "Gallery needs access to all files so it can show every photo and video on your phone." to "يحتاج المعرض إلى الوصول لكل الملفات لعرض الصور والفيديوهات على هاتفك.",
    "Allow media management so deleting and moving doesn't ask every time." to "اسمح بإدارة الوسائط حتى لا يطلب التأكيد كل مرة عند الحذف أو النقل.", "Grid size" to "حجم الشبكة",
    "Hide folder" to "إخفاء المجلد", "Unhide folder" to "إظهار المجلد", "Unhide" to "إظهار",
    "some may take a moment to show" to "قد يستغرق ظهورها لحظات",
    "Sort direction" to "اتجاه الترتيب"
)

fun localizedText(value: String, language: AppLanguage): String {
    if (language != AppLanguage.ARABIC) return value
    arabic[value]?.let { return it }
    if (value.startsWith("Gallery ")) return "المعرض " + value.removePrefix("Gallery ")
    val daysLeft = Regex("""^(\d+) days? left$""").matchEntire(value)
    if (daysLeft != null) return "متبقي ${daysLeft.groupValues[1]} يوم"
    val retention = Regex("""^Restore any time within (\d+) days$""").matchEntire(value)
    if (retention != null) return "يمكن الاستعادة خلال ${retention.groupValues[1]} يوماً"
    val createdFolder = Regex("""^Folder “(.+)” created$""").matchEntire(value)
    if (createdFolder != null) return "تم إنشاء المجلد «${createdFolder.groupValues[1]}»"
    val modified = Regex("""^modified (.+)$""").matchEntire(value)
    if (modified != null) return "تم التعديل ${modified.groupValues[1]}"
    val addTo = Regex("""^Add to (.+)$""").matchEntire(value)
    if (addTo != null) return "إضافة إلى ${addTo.groupValues[1]}"
    val skipBack = Regex("""^Skip back (\d+) s$""").matchEntire(value)
    if (skipBack != null) return "تراجع ${skipBack.groupValues[1]} ثوانٍ"
    val skipForward = Regex("""^Skip forward (\d+) s$""").matchEntire(value)
    if (skipForward != null) return "تقديم ${skipForward.groupValues[1]} ثوانٍ"
    val selected = Regex("""^(\d[\d,]*) selected$""").matchEntire(value)
    if (selected != null) return "تم تحديد ${selected.groupValues[1]}"
    val count = Regex("""^(\d[\d,]*) (item|items)$""").matchEntire(value)
    if (count != null) return "${count.groupValues[1]} عنصر"
    val deleted = Regex("""^Delete ([\d,]+) items?\?$""").matchEntire(value)
    if (deleted != null) return "حذف ${deleted.groupValues[1]} عناصر؟"
    val forever = Regex("""^Delete ([\d,]+) items? forever\?$""").matchEntire(value)
    if (forever != null) return "حذف ${forever.groupValues[1]} عناصر نهائياً؟"
    val duration = Regex("""^(\d+) s$""").matchEntire(value)
    if (duration != null) return "${duration.groupValues[1]} ث"
    val photoVideo = Regex("""^(\d[\d,]*) photos?, (\d[\d,]*) videos?$""").matchEntire(value)
    if (photoVideo != null) return "${photoVideo.groupValues[1]} صور، ${photoVideo.groupValues[2]} فيديو"
    val folderCount = Regex("""^(\d[\d,]*) items? · (.+)$""").matchEntire(value)
    if (folderCount != null) return "${folderCount.groupValues[1]} عنصر · ${folderCount.groupValues[2]}"
    val deleting = Regex("""^Deleting ([\d,]+) of ([\d,]+)…$""").matchEntire(value)
    if (deleting != null) return "جارٍ حذف ${deleting.groupValues[1]} من ${deleting.groupValues[2]}…"
    val restoring = Regex("""^Restoring ([\d,]+) of ([\d,]+)…$""").matchEntire(value)
    if (restoring != null) return "جارٍ استعادة ${restoring.groupValues[1]} من ${restoring.groupValues[2]}…"
    val moving = Regex("""^Moving ([\d,]+) of ([\d,]+)…$""").matchEntire(value)
    if (moving != null) return "جارٍ نقل ${moving.groupValues[1]} من ${moving.groupValues[2]}…"
    val copying = Regex("""^Copying ([\d,]+) of ([\d,]+)…$""").matchEntire(value)
    if (copying != null) return "جارٍ نسخ ${copying.groupValues[1]} من ${copying.groupValues[2]}…"
    val restored = Regex("""^Restored ([\d,]+) items?$""").matchEntire(value)
    if (restored != null) return "تمت استعادة ${restored.groupValues[1]} عنصر"
    val moved = Regex("""^Moved ([\d,]+) items?$""").matchEntire(value)
    if (moved != null) return "تم نقل ${moved.groupValues[1]} عنصر"
    val copied = Regex("""^Copied ([\d,]+) items?$""").matchEntire(value)
    if (copied != null) return "تم نسخ ${copied.groupValues[1]} عنصر"
    val movedToBin = Regex("""^([\d,]+) moved to Recycle bin$""").matchEntire(value)
    if (movedToBin != null) return "تم نقل ${movedToBin.groupValues[1]} إلى سلة المحذوفات"
    val undoFailed = Regex("""^([\d,]+) couldn't be restored — they're in the Recycle bin$""").matchEntire(value)
    if (undoFailed != null) return "تعذّرت استعادة ${undoFailed.groupValues[1]}؛ ما زالت في سلة المحذوفات"
    val deletingForever = Regex("""^([\d,]+) deleted permanently$""").matchEntire(value)
    if (deletingForever != null) return "تم حذف ${deletingForever.groupValues[1]} نهائياً"
    val failed = Regex("""^([\d,]+) couldn't be (deleted|restored|moved|copied)$""").matchEntire(value)
    if (failed != null) {
        val verb = when (failed.groupValues[2]) {
            "deleted" -> "حذفها"
            "restored" -> "استعادتها"
            "moved" -> "نقلها"
            else -> "نسخها"
        }
        return "تعذّر ${verb} (${failed.groupValues[1]})"
    }
    if (" · " in value) return value.split(" · ").joinToString(" · ") { localizedText(it, language) }
    val dateWords = mapOf(
        "Mon" to "الاثنين", "Tue" to "الثلاثاء", "Wed" to "الأربعاء",
        "Thu" to "الخميس", "Fri" to "الجمعة", "Sat" to "السبت", "Sun" to "الأحد",
        "Jan" to "يناير", "Feb" to "فبراير", "Mar" to "مارس", "Apr" to "أبريل",
        "May" to "مايو", "Jun" to "يونيو", "Jul" to "يوليو", "Aug" to "أغسطس",
        "Sep" to "سبتمبر", "Oct" to "أكتوبر", "Nov" to "نوفمبر", "Dec" to "ديسمبر",
    )
    var localized = value
    dateWords.forEach { (english, translated) ->
        localized = localized.replace(Regex("""\b$english\b"""), translated)
    }
    return localized
}

@Composable
fun GalleryText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    style: TextStyle = LocalTextStyle.current,
) {
    MaterialText(
        text = localizedText(text, LocalAppLanguage.current),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        style = style,
    )
}
