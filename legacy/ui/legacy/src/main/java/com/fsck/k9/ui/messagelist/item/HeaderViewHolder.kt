package com.fsck.k9.ui.messagelist.item

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.fsck.k9.ui.R
import com.fsck.k9.ui.yolo.MailFilter
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textview.MaterialTextView
import org.pyfold.yolomail.core.YoloPrefs

/** Search field, quick filters and the text shown when there are no messages. */
class HeaderViewHolder private constructor(
    view: View,
    onSearchClick: () -> Unit,
    private val onFilterClick: (MailFilter) -> Unit,
) : MessageListViewHolder(view) {
    private val searchView: View = view.findViewById(R.id.yolo_search)
    private val filtersView: View = view.findViewById(R.id.yolo_filters_scroll)
    private val emptyView: MaterialTextView = view.findViewById(R.id.yolo_empty)
    private val chips: Map<MailFilter, Chip>

    init {
        searchView.setOnClickListener { onSearchClick() }
        val group = view.findViewById<ChipGroup>(R.id.yolo_filters)
        val inflater = LayoutInflater.from(view.context)
        chips = MailFilter.entries.associateWith { filter ->
            (inflater.inflate(R.layout.yolo_filter_chip, group, false) as Chip).apply {
                id = View.generateViewId()
                setText(filter.title)
                if (YoloPrefs.material) chipStrokeWidth = 0f
                setOnClickListener { onFilterClick(filter) }
                group.addView(this)
            }
        }
    }

    fun bind(filter: MailFilter, showControls: Boolean, emptyText: String?) {
        searchView.isVisible = showControls
        filtersView.isVisible = showControls
        chips.forEach { (key, chip) -> chip.isChecked = key == filter }
        emptyView.isVisible = emptyText != null
        emptyView.text = emptyText
    }

    companion object {
        fun create(
            layoutInflater: LayoutInflater,
            parent: ViewGroup,
            onSearchClick: () -> Unit,
            onFilterClick: (MailFilter) -> Unit,
        ) = HeaderViewHolder(
            view = layoutInflater.inflate(R.layout.yolo_list_header, parent, false),
            onSearchClick = onSearchClick,
            onFilterClick = onFilterClick,
        )
    }
}
