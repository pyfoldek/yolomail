package org.pyfold.yolomail.core

import android.net.Uri
import androidx.core.net.toUri

/** Removes tracking from links and spots links that pretend to lead somewhere else. */
object LinkShield {
    enum class Danger { OTHER_SITE, LOOKALIKE, HIDDEN_LOGIN, NUMERIC_ADDRESS }

    data class Checked(val uri: Uri, val host: String?, val danger: Danger?, val shownHost: String? = null)

    private val trackingParameters = setOf(
        "fbclid", "gclid", "dclid", "yclid", "ysclid", "msclkid", "twclid", "ttclid", "wbraid", "gbraid", "igshid",
        "igsh", "mc_cid", "mc_eid", "mkt_tok", "_hsenc", "_hsmi", "__hstc", "__hssc", "vero_id", "vero_conv", "oly_anon_id",
        "oly_enc_id", "ref_src", "s_cid", "rb_clickid", "_openstat", "ml_subscriber", "ml_subscriber_hash", "spm", "scid",
    )

    /** Well known "you are leaving our site" pages and the parameter that holds the real address. */
    private val redirectors = listOf(
        Triple("google.com", "/url", listOf("q", "url")),
        Triple("l.facebook.com", "/l.php", listOf("u")),
        Triple("lm.facebook.com", "/l.php", listOf("u")),
        Triple("l.instagram.com", "/", listOf("u")),
        Triple("youtube.com", "/redirect", listOf("q")),
        Triple("vk.com", "/away.php", listOf("to")),
        Triple("safelinks.protection.outlook.com", "/", listOf("url")),
        Triple("steamcommunity.com", "/linkfilter", listOf("url", "u")),
    )

    private val secondLevel = setOf("co", "com", "net", "org", "gov", "edu", "ac", "gob", "or", "ne")
    private val ipv4 = Regex("""\d{1,3}(\.\d{1,3}){3}""")
    private val shownAddress = Regex("""^(?:https?://)?(?:www\.)?((?:[\p{L}\d-]+\.)+\p{L}{2,})(?:[/?#:].*)?$""", RegexOption.IGNORE_CASE)

    fun clean(uri: Uri): Uri {
        if (!uri.isWeb()) return uri
        val target = unwrap(uri)
        val query = target.encodedQuery ?: return target
        // Work on the raw query so parameters that stay keep their exact encoding.
        val kept = query.split('&').filterNot { part ->
            val name = Uri.decode(part.substringBefore('=')).lowercase()
            name.startsWith("utm_") || name in trackingParameters
        }
        if (kept.size == query.count { it == '&' } + 1) return target
        return target.buildUpon().encodedQuery(kept.joinToString("&").ifEmpty { null }).build()
    }

    fun check(uri: Uri, shownHost: String?): Checked {
        val host = uri.host?.lowercase()
        val danger = when {
            !uri.isWeb() || host == null -> null
            uri.userInfo != null -> Danger.HIDDEN_LOGIN
            host.split('.').any { it.startsWith("xn--") } -> Danger.LOOKALIKE
            ipv4.matches(host) || host.startsWith("[") -> Danger.NUMERIC_ADDRESS
            shownHost != null && site(shownHost) != site(host) -> Danger.OTHER_SITE
            else -> null
        }
        return Checked(uri, host, danger, shownHost)
    }

    /** The host a link text claims to lead to, or `null` if the text isn't an address. */
    fun hostInText(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.any { it.isWhitespace() } || '@' in trimmed) return null
        return shownAddress.find(trimmed)?.groupValues?.get(1)?.lowercase()
    }

    /** `mail.example.co.uk` -> `example.co.uk` */
    fun site(host: String): String {
        val labels = host.lowercase().trimEnd('.').split('.')
        val size = if (labels.size > 2 && labels.last().length == 2 && labels[labels.size - 2] in secondLevel) 3 else 2
        return labels.takeLast(size).joinToString(".")
    }

    private fun unwrap(uri: Uri): Uri {
        val host = uri.host?.lowercase() ?: return uri
        val path = uri.path.orEmpty().ifEmpty { "/" }
        val rule = redirectors.firstOrNull { (site, prefix, _) ->
            (host == site || host.endsWith(".$site")) && path.startsWith(prefix)
        } ?: return uri
        return rule.third.asSequence()
            .mapNotNull { uri.getQueryParameter(it) }
            .map { it.toUri() }
            .firstOrNull { it.isWeb() && !it.host.isNullOrEmpty() }
            ?: uri
    }

    private fun Uri.isWeb() = isHierarchical && (scheme.equals("http", true) || scheme.equals("https", true))
}
