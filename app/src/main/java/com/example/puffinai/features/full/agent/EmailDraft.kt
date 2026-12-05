package com.example.puffinai.features.full.agent

data class EmailDraft(
    val subject: String,
    val body: String
)

fun parseEmailDraft(raw: String): EmailDraft {
    val text = raw
        .replace("\\n", "\n")
        .replace(Regex("\\*{1,3}"), "")
        .replace(Regex("(?m)(^|\\s)/+(?=\\s|$)"), "$1")
        .lines()
        .filterNot { it.trim().startsWith("Request:", ignoreCase = true) }
        .joinToString("\n")

    val subjectLabel = Regex("(?i)subject\\s*:\\s*").find(text)
    val bodyLabel = Regex("(?i)body\\s*:\\s*").find(text, subjectLabel?.range?.last ?: 0)

    val subjectChunk = when {
        subjectLabel == null -> ""
        bodyLabel != null -> text.substring(subjectLabel.range.last + 1, bodyLabel.range.first)
        else -> text.substring(subjectLabel.range.last + 1)
    }

    var subject = subjectChunk.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    subject = subject.trim('"', '\'', ' ', '/', '-')
    if (subject.length > 80) {
        subject = subject.take(80).substringBeforeLast(' ').trimEnd(',', '.', ' ')
    }
    if (subject.isBlank()) subject = "Draft"

    val bodyText = when {
        bodyLabel != null -> text.substring(bodyLabel.range.last + 1)
        subjectLabel != null -> text.substring(subjectLabel.range.last + 1).lines().drop(1).joinToString("\n")
        else -> text
    }
    val body = bodyText.trim().replace(Regex("\\n{3,}"), "\n\n")

    return EmailDraft(subject, body)
}

