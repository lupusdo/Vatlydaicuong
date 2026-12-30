package mattroinho.com.vatlydaicuong.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mattroinho.com.vatlydaicuong.R;
import mattroinho.com.vatlydaicuong.model.MainChapter;

public class MainChapterAdapter extends RecyclerView.Adapter<MainChapterAdapter.MainChapterViewHolder> {

    private final List<MainChapter> mainChapters;
    private final SubChapterAdapter.OnSubChapterClickListener subChapterClickListener;
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();

    public MainChapterAdapter(List<MainChapter> mainChapters, SubChapterAdapter.OnSubChapterClickListener listener) {
        this.mainChapters = mainChapters;
        this.subChapterClickListener = listener;
    }

    @NonNull
    @Override
    public MainChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_main_chapter, parent, false);
        MainChapterViewHolder holder = new MainChapterViewHolder(view);
        holder.rvSubChapters.setRecycledViewPool(viewPool);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull MainChapterViewHolder holder, int position) {
        MainChapter mainChapter = mainChapters.get(position);
        holder.bind(mainChapter, subChapterClickListener);
    }

    @Override
    public int getItemCount() {
        return mainChapters != null ? mainChapters.size() : 0;
    }

    public void updateList(List<MainChapter> newList) {
        this.mainChapters.clear();
        if (newList != null) {
            this.mainChapters.addAll(newList);
        }
        notifyDataSetChanged();
    }

    static class MainChapterViewHolder extends RecyclerView.ViewHolder {
        private final View layoutHeader;
        private final ImageView imgMainChapterIcon;
        private final TextView tvMainChapterTitle;
        private final ImageView imgExpandToggle;
        final RecyclerView rvSubChapters;

        public MainChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutHeader = itemView.findViewById(R.id.layoutHeader);
            imgMainChapterIcon = itemView.findViewById(R.id.imgMainChapterIcon);
            tvMainChapterTitle = itemView.findViewById(R.id.tvMainChapterTitle);
            imgExpandToggle = itemView.findViewById(R.id.imgExpandToggle);
            rvSubChapters = itemView.findViewById(R.id.rvSubChapters);
            rvSubChapters.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
            rvSubChapters.setHasFixedSize(true);
        }

        public void bind(MainChapter mainChapter, SubChapterAdapter.OnSubChapterClickListener listener) {
            tvMainChapterTitle.setText(mainChapter.getTitle());
            if (mainChapter.getIconResId() != 0) {
                imgMainChapterIcon.setImageResource(mainChapter.getIconResId());
            } else {
                imgMainChapterIcon.setImageResource(R.drawable.ic_chapter_default);
            }

            // Gán Adapter cho RecyclerView con (Chương nhỏ)
            SubChapterAdapter subAdapter = new SubChapterAdapter(mainChapter.getSubChapters(), listener);
            rvSubChapters.setAdapter(subAdapter);

            // Cập nhật trạng thái hiển thị đóng/mở
            updateExpandedState(mainChapter.isExpanded());

            // Click vào header chương lớn để đóng/mở danh sách chương nhỏ
            layoutHeader.setOnClickListener(v -> {
                boolean nextState = !mainChapter.isExpanded();
                mainChapter.setExpanded(nextState);
                updateExpandedState(nextState);
            });
        }

        private void updateExpandedState(boolean isExpanded) {
            if (isExpanded) {
                rvSubChapters.setVisibility(View.VISIBLE);
                imgExpandToggle.setImageResource(R.drawable.up);
            } else {
                rvSubChapters.setVisibility(View.GONE);
                imgExpandToggle.setImageResource(R.drawable.ic_expand_less);
            }
        }
    }
}
