package net.thunderbird.core.featureflag.data.configstore

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import net.thunderbird.core.featureflag.model.RemoteCatalogFetchFrequency

@Serializable
@ConsistentCopyVisibility
data class RemoteCatalogConfig internal constructor(
    // YoloMail never phones home for feature flags unless the user asks for it.
    val enabled: Boolean = false,
    val fetchFrequency: RemoteCatalogFetchFrequency = RemoteCatalogFetchFrequency.Default,
    val lastFetch: LocalDateTime? = null,
    val cacheMetadata: RemoteCatalogCacheMetadata? = null,
)

@Serializable
@ConsistentCopyVisibility
data class RemoteCatalogCacheMetadata internal constructor(
    val eTag: String?,
    val lastModified: String?,
    val contentLength: Long?,
)
