package com.kanyun.llama.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier
) {
    val annotatedString = buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                // Code block ```
                text.startsWith("```", i) -> {
                    i += 3
                    val end = text.indexOf("```", i)
                    val code = if (end != -1) text.substring(i, end).trim() else text.substring(i).trim()
                    withStyle(SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        background = androidx.compose.ui.graphics.Color(0xFF1E1E2E),
                        color = androidx.compose.ui.graphics.Color(0xFFCDD6F4)
                    )) {
                        append("\n$code\n")
                    }
                    i = if (end != -1) end + 3 else text.length
                }
                // Inline code `code`
                text.startsWith("`", i) && !text.startsWith("```", i) -> {
                    i++
                    val end = text.indexOf('`', i)
                    val code = if (end != -1) text.substring(i, end) else text.substring(i)
                    withStyle(SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        background = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )) {
                        append(code)
                    }
                    i = if (end != -1) end + 1 else text.length
                }
                // Bold **text**
                text.startsWith("**", i) -> {
                    i += 2
                    val end = text.indexOf("**", i)
                    val boldText = if (end != -1) text.substring(i, end) else text.substring(i)
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(boldText)
                    }
                    i = if (end != -1) end + 2 else text.length
                }
                // Italic *text*
                text.startsWith("*", i) && !text.startsWith("**", i) -> {
                    i++
                    val end = text.indexOf('*', i)
                    val italicText = if (end != -1) text.substring(i, end) else text.substring(i)
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicText)
                    }
                    i = if (end != -1) end + 1 else text.length
                }
                // Header ### (etc)
                text[i] == '#' && (i == 0 || text[i - 1] == '\n') -> {
                    var level = 0
                    while (i + level < text.length && text[i + level] == '#') level++
                    val end = text.indexOf('\n', i)
                    val headerText = if (end != -1) text.substring(i + level, end).trim() 
                                     else text.substring(i + level).trim()
                    val fontSize = when (level) {
                        1 -> 24.sp
                        2 -> 20.sp
                        3 -> 18.sp
                        else -> 16.sp
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = fontSize)) {
                        append("$headerText\n")
                    }
                    i = if (end != -1) end + 1 else text.length
                }
                // List item
                (text.startsWith("- ", i) || text.startsWith("* ", i)) && (i == 0 || text[i - 1] == '\n') -> {
                    val end = text.indexOf('\n', i)
                    val itemText = if (end != -1) text.substring(i + 2, end) else text.substring(i + 2)
                    append("  • $itemText\n")
                    i = if (end != -1) end + 1 else text.length
                }
                // Numbered list
                text[i].isDigit() && (i == 0 || text[i - 1] == '\n') -> {
                    val end = text.indexOf('\n', i)
                    val line = if (end != -1) text.substring(i, end) else text.substring(i)
                    val dotIdx = line.indexOf(". ")
                    if (dotIdx != -1 && line.substring(0, dotIdx).all { it.isDigit() }) {
                        append("  $line\n")
                        i = if (end != -1) end + 1 else text.length
                    } else {
                        append(text[i])
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }

    Text(
        text = annotatedString,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        lineHeight = 24.sp
    )
}

@Composable
fun CodeBlock(code: String, language: String = "") {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(androidx.compose.ui.graphics.Color(0xFF1E1E2E))
            .padding(12.dp)
            .horizontalScroll(rememberScrollState())
    ) {
        Column {
            if (language.isNotEmpty()) {
                Text(
                    text = language,
                    color = androidx.compose.ui.graphics.Color(0xFF89B4FA),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = code,
                color = androidx.compose.ui.graphics.Color(0xFFCDD6F4),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}
