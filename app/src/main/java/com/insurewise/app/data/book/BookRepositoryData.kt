package com.insurewise.app.data.book

import com.insurewise.app.domain.model.BookChapter
import java.util.Calendar

object BookContentCatalog {
    val chapters: List<BookChapter> = chaptersPart1 + chaptersPart2

    fun chapterById(id: Int): BookChapter =
        chapters.firstOrNull { it.id == id } ?: chapters.first()

    val dailyTips: List<String> = listOf(
        "Compare quotes using annualized total cost—including taxes and installment fees—rather than headline monthly installments.",
        "Keep a cash buffer equal to your deductible in savings before choosing a higher deductible to lower your premium.",
        "Never assume 'full coverage' covers everything: check uninsured motorist, glass, flood, and rental limits explicitly.",
        "Take both wide-angle scene photos (showing lanes and signs) and close-up damage photos after any road incident.",
        "Review your renewal notice 21 to 30 days early so you have calm lead time to compare competing quotes.",
        "Check if your policy excludes paid food delivery or ridesharing before using your car for side income.",
        "Store offline copies of your policy schedule and certificate on your device in case mobile signal drops at the roadside."
    )

    fun tipForToday(): String {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return dailyTips[dayOfYear % dailyTips.size]
    }
}
