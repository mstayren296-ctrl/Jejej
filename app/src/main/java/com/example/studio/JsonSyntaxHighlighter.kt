package com.example.studio

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.SyntaxBoolean
import com.example.ui.theme.SyntaxKey
import com.example.ui.theme.SyntaxNumber
import com.example.ui.theme.SyntaxPunctuation
import com.example.ui.theme.SyntaxString

/**
 * Character-preserving JSON syntax highlighter for Jetpack Compose BasicTextField.
 * Guarantees 1:1 offset mapping so cursor placement and selection never drift.
 */
class JsonSyntaxVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = highlightJson(text.text),
            offsetMapping = OffsetMapping.Identity
        )
    }
}

fun highlightJson(source: String): AnnotatedString = buildAnnotatedString {
    append(source)
    val len = source.length
    var i = 0
    while (i < len) {
        val ch = source[i]
        when {
            ch == '"' -> {
                val start = i
                i++
                while (i < len) {
                    if (source[i] == '\\') {
                        i += 2
                    } else if (source[i] == '"') {
                        i++
                        break
                    } else {
                        i++
                    }
                }
                val end = i.coerceAtMost(len)
                // Look ahead ignoring whitespace to distinguish JSON keys ("key":) from string values
                var look = end
                while (look < len && source[look].isWhitespace()) look++
                val isKey = look < len && source[look] == ':'
                addStyle(
                    SpanStyle(color = if (isKey) SyntaxKey else SyntaxString),
                    start = start,
                    end = end
                )
            }
            ch == '{' || ch == '}' || ch == '[' || ch == ']' || ch == ':' || ch == ',' -> {
                addStyle(SpanStyle(color = SyntaxPunctuation), start = i, end = i + 1)
                i++
            }
            ch.isDigit() || (ch == '-' && i + 1 < len && source[i + 1].isDigit()) -> {
                val start = i
                i++
                while (i < len && (source[i].isDigit() || source[i] in ".eE+-")) i++
                addStyle(SpanStyle(color = SyntaxNumber), start = start, end = i)
            }
            ch.isLetter() -> {
                val start = i
                while (i < len && source[i].isLetter()) i++
                val token = source.substring(start, i)
                val color = when (token) {
                    "true", "false", "null" -> SyntaxBoolean
                    else -> AdminTextPrimary
                }
                addStyle(SpanStyle(color = color), start = start, end = i)
            }
            else -> i++
        }
    }
}
