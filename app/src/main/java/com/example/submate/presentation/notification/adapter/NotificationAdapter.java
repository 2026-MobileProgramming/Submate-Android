package com.example.submate.presentation.notification.adapter;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.submate.R;
import com.example.submate.domain.model.NotificationItem;
import com.example.submate.presentation.notification.util.NotificationFormatter;
import java.util.ArrayList;
import java.util.List;

/** 안 읽은 알림은 "오늘", 읽은 알림은 "이전 알림" 제목 아래에 보여줍니다. */
public class NotificationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_ITEM = 1;

    public interface OnItemClickListener {
        void onItemClick(NotificationItem item);
    }

    private final OnItemClickListener listener;
    // 제목(String)과 알림(NotificationItem)이 화면에 보이는 순서대로 들어갑니다.
    private final List<Object> rows = new ArrayList<>();

    public NotificationAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submitList(List<NotificationItem> items) {
        rows.clear();
        addSection("오늘", items, false);
        addSection("이전 알림", items, true);
        notifyDataSetChanged();
    }

    /** 해당하는 알림이 없으면 제목도 보여주지 않습니다. */
    private void addSection(String title, List<NotificationItem> items, boolean read) {
        List<NotificationItem> section = new ArrayList<>();
        for (NotificationItem item : items) {
            if (item.isRead() == read) {
                section.add(item);
            }
        }
        if (!section.isEmpty()) {
            rows.add(title);
            rows.addAll(section);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof NotificationItem ? VIEW_TYPE_ITEM : VIEW_TYPE_HEADER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.view_notification_header, parent, false));
        }
        return new ItemViewHolder(inflater.inflate(R.layout.view_notification_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ItemViewHolder) {
            ((ItemViewHolder) holder).bind((NotificationItem) rows.get(position), listener);
        } else {
            ((TextView) holder.itemView).setText((String) rows.get(position));
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private final ImageView icon;
        private final TextView title;
        private final TextView description;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.notification_item_icon);
            title = itemView.findViewById(R.id.notification_item_title);
            description = itemView.findViewById(R.id.notification_item_description);
        }

        void bind(NotificationItem item, OnItemClickListener listener) {
            boolean read = item.isRead();
            title.setText(NotificationFormatter.formatTitle(item));
            description.setText(NotificationFormatter.formatDescription(item));
            itemView.setBackgroundResource(read
                    ? R.drawable.bg_notification_read : R.drawable.bg_notification_unread);
            icon.setImageTintList(ColorStateList.valueOf(color(read ? R.color.gray600 : R.color.pri700)));
            title.setTextColor(color(read ? R.color.gray500 : R.color.appblack));
            description.setTextColor(color(read ? R.color.gray400 : R.color.gray600));
            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }

        private int color(int colorId) {
            return ContextCompat.getColor(itemView.getContext(), colorId);
        }
    }
}
