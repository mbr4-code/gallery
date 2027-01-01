package dev.kanorin.gallery.ui.common

import dev.kanorin.gallery.settings.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class GalleryTextTest {
    @Test fun englishTextRemainsUnchanged() {
        assertEquals("Settings", localizedText("Settings", AppLanguage.ENGLISH))
    }

    @Test fun commonUiLabelsAreTranslatedToArabic() {
        assertEquals("الإعدادات", localizedText("Settings", AppLanguage.ARABIC))
        assertEquals("سلة المحذوفات", localizedText("Recycle bin", AppLanguage.ARABIC))
        assertEquals("تم تحديد 12", localizedText("12 selected", AppLanguage.ARABIC))
    }

    @Test fun combinedOperationResultsAreTranslated() {
        assertEquals(
            "تم نقل 3 إلى سلة المحذوفات · تعذّر حذفها (1)",
            localizedText("3 moved to Recycle bin · 1 couldn't be deleted", AppLanguage.ARABIC),
        )
    }

    @Test fun datesAndRecycleBinLabelsAreTranslated() {
        assertEquals("الأربعاء, 28 أكتوبر 2026", localizedText("Wed, 28 Oct 2026", AppLanguage.ARABIC))
        assertEquals("متبقي 4 يوم", localizedText("4 days left", AppLanguage.ARABIC))
    }

    @Test fun progressMessagesKeepTheirCounts() {
        assertEquals(
            "جارٍ حذف 12 من 40…",
            localizedText("Deleting 12 of 40…", AppLanguage.ARABIC),
        )
    }
}
