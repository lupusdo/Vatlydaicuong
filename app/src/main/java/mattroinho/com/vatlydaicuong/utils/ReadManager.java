package mattroinho.com.vatlydaicuong.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class ReadManager {
    private static final String PREF_NAME = "read_chapters_pref";
    private final SharedPreferences prefs;

    public ReadManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isRead(String htmlPath) {
        if (htmlPath == null) return false;
        return prefs.getBoolean(htmlPath, false);
    }

    public void setRead(String htmlPath, boolean isRead) {
        if (htmlPath == null) return;
        prefs.edit().putBoolean(htmlPath, isRead).apply();
    }

    public void toggleRead(String htmlPath) {
        setRead(htmlPath, !isRead(htmlPath));
    }
}
