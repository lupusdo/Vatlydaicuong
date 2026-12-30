package mattroinho.com.vatlydaicuong.model;

public class SubChapter {
    private String title;
    private int iconResId;
    private String htmlPath;

    public SubChapter(String title, int iconResId, String htmlPath) {
        this.title = title;
        this.iconResId = iconResId;
        this.htmlPath = htmlPath;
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

    public String getHtmlPath() {
        return htmlPath;
    }

    public void setHtmlPath(String htmlPath) {
        this.htmlPath = htmlPath;
    }

    private boolean isRead;

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
