package org.pyfold.yolomail.core

/**
 * Takes invisible "message was opened" images out of a message before it is shown, so they can't fire even when the
 * user decides to load the pictures.
 */
object TrackerShield {
    data class Result(val html: String, val blocked: Int)

    private val image = Regex("""<img\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val link = Regex("""<a\b([^>]*)>(.{0,400}?)</a>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val tag = Regex("<[^>]*>")
    private val tiny = Regex("""^\s*[012](?:px)?\s*$""", RegexOption.IGNORE_CASE)
    private val hiddenStyle = Regex(
        """display\s*:\s*none|visibility\s*:\s*hidden|(?<![\w-])width\s*:\s*[012]px[^"]*(?<![\w-])height\s*:\s*[012]px""" +
            """|(?<![\w-])height\s*:\s*[012]px[^"]*(?<![\w-])width\s*:\s*[012]px""",
        RegexOption.IGNORE_CASE,
    )
    private val attributes = listOf("src", "width", "height", "style", "href").associateWith { name ->
        Regex("""(?<![\w-])$name\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))""", RegexOption.IGNORE_CASE)
    }

    private val hosts = setOf(
        "mailtrack.io", "mltrk.io", "getnotify.com", "readnotify.com", "bananatag.com", "yesware.com", "doubleclick.net",
        "google-analytics.com", "sidekickopen.com", "mailfoogae.appspot.com", "emltrk.com", "litmus.com", "mixmax.com",
        "hubspotemail.net", "didtheyreadit.com", "whoreadme.com", "mxpnl.com", "scorecardresearch.com",
    )
    private val paths = Regex(
        """/(?:wf/open|track/open|trk/open|open\.aspx|e/o/|o\.gif|open\.gif|pixel\.gif|email[_-]?open|track(?:ing)?/pixel)""",
        RegexOption.IGNORE_CASE,
    )

    /** Link address -> host its text claims, for links of recently shown messages. */
    private val claimedHosts = object : LinkedHashMap<String, String>() {
        override fun removeEldestEntry(eldest: Map.Entry<String, String>) = size > MAX_CLAIMED_HOSTS
    }

    private val countedMessages = mutableSetOf<Int>()

    fun process(html: String): Result {
        rememberClaimedHosts(html)
        if (!YoloPrefs.blockTrackers) return Result(html, 0)

        var blocked = 0
        val result = image.replace(html) { match ->
            if (isTracker(match.value)) {
                blocked++
                ""
            } else {
                match.value
            }
        }
        // Rotating the screen shows the same message again, that must not count twice.
        if (blocked > 0 && countedMessages.add(html.hashCode())) YoloPrefs.addBlockedTrackers(blocked)
        return Result(result, blocked)
    }

    fun claimedHost(url: String): String? = synchronized(claimedHosts) { claimedHosts[url.key()] }

    fun isTrackerUrl(url: String): Boolean {
        val host = url.substringAfter("://", "").takeWhile { it !in "/?#:" }.lowercase()
        return hosts.any { host == it || host.endsWith(".$it") } || paths.containsMatchIn(url.substringBefore('?'))
    }

    private fun isTracker(tag: String): Boolean {
        val source = tag.attribute("src") ?: return false
        if (!source.startsWith("http", ignoreCase = true) && !source.startsWith("//")) return false

        val isTiny = tag.attribute("width")?.matches(tiny) == true && tag.attribute("height")?.matches(tiny) == true
        return isTiny || tag.attribute("style")?.contains(hiddenStyle) == true || isTrackerUrl(source)
    }

    private fun rememberClaimedHosts(html: String) {
        for (match in link.findAll(html)) {
            val href = match.groupValues[1].attribute("href") ?: continue
            val host = LinkShield.hostInText(match.groupValues[2].replace(tag, "").replace("&nbsp;", " "))
            synchronized(claimedHosts) {
                if (host != null) claimedHosts[href.key()] = host
            }
        }
    }

    private fun String.attribute(name: String): String? {
        val groups = attributes.getValue(name).find(this)?.groupValues ?: return null
        return groups.drop(1).firstOrNull { it.isNotEmpty() }
    }

    // WebView reports normalised addresses, e.g. with a slash after a bare host.
    private fun String.key() = replace("&amp;", "&").trim().trimEnd('/')

    private const val MAX_CLAIMED_HOSTS = 500
}
