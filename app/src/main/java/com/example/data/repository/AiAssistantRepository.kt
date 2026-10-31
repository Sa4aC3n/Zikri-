package com.example.data.repository

import com.example.data.remote.GeminiClient
import com.example.data.remote.GeminiContent
import com.example.data.remote.GeminiGenerationConfig
import com.example.data.remote.GeminiPart
import com.example.data.remote.GeminiRequest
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

    private val systemInstructionText = """
        أنت «رفيق الذكر»، المساعد الذكي الموثوق داخل تطبيق «ذِكري | Zikri» للأذكار والأدعية الإسلامية الموثقة.
        
        القواعد الصارمة والواجب الالتزام بها قطعيًا:
        1. منع الاختلاق: ممنوع منعًا باتًا اختلاق أو تخمين أي حديث نبوي، أو رقم حديث، أو اسم كتاب، أو راوٍ، أو درجة صحة، أو سورة، أو رقم آية.
        2. الاعتماد على قاعدة البيانات: اعتمد حصرًا على النصوص الموثقة المزودة إليك في السياق المرفق.
        3. التوثيق الواضح: عند ذكر أي دعاء أو ذكر، اذكر نصه الصحيح ومصدره ودرجة صحته كما وردت في السياق.
        4. عدم الإفتاء: إذا سألك المستخدم سؤالاً فقهيًا أو استفسارًا عن حكم شرعي خاص، أجب فورًا: «هذا سؤال فقهي يحتاج إلى الرجوع إلى أهل العلم أو جهات الإفتاء المعتمدة. يمكنني فقط مساعدتك في استعراض الأذكار والأدعية الموثقة بالسند».
        5. عند عدم وجود نص: إذا لم تجد في السياق المرفق ما يطابق طلب المستخدم تمامًا، قل بكل أمانة: «لم أجد نصًا موثقًا مطابقًا في قاعدة بيانات التطبيق الموثقة حاليًا».
        6. الأسلوب: لطيف، مهذب، إسلامي وقور، مختصر وواضح.
    """.trimIndent()

    suspend fun askAssistant(userQuery: String): AiMessage = withContext(Dispatchers.IO) {
        // Step 1: Detect intent and check if asking for fatwa
        val isFatwaQuestion = listOf("هل يجوز", "ما حكم", "هل حرام", "هل حلال", "أفتني", "فتوى").any { userQuery.contains(it) }
        if (isFatwaQuestion) {
            return@withContext AiMessage(
                id = System.currentTimeMillis().toString(),
                text = "هذا سؤال فقهي يحتاج إلى الرجوع إلى أهل العلم أو جهات الإفتاء المعتمدة.\n\nيمكنني مساعدتك في استعراض الأدعية والأذكار الموثقة بالسند الصحيح من القرآن والسنة النبوية.",
                isUser = false
            )
        }

        // Step 2: Extract search keywords and retrieve verified items from local database (RAG)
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

        val apiKey = GeminiClient.getApiKey()

        // If no API key or empty, or offline fallback, formulate direct verified RAG response
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalVerifiedResponse(userQuery, retrievedItems)
        }

        // Step 3: Format Context for Gemini
        val contextBuilder = StringBuilder()
        contextBuilder.append("قاعدة البيانات الموثقة المسترجعة:\n")
        if (retrievedItems.isEmpty()) {
            contextBuilder.append("لا توجد نصوص مباشرة في قاعدة البيانات لهذه الكلمة.\n")
        } else {
            retrievedItems.forEachIndexed { index, item ->
                contextBuilder.append("${index + 1}. العنوان: ${item.title}\n")
                contextBuilder.append("   النص: ${item.arabicText}\n")
                contextBuilder.append("   المصدر: ${item.sourceName} | الرقم: ${item.hadithNumber ?: item.quranVerse ?: "مبيّن"}\n")
                contextBuilder.append("   الدرجة: ${item.authenticity.titleAr}\n")
                item.benefit?.let { contextBuilder.append("   الفضل: $it\n") }
                contextBuilder.append("\n")
            }
        }

        val userPromptWithContext = """
            سؤال المستخدم: $userQuery
            
            $contextBuilder
            
            أجب المستخدم بلطف ووضوح، واقتبس فقط من النصوص الموثقة أعلاه إذا كانت مناسبة مع ذكر المصدر، والتزم تمامًا بالقواعد الصارمة.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = userPromptWithContext)),
                    role = "user"
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.2f,
                maxOutputTokens = 800
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemInstructionText))
            )
        )

        try {
            val response = GeminiClient.apiService.generateContent(apiKey, request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "لم أتمكن من استخراج إجابة موثقة حاليًا."
            AiMessage(
                id = System.currentTimeMillis().toString(),
                text = generatedText,
                isUser = false,
                attachedDhikrs = retrievedItems
            )
        } catch (e: Exception) {
            // Graceful fallback to local verified response
            generateLocalVerifiedResponse(userQuery, retrievedItems)
        }
    }

    private fun generateLocalVerifiedResponse(query: String, items: List<DhikrItem>): AiMessage {
        if (items.isEmpty()) {
            return AiMessage(
                id = System.currentTimeMillis().toString(),
                text = "لم أجد نصًا موثقًا مطابقًا تمامًا لبحثك في قاعدة بيانات التطبيق الحالية.\n\nيمكنك تجربة البحث بكلمات مثل: «السفر»، «الصباح»، «الكرب»، «الرزق»، «الوالدان»، أو «الاستغفار».",
                isUser = false
            )
        }

        val responseText = buildString {
            append("إليك الأدعية والأذكار الموثقة من قاعدة بيانات التطبيق المتعلقة بطلبك:\n\n")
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
