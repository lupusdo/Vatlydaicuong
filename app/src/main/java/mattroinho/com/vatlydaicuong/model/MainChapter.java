package mattroinho.com.vatlydaicuong.model;

import java.util.List;

public class MainChapter {
    private String title;
    private int iconResId;
    private List<SubChapter> subChapters;
    private boolean isExpanded;

    public MainChapter(String title, int iconResId, List<SubChapter> subChapters) {
        this.title = title;
        this.iconResId = iconResId;
        this.subChapters = subChapters;
        this.isExpanded = false; // Mặc định thu gọn danh sách con
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public List<SubChapter> getSubChapters() {
        return subChapters;
    }

    public void setSubChapters(List<SubChapter> subChapters) {
        this.subChapters = subChapters;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
