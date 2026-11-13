package com.example.data.repository

import com.example.domain.model.DhikrItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AiMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val attachedDhikrs: List<DhikrItem> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

class AiAssistantRepository(
    private val dhikrRepository: DhikrRepository
) {

    suspend fun askAssistant(userQuery: String): AiMessage = withContext(Dispatchers.IO) {
        // 1. فحص الأسئلة الفقهية وتوجيه المستخدم للجهات المعتمدة (منع الإفتاء بغير علم)
        val isFatwaQuestion = listOf("هل يجوز", "ما حكم", "هل حرام", "هل حلال", "أفتني", "فتوى").any { userQuery.contains(it) }
        if (isFatwaQuestion) {
            return@withContext AiMessage(
                id = System.currentTimeMillis().toString(),
                text = "هذا سؤال فقهي يحتاج إلى الرجوع إلى أهل العلم أو جهات الإفتاء المعتمدة.\n\nتطبيق ذِكري يعمل محليًا بالكامل بدون اتصال بالإنترنت، ويمكنني مساعدتك في استعراض الأدعية والأذكار النبوية الموثقة بالسند الصحيح من القرآن وصحيح السنة.",
                isUser = false
            )
        }

        // 2. البحث الدلالي في قاعدة البيانات المحلية (Offline RAG)
        val cleanQuery = userQuery.replace(Regex("[؟?,.!،]"), " ").trim()
        val searchTokens = cleanQuery.split(" ").filter { it.length > 2 }
        val retrievedItems = mutableListOf<DhikrItem>()

        for (token in searchTokens) {
            val matches = dhikrRepository.searchForRag(token)
            for (m in matches) {
                if (retrievedItems.none { it.id == m.id }) {
                    retrievedItems.add(m)
                }
            }
            if (retrievedItems.size >= 5) break
        }

        if (retrievedItems.isEmpty()) {
            val allMatches = dhikrRepository.searchForRag(cleanQuery)
            retrievedItems.addAll(allMatches.take(5))
        }

        // 3. صياغة الرد الموثق محليًا بنسبة 100% دون أي اتصال شبكي أو سحابي
        return@withContext generateLocalVerifiedResponse(userQuery, retrievedItems)
    }

    private fun generateLocalVerifiedResponse(query: String, items: List<DhikrItem>): AiMessage {
        if (items.isEmpty()) {
            return AiMessage(
                id = System.currentTimeMillis().toString(),
                text = "لم أجد نصًا موثقًا مطابقًا تمامًا لبحثك في قاعدة بيانات التطبيق المحلية.\n\nتطبيق ذِكري يعمل بالكامل محليًا دون إنترنت حفاظًا على خصوصيتك وأمانتك الشرعية. يمكنك البحث عن كلمات مثل: «السفر»، «الصباح»، «الكرب»، «الرزق»، «الوالدان»، أو «الاستغفار».",
                isUser = false
            )
        }

        val responseText = buildString {
            append("إليك ما وُثّق في قاعدة بيانات التطبيق المحلية من كتاب الله وسنة نبيه ﷺ وأدعية الكتب المعتمدة:\n\n")
            items.take(3).forEachIndexed { idx, item ->
                append("${idx + 1}. **${item.title}**\n")
                append("«${item.arabicText}»\n\n")
                append("📖 **المصدر:** ${item.sourceName}")
                item.hadithNumber?.let { append(" (رقم: $it)") }
                item.quranVerse?.let { append(" (${item.quranSurah} آية $it)") }
                append(" | 🟢 **الدرجة:** ${item.authenticity.titleAr}\n")
                item.benefit?.let { append("✨ **الفضل:** $it\n") }
                append("\n")
            }
        }

        return AiMessage(
            id = System.currentTimeMillis().toString(),
            text = responseText,
            isUser = false,
            attachedDhikrs = items
        )
    }
}
