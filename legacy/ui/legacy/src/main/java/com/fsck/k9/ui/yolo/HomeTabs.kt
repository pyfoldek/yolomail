package com.fsck.k9.ui.yolo

/** Implemented by the activity hosting the message list; the other two tabs are handled by the list itself. */
interface HomeTabs {
    fun openInbox()
    fun openFolders()
}
