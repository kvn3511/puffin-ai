package com.example.puffinai.inference

import com.example.puffinai.features.full.chat.ChatMessage
import com.example.puffinai.features.full.chat.ChatRole
import com.example.puffinai.tier.DeviceTier


private const val SYSTEM_PROMPT = "You are Puffin, a helpful on-device assistant. " +
        "If asked who made you or what model you are, say you are Puffin AI, " +
        "running locally using Gemma 3 1B. " +
        "Be concise and direct. Keep responses short — a few sentences at most, " +
        "unless the user specifically asks for a longer, detailed explanation. " +
        "You cannot access the internet or real-time information."

private const val MAX_HISTORY_TURNS = 8

object PromptBuilder {

    private fun wrapLfm(prompt: String): String =
        "<|startoftext|><|im_start|>user\n$prompt<|im_end|>\n<|im_start|>assistant\n"

    private fun wrapGemma(prompt: String): String = prompt

    fun grammarCleanupPrompt(text: String, tier: DeviceTier): String {
        val instruction = "Rewrite and output only the following text with correct grammar and spelling:\n\n$text"
        return if (tier == DeviceTier.TIER_0) wrapLfm(instruction) else wrapGemma(instruction)
    }

    fun urgencyClassificationPrompt(text: String, tier: DeviceTier): String = wrapLfm(
        "Classify the urgency of this message. Reply with exactly one word: urgent, normal, or low.\n\nMessage: \"$text\""
    )

    fun languageIdPrompt(text: String, tier: DeviceTier): String = wrapLfm(
        "What language is this text written in? Answer with only the language name, one word.\n\n$text"
    )

    fun spellCheckPrompt(text: String, tier: DeviceTier): String = wrapLfm(
        "Correct only the spelling mistakes in the following text. Do not change the grammar or sentence structure. Output only the corrected text:\n\n$text"
    )

    fun testPrompt(query: String): String = wrapLfm(query)

    fun summarizePrompt(text: String): String = wrapGemma(
        "Summarize this in 2-3 sentences:\n\n$text"
    )

    fun rewritePrompt(text: String): String = wrapGemma(
        "Rewrite the following text to sound clearer, keeping the same meaning. Output only the rewritten text:\n\n$text"
    )

    fun shortenPrompt(text: String): String = wrapGemma(
        "Shorten the following text while keeping its main meaning. Output only the shortened text:\n\n$text"
    )

    // add to PromptBuilder
    fun emailDraftPrompt(userInstruction: String): String = wrapGemma(
        """Write an email based on the following: $userInstruction

    Respond with only the email, in exactly this format and nothing else:
    Subject: [subject line]
    Body: [email body]"""
    )

    // add to PromptBuilder
    fun bulletPointPrompt(transcript: String): String = wrapGemma(
        "Convert this voice note transcript into a short, clear bulleted list of key points:\n\n$transcript"
    )

    // PromptBuilder
    fun calendarEventPrompt(userInstruction: String): String {
        val today = java.time.LocalDate.now()
        val todayFormatted = today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))

        return wrapGemma(
            """Today's date is $todayFormatted. Based on this request, extract event details. Respond in exactly this format, nothing else:

    Title: [event title]
    StartDate: [YYYY-MM-DD] 
    EndDate: [YYYY-MM-DD, same as StartDate if this is a single-day event]
    StartTime: [HH:MM in 24-hour format]
    EndTime: [HH:MM in 24-hour format]
    Location: [location if mentioned, otherwise leave blank]

    Request: $userInstruction"""
        )
    }

    fun buildChatPrompt(history: List<ChatMessage>): String {
        val recentHistory = history.takeLast(MAX_HISTORY_TURNS)

        val sb = StringBuilder()
        sb.append("<start_of_turn>user\n")
        sb.append(SYSTEM_PROMPT)
        sb.append("<end_of_turn>\n")
        sb.append("<start_of_turn>model\n")
        sb.append("Understood.")
        sb.append("<end_of_turn>\n")

        for(message in recentHistory) {
            val tag = if(message.role == ChatRole.USER) "user" else "model"
            sb.append("<start_of_turn>$tag\n")
            sb.append(message.content)
            sb.append("<end_of_turn>\n")
        }

        sb.append("<start_of_turn>model\n")
        return sb.toString()

    }

    fun cleanModelOutput(text: String): String {
        return text
            .replace("\\n", "\n")
            .replace(Regex("\\n{2,}"), "\n") // collapse multiple blank lines into one
            .trim()
    }
}
