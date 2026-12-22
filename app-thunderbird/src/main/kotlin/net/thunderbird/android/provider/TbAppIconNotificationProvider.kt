package net.thunderbird.android.provider

import app.k9mail.core.android.common.provider.NotificationIconResourceProvider

class TbAppIconNotificationProvider : NotificationIconResourceProvider {
    override val pushNotificationIcon: Int
        get() = org.pyfold.yolomail.core.R.drawable.yolo_logo
}
