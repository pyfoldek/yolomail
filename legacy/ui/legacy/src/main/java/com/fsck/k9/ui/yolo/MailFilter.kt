package com.fsck.k9.ui.yolo

import androidx.annotation.StringRes
import com.fsck.k9.ui.messagelist.MessageListItem
import org.pyfold.yolomail.core.BulkMail
import org.pyfold.yolomail.core.R

/** Quick filters above the message list. They only narrow down what is already loaded, so switching is instant. */
enum class MailFilter(@param:StringRes val title: Int) {
    All(R.string.yolo_filter_all),
    Unread(R.string.yolo_filter_unread),
    People(R.string.yolo_filter_people),
    Bulk(R.string.yolo_filter_bulk),
    Starred(R.string.yolo_filter_starred),
    Files(R.string.yolo_filter_files),
    ;

    fun matches(item: MessageListItem): Boolean = when (this) {
        All -> true
        Unread -> !item.isRead
        People -> !BulkMail.isBulk(item.displayAddress?.address)
        Bulk -> BulkMail.isBulk(item.displayAddress?.address)
        Starred -> item.isStarred
        Files -> item.hasAttachments
    }
}
