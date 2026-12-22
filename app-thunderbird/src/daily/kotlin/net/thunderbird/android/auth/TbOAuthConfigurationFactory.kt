package net.thunderbird.android.auth

import net.thunderbird.core.common.oauth.OAuthConfiguration
import net.thunderbird.core.common.oauth.OAuthConfigurationFactory

/**
 * Empty on purpose: OAuth client IDs are issued to one particular app, and those of Thunderbird must not be used by a
 * fork. Without an entry here the account setup offers a password (or app password) instead.
 *
 * To support "Sign in with …" register YoloMail with the provider and add its hosts and client ID.
 */
class TbOAuthConfigurationFactory : OAuthConfigurationFactory {
    override fun createConfigurations(): Map<List<String>, OAuthConfiguration> = emptyMap()
}
