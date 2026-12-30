package mattroinho.com.vatlydaicuong.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mattroinho.com.vatlydaicuong.R;
import mattroinho.com.vatlydaicuong.model.SubChapter;

public class SubChapterAdapter extends RecyclerView.Adapter<SubChapterAdapter.SubChapterViewHolder> {

    public interface OnSubChapterClickListener {
        void onSubChapterClick(SubChapter subChapter);
        void onMarkReadClick(SubChapter subChapter, int position);
    }

    private final List<SubChapter> subChapters;
    private final OnSubChapterClickListener listener;

    public SubChapterAdapter(List<SubChapter> subChapters, OnSubChapterClickListener listener) {
        this.subChapters = subChapters;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sub_chapter, parent, false);
        return new SubChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubChapterViewHolder holder, int position) {
        SubChapter subChapter = subChapters.get(position);
        holder.bind(subChapter, position, listener);
    }

    @Override
    public int getItemCount() {
        return subChapters != null ? subChapters.size() : 0;
    }

    static class SubChapterViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgSubChapterIcon;
        private final TextView tvSubChapterTitle;
        private final ImageButton btnMarkRead;

        public SubChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSubChapterIcon = itemView.findViewById(R.id.imgSubChapterIcon);
            tvSubChapterTitle = itemView.findViewById(R.id.tvSubChapterTitle);
            btnMarkRead = itemView.findViewById(R.id.btnMarkRead);
        }

        public void bind(SubChapter subChapter, int position, OnSubChapterClickListener listener) {
            tvSubChapterTitle.setText(subChapter.getTitle());
            if (subChapter.getIconResId() != 0) {
                imgSubChapterIcon.setImageResource(subChapter.getIconResId());
            } else {
                imgSubChapterIcon.setImageResource(R.drawable.chuong1);
            }

            // Cập nhật biểu tượng đã đọc / chưa đọc
            if (subChapter.isRead()) {
                btnMarkRead.setImageResource(R.drawable.ic_check_circle);
            } else {
                btnMarkRead.setImageResource(R.drawable.ic_check_circle_outline);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSubChapterClick(subChapter);
                }
            });

            btnMarkRead.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMarkReadClick(subChapter, position);
                }
            });
        }
    }
}