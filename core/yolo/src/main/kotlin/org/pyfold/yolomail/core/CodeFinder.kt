package org.pyfold.yolomail.core

import kotlin.math.abs

/** Finds one-time codes ("Your code is 123 456") in a message. */
object CodeFinder {
    private val keyword = Regex(
        """(?<!\p{L})(?:код(?:а|ом|у)?|пароль|пин|code|passcode|otp|pin|2fa|verification|verify|подтвержд\p{L}*|kode|código|codice)(?!\p{L})""",
        RegexOption.IGNORE_CASE,
    )
    private val otherCodes = Regex(
        """(?:zip|postal|post|promo|discount|coupon|error|status|area|country|source|order|tracking|qr)[\s-]*code|""" +
            """промо-?\s?код|код\p{L}*\s+(?:товара|заказа|ошибки|страны|города|отслеживания)|почтов\p{L}+\s+код""",
        RegexOption.IGNORE_CASE,
    )
    private val candidate = Regex("""(?<![\p{L}\d.,:/$€₽£№#+*@_=&-])(?<!\d[ \u00A0-])(?:G-)?(\d{3}[ \u00A0-]\d{3}|\d{4,8})(?![\d\p{L}%/@:]|[.,-]\d|\s?[₽€$£])""")

    @JvmStatic
    fun find(text: CharSequence?): String? {
        if (text.isNullOrEmpty()) return null
        val input = text.toString().take(MAX_LENGTH)
        val ignored = otherCodes.findAll(input).map { it.range }.toList()
        val words = keyword.findAll(input).map { it.range }.filter { word -> ignored.none { word.first in it } }.toList()
        if (words.isEmpty()) return null

        return candidate.findAll(input)
            .map { match ->
                val distance = words.minOf { word ->
                    // A code normally follows its keyword, so text in front of the keyword counts as further away.
                    if (match.range.first > word.last) match.range.first - word.last else 2 * abs(word.first - match.range.last)
                }
                val digits = match.groupValues[1].filter { it.isDigit() }
                val looksLikeYear = digits.length == 4 && digits.toInt() in LIKELY_YEARS
                Triple(digits, distance, looksLikeYear)
            }
            .filter { (_, distance, looksLikeYear) -> distance <= if (looksLikeYear) MAX_YEAR_DISTANCE else MAX_DISTANCE }
            .minByOrNull { it.second }
            ?.first
    }

    @JvmStatic
    fun findInHtml(subject: String?, html: String?): String? {
        val body = html.orEmpty().take(MAX_HTML_LENGTH)
            .replace(invisible, " ")
            .replace(tag, " ")
            .replace("&nbsp;", " ")
            .replace(spaces, " ")
        return find("${subject.orEmpty()}\n$body")
    }

    private val invisible = Regex(
        """<(style|script|head|title)\b.*?</\1>|<!--.*?-->""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    private val tag = Regex("<[^>]*>")
    private val spaces = Regex("""\s+""")

    private const val MAX_HTML_LENGTH = 100_000
    private val LIKELY_YEARS = 1950..2040
    private const val MAX_LENGTH = 4000
    private const val MAX_DISTANCE = 90
    private const val MAX_YEAR_DISTANCE = 6
}
