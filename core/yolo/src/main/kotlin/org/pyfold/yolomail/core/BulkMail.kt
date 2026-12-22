package org.pyfold.yolomail.core

/** Tells automated senders from people by their address. Works offline and never looks at the message itself. */
object BulkMail {
    private val names = setOf(
        "news", "newsletter", "newsletters", "digest", "info", "hello", "hi", "team", "support", "marketing", "promo", "offers",
        "sale", "sales", "notify", "notification", "notifications", "alert", "alerts", "updates", "update", "mailer", "mail",
        "email", "service", "services", "billing", "orders", "order", "account", "accounts", "security", "welcome", "contact",
        "admin", "bot", "robot", "postmaster", "subscribe", "subscriptions", "community", "feedback", "shop", "store", "receipts",
    )
    private val fragments = listOf("noreply", "no-reply", "no_reply", "donotreply", "do-not-reply", "mailer-daemon", "newsletter", "notification")
    private val hostLabels = setOf("news", "newsletter", "mailing", "email", "e", "em", "mailer", "marketing", "promo", "notifications", "notify")

    fun isBulk(address: String?): Boolean {
        val normalized = address?.trim()?.lowercase() ?: return false
        val name = normalized.substringBefore('@')
        val host = normalized.substringAfter('@', "")
        return name.substringBefore('+') in names ||
            fragments.any { it in name } ||
            host.split('.').dropLast(2).any { it in hostLabels }
    }
}
