package mattroinho.com.vatlydaicuong;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import mattroinho.com.vatlydaicuong.adapter.MainChapterAdapter;
import mattroinho.com.vatlydaicuong.adapter.SubChapterAdapter;
import mattroinho.com.vatlydaicuong.model.MainChapter;
import mattroinho.com.vatlydaicuong.model.SubChapter;
import mattroinho.com.vatlydaicuong.utils.ReadManager;

public class MainActivity extends AppCompatActivity {

    private MainChapterAdapter adapter;
    private List<MainChapter> originalChapterList;
    private ReadManager readManager;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        readManager = new ReadManager(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_all_chapters) {
                filterChapters("");
            } else if (id == R.id.nav_read_chapters) {
                filterReadChapters();
            } else if (id == R.id.nav_exercises) {
                filterExerciseChapters();
            } else if (id == R.id.nav_rate_app) {
                openRateApp();
            } else if (id == R.id.nav_support_author) {
                showSupportDialog();
            } else if (id == R.id.nav_other_apps) {
                openOtherApps();
            } else if (id == R.id.nav_about) {
                showAboutDialog();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        RecyclerView rvMainChapters = findViewById(R.id.rvMainChapters);
        rvMainChapters.setLayoutManager(new LinearLayoutManager(this));

        originalChapterList = getSampleData();
        syncReadState();

        adapter = new MainChapterAdapter(new ArrayList<>(originalChapterList), new SubChapterAdapter.OnSubChapterClickListener() {
            @Override
            public void onSubChapterClick(SubChapter subChapter) {
                readManager.setRead(subChapter.getHtmlPath(), true);
                subChapter.setRead(true);
                Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                intent.putExtra(SecondActivity.EXTRA_CHAPTER_TITLE, subChapter.getTitle());
                intent.putExtra(SecondActivity.EXTRA_HTML_PATH, subChapter.getHtmlPath());
                startActivity(intent);
            }

            @Override
            public void onMarkReadClick(SubChapter subChapter, int position) {
                boolean newState = !subChapter.isRead();
                readManager.setRead(subChapter.getHtmlPath(), newState);
                subChapter.setRead(newState);
                adapter.notifyDataSetChanged();
            }
        });

        rvMainChapters.setAdapter(adapter);
    }

    private void filterExerciseChapters() {
        if (originalChapterList == null) return;
        List<MainChapter> filteredList = new ArrayList<>();
        for (MainChapter main : originalChapterList) {
            boolean isExerciseMain = main.getTitle().toLowerCase().contains("bài tập");
            List<SubChapter> matchingSubList = new ArrayList<>();

            for (SubChapter sub : main.getSubChapters()) {
                if (isExerciseMain || sub.getHtmlPath().contains("bai-tap") || sub.getTitle().toLowerCase().contains("bài tập")) {
                    matchingSubList.add(sub);
                }
            }

            if (!matchingSubList.isEmpty()) {
                MainChapter copy = new MainChapter(main.getTitle(), main.getIconResId(), matchingSubList);
                copy.setExpanded(true);
                filteredList.add(copy);
            }
        }
        adapter.updateList(filteredList);
    }

    private void openRateApp() {
        String packageName = getPackageName();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
        }
    }

    private void showSupportDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_support, null);
        new AlertDialog.Builder(this)
            .setView(view)
            .setPositiveButton("Đóng", null)
            .show();
    }

    private void openOtherApps() {
        String developerName = "NguyenXuanTruong91";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=pub:" + developerName)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/developer?id=" + developerName)));
        }
    }

    private void filterReadChapters() {
        if (originalChapterList == null) return;
        List<MainChapter> filteredList = new ArrayList<>();
        for (MainChapter main : originalChapterList) {
            List<SubChapter> readSubList = new ArrayList<>();
            for (SubChapter sub : main.getSubChapters()) {
                if (sub.isRead()) {
                    readSubList.add(sub);
                }
            }
            if (!readSubList.isEmpty()) {
                MainChapter copy = new MainChapter(main.getTitle(), main.getIconResId(), readSubList);
                copy.setExpanded(true);
                filteredList.add(copy);
            }
        }
        adapter.updateList(filteredList);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.app_name)
            .setMessage("Ứng dụng Vật Lý Đại Cương\n\nBao gồm 36 chương lý thuyết, 17 chương mở rộng, bài tập & giải chi tiết, tích hợp công thức toán sắc nét và đọc offline 100%.")
            .setPositiveButton("Đóng", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncReadState();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void syncReadState() {
        if (originalChapterList == null) return;
        for (MainChapter main : originalChapterList) {
            if (main.getSubChapters() != null) {
                for (SubChapter sub : main.getSubChapters()) {
                    sub.setRead(readManager.isRead(sub.getHtmlPath()));
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint("Tìm kiếm chương...");
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        filterChapters(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        filterChapters(newText);
                        return true;
                    }
                });
            }
        }
        return super.onCreateOptionsMenu(menu);
    }

    private void filterChapters(String query) {
        if (query == null || query.trim().isEmpty()) {
            // Khôi phục danh sách gốc (thu gọn các chương lớn)
            List<MainChapter> resetList = new ArrayList<>();
            for (MainChapter main : originalChapterList) {
                MainChapter copy = new MainChapter(main.getTitle(), main.getIconResId(), main.getSubChapters());
                copy.setExpanded(false);
                resetList.add(copy);
            }
            adapter.updateList(resetList);
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        List<MainChapter> filteredList = new ArrayList<>();

        for (MainChapter main : originalChapterList) {
            List<SubChapter> matchingSubList = new ArrayList<>();

            for (SubChapter sub : main.getSubChapters()) {
                if (sub.getTitle().toLowerCase().contains(lowerQuery)) {
                    matchingSubList.add(sub);
                }
            }

            // Chỉ thêm chương lớn nếu có chương nhỏ khớp từ khóa tìm kiếm
            if (!matchingSubList.isEmpty()) {
                MainChapter copy = new MainChapter(main.getTitle(), main.getIconResId(), matchingSubList);
                copy.setExpanded(true); // Tự động mở rộng để hiện thị bài học nhỏ tìm được
                filteredList.add(copy);
            }
        }

        adapter.updateList(filteredList);
    }

    private List<MainChapter> getSampleData() {
        List<MainChapter> list = new ArrayList<>();

        // Bạn có thể thay R.drawable.ic_chapter_default và R.drawable.ic_subchapter_default
        // bằng các icon drawable mà bạn đã chuẩn bị sẵn.

        // Chương 1
        List<SubChapter> subList1 = new ArrayList<>();
        subList1.add(new SubChapter("Đo Lường Vật Lý, Độ Bất Định & Phân Tích Thứ Nguyên", R.drawable.chuong0, "html/chuong-1-phan-1a-do-luong-va-thu-nguyen.html"));
        subList1.add(new SubChapter("Đại Số Vectơ, Tích Vô Hướng & Tích Có Hướng", R.drawable.chuong00, "html/chuong-1-phan-1b-dai-so-vecto.html"));
        subList1.add(new SubChapter("Chương 01: Động học Chất điểm", R.drawable.chuong1, "html/chuong-01-dong-hoc-chat-diem-v2.html"));
        subList1.add(new SubChapter("Chương 02: Định luật Newton & Lực", R.drawable.chuong2, "html/chuong-02-dinh-luat-newton-va-luc-v2.html"));
        subList1.add(new SubChapter("Chương 03: Công, Động năng", R.drawable.chuong3, "html/chuong-03-cong-dong-nang-va-dinh-ly-dong-nang-v2.html"));
        subList1.add(new SubChapter("Chương 04: Thế năng & Định luật Bảo toàn Cơ năng", R.drawable.chuong4, "html/chuong-04-the-nang-va-bao-toan-co-nang-v2.html"));
        subList1.add(new SubChapter("Chương 05: Động lượng Tuyến tính, Xung lượng & Va chạm", R.drawable.chuong5, "html/chuong-05-dong-luong-xung-luong-va-va-cham-v2.html"));
        subList1.add(new SubChapter("Chương 06: Tĩnh học & Chuyển động Quay của Vật rắn", R.drawable.chuong6, "html/chuong-06-tinh-hoc-va-chuyen-dong-quay-vat-ran-v2.html"));
        subList1.add(new SubChapter("Chương 07: Mômen Động lượng & Định luật Hấp dẫn", R.drawable.chuong7, "html/chuong-07-momen-dong-luong-va-dinh-luat-hap-dan-v2.html"));
        subList1.add(new SubChapter("Chương 08: Cơ học Chất lưu", R.drawable.chuong8, "html/chuong-08-co-hoc-chat-luu-v2.html"));
        list.add(new MainChapter("PHẦN I: CƠ HỌC CỔ ĐIỂN & VẬT RẮN", R.drawable.phan_i, subList1));

        List<SubChapter> subList1a = new ArrayList<>();
        subList1a.add(new SubChapter("Công cụ toán học cho vật lý", R.drawable.chuong0, "html/chuong-00-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 01: Động học Chất điểm", R.drawable.chuong1, "html/chuong-01-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 02: Định luật Newton & Lực", R.drawable.chuong2, "html/chuong-02-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 03: Công, Động năng", R.drawable.chuong3, "html/chuong-03-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 04: Thế năng & Định luật Bảo toàn Cơ năng", R.drawable.chuong4, "html/chuong-04-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 05: Động lượng Tuyến tính, Xung lượng & Va chạm", R.drawable.chuong5, "html/chuong-05-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 06: Tĩnh học & Chuyển động Quay của Vật rắn", R.drawable.chuong6, "html/chuong-06-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 07: Mômen Động lượng & Định luật Hấp dẫn", R.drawable.chuong7, "html/chuong-07-bai-tap-va-loi-giai.html"));
        subList1a.add(new SubChapter("Chương 08: Cơ học Chất lưu", R.drawable.chuong8, "html/chuong-08-bai-tap-va-loi-giai.html"));
        list.add(new MainChapter("BÀI TẬP PHẦN I", R.drawable.baitap, subList1a));

        // Chương 2
        List<SubChapter> subList2 = new ArrayList<>();
        subList2.add(new SubChapter("Chương 09: Dao động Điều hòa & Con lắc Vật lý", R.drawable.chuong9, "html/chuong-09-dao-dong-dieu-hoa-va-con-lac-v2.html"));
        subList2.add(new SubChapter("Chương 10: Sóng Cơ học, Sóng Dừng & Âm học", R.drawable.chuong10, "html/chuong-10-song-co-hoc-va-am-hoc-v4.html"));
        subList2.add(new SubChapter("Chương 11: Nhiệt độ, Giãn nở Nhiệt & Thuyết Động học Phân tử Chất khí", R.drawable.chuong11, "html/chuong-11-nhiet-do-gian-no-nhiet-va-thuyet-dong-hoc-phan-tu-v4.html"));
        subList2.add(new SubChapter("Chương 12: Nguyên lý Thứ nhất Nhiệt động lực học & Truyền nhiệt", R.drawable.chuong12, "html/chuong-12-nguyen-ly-thu-nhat-nhiet-dong-luc-hoc-va-truyen-nhiet-v4.html"));
        subList2.add(new SubChapter("Chương 13: Nguyên lý Thứ hai Nhiệt động lực học & Entropy", R.drawable.chuong13, "html/chuong-13-nguyen-ly-thu-hai-nhiet-dong-luc-hoc-va-entropy-v4.html"));
        subList2.add(new SubChapter("Chương 14: Dao động Cơ học & Cộng hưởng", R.drawable.chuong14, "html/chuong-14-dao-dong-co-hoc-va-cong-huong-v3.html"));
        subList2.add(new SubChapter("Chương 15: Sóng Nâng cao, Âm học Ứng dụng & Sóng Phi tuyến", R.drawable.chuong15, "html/chuong-15-song-nang-cao-va-am-hoc-ung-dung-v1.html"));
        list.add(new MainChapter("PHẦN II: DAO ĐỘNG, SÓNG & NHIỆT HỌC ", R.drawable.phan_ii, subList2));

        List<SubChapter> subList2a = new ArrayList<>();
        subList2a.add(new SubChapter("Chương 09: Dao động Điều hòa & Con lắc Vật lý", R.drawable.chuong9, "html/chuong-09-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 10: Sóng Cơ học, Sóng Dừng & Âm học", R.drawable.chuong10, "html/chuong-10-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 11: Nhiệt độ, Giãn nở Nhiệt & Thuyết Động học Phân tử Chất khí", R.drawable.chuong11, "html/chuong-11-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 12: Nguyên lý Thứ nhất Nhiệt động lực học & Truyền nhiệt", R.drawable.chuong12, "html/chuong-12-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 13: Nguyên lý Thứ hai Nhiệt động lực học & Entropy", R.drawable.chuong13, "html/chuong-13-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 14: Dao động Cơ học & Cộng hưởng", R.drawable.chuong14, "html/chuong-14-bai-tap-va-loi-giai.html"));
        subList2a.add(new SubChapter("Chương 15: Sóng Cơ học và sóng âm", R.drawable.chuong15, "html/chuong-15-bai-tap-va-loi-giai.html"));
        list.add(new MainChapter("BÀI TẬP PHẦN II ", R.drawable.baitap, subList2a));

        // Chương 3
        List<SubChapter> subList3 = new ArrayList<>();
        subList3.add(new SubChapter("Chương 16: Điện tích & Điện trường Tĩnh", R.drawable.chuong16, "html/chuong-16-dien-tich-va-dien-truong-tinh-v5.html"));
        subList3.add(new SubChapter("Chương 17: Định lý Gauss", R.drawable.chuong17, "html/chuong-17-dinh-ly-gauss-v5.html"));
        subList3.add(new SubChapter("Chương 18: Thế năng Điện & Điện thế", R.drawable.chuong18, "html/chuong-18-the-nang-dien-va-dien-the-v5.html"));
        subList3.add(new SubChapter("Chương 19: Điện dung & Điện môi", R.drawable.chuong19, "html/chuong-19-dien-dung-va-dien-moi-v5.html"));
        subList3.add(new SubChapter("Chương 20: Dòng điện & Mạch điện Một chiều", R.drawable.chuong20, "html/chuong-20-dong-dien-va-mach-dien-mot-chieu-v5_3.html"));
        subList3.add(new SubChapter("Chương 21: Từ trường & Lực từ", R.drawable.chuong21, "html/chuong-21-tu-truong-va-luc-tu-v5_2.html"));
        subList3.add(new SubChapter("Chương 22: Nguồn gốc Từ trường & Định luật Ampère", R.drawable.chuong22, "html/chuong-22-nguon-goc-tu-truong-va-dinh-luat-ampere-v5_2.html"));
        subList3.add(new SubChapter("Chương 23: Cảm ứng Điện từ & Định luật Faraday", R.drawable.chuong23, "html/chuong-23-cam-ung-dien-tu-va-dinh-luat-faraday-v5_2.html"));
        subList3.add(new SubChapter("Chương 24: Dao động Điện từ & Dòng điện Xoay chiều", R.drawable.chuong24, "html/chuong-24-dao-dong-dien-tu-va-dong-dien-xoay-chieu-v5_2.html"));
        subList3.add(new SubChapter("Chương 25: Sóng Điện từ & Phương trình Maxwell", R.drawable.chuong25, "html/chuong-25-song-dien-tu-va-phuong-trinh-maxwell-v6.html"));
        list.add(new MainChapter("PHẦN III: ĐIỆN HỌC & TỪ HỌC", R.drawable.phan_iii, subList3));

        List<SubChapter> subList3a = new ArrayList<>();
        subList3a.add(new SubChapter("Chương 16: Điện tích & Điện trường Tĩnh", R.drawable.chuong16, "html/chuong-16-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 17: Định lý Gauss", R.drawable.chuong17, "html/chuong-17-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 18: Thế năng Điện & Điện thế", R.drawable.chuong18, "html/chuong-18-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 19: Điện dung & Điện môi", R.drawable.chuong19, "html/chuong-19-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 20: Dòng điện & Mạch điện Một chiều", R.drawable.chuong20, "html/chuong-20-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 21: Từ trường & Lực từ", R.drawable.chuong21, "html/chuong-21-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 22: Nguồn gốc Từ trường & Định luật Ampère", R.drawable.chuong22, "html/chuong-22-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 23: Cảm ứng Điện từ & Định luật Faraday", R.drawable.chuong23, "html/chuong-23-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 24: Dao động Điện từ & Dòng điện Xoay chiều", R.drawable.chuong24, "html/chuong-24-bai-tap-va-loi-giai.html"));
        subList3a.add(new SubChapter("Chương 25: Sóng Điện từ & Phương trình Maxwell", R.drawable.chuong25, "html/chuong-25-bai-tap-va-loi-giai.html"));
        list.add(new MainChapter("BÀI TẬP PHẦN III", R.drawable.baitap, subList3a));

        List<SubChapter> subList4 = new ArrayList<>();
        subList4.add(new SubChapter("Chương 26: Quang hình học — Sự truyền thẳng, Phản xạ & Khúc xạ ánh sáng", R.drawable.chuong26, "html/chuong-26-quang-hinh-hoc-v5_2.html"));
        subList4.add(new SubChapter("Chương 27: Quang học sóng — Giao thoa ánh sáng", R.drawable.chuong27, "html/chuong-27-giao-thoa-anh-sang-v5_2.html"));
        subList4.add(new SubChapter("Chương 28: Quang học sóng — Nhiễu xạ & Phân cực Ánh sáng", R.drawable.chuong28, "html/chuong-28-nhieu-xa-va-phan-cuc-anh-sang-v5_3.html"));
        subList4.add(new SubChapter("Chương 29: Thuyết Tương Đối Hẹp", R.drawable.chuong29, "html/chuong-29-thuyet-tuong-doi-hep-v5.html"));
        subList4.add(new SubChapter("Chương 30: Vật Lý Lượng Tử Sơ Khai — Photon & Lưỡng Tính Sóng–Hạt", R.drawable.chuong30, "html/chuong-30-vat-ly-luong-tu-so-khai-v5.html"));
        subList4.add(new SubChapter("Chương 31: Cơ Học Lượng Tử Một Chiều & Phương Trình Schrödinger", R.drawable.chuong31, "html/chuong-31-co-hoc-luong-tu-1d-v5.html"));
        subList4.add(new SubChapter("Chương 32: Nguyên Tử Hydro, Spin & Cấu Trúc Nguyên Tử", R.drawable.chuong32, "html/chuong-32-nguyen-tu-hydro-va-spin-v5.html"));
        subList4.add(new SubChapter("Chương 33: Phân Tử, Chất Rắn & Vật Lý Bán Dẫn", R.drawable.chuong33, "html/chuong-33-phan-tu-chat-ran-va-ban-dan-v5.html"));
        subList4.add(new SubChapter("Chương 34: Vật Lý Hạt Nhân & Phóng Xạ", R.drawable.chuong34, "html/chuong-34-vat-ly-hat-nhan-va-phong-xa-v5.html"));
        subList4.add(new SubChapter("Chương 35: Vật Lý Hạt Cơ Bản & Vũ Trụ Học", R.drawable.chuong35, "html/chuong-35-vat-ly-hat-co-ban-va-vu-tru-hoc-v5.html"));
        subList4.add(new SubChapter("Chương 36: Sự Thống Nhất Của Vật Lý Đại Cương & Biên Giới Nghiên Cứu Đương Đại", R.drawable.chuong36, "html/chuong-36-nang-cap-tu-duy-va-tuong-tac.html"));
        list.add(new MainChapter("PHẦN IV: QUANG HỌC & VẬT LÝ HIỆN ĐẠI", R.drawable.phan_iv, subList4));

        List<SubChapter> subList4a = new ArrayList<>();
        subList4a.add(new SubChapter("Chương 26: Quang hình học — Sự truyền thẳng, Phản xạ & Khúc xạ ánh sáng", R.drawable.chuong26, "html/chuong-26-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 27: Quang học sóng — Giao thoa ánh sáng", R.drawable.chuong27, "html/chuong-27-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 28: Quang học sóng — Nhiễu xạ & Phân cực Ánh sáng", R.drawable.chuong28, "html/chuong-28-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 29: Thuyết Tương Đối Hẹp", R.drawable.chuong29, "html/chuong-29-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 30: Vật Lý Lượng Tử Sơ Khai — Photon & Lưỡng Tính Sóng–Hạt", R.drawable.chuong30, "html/chuong-30-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 31: Cơ Học Lượng Tử Một Chiều & Phương Trình Schrödinger", R.drawable.chuong31, "html/chuong-31-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 32: Nguyên Tử Hydro, Spin & Cấu Trúc Nguyên Tử", R.drawable.chuong32, "html/chuong-32-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 33: Phân Tử, Chất Rắn & Vật Lý Bán Dẫn", R.drawable.chuong33, "html/chuong-33-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 34: Vật Lý Hạt Nhân & Phóng Xạ", R.drawable.chuong34, "html/chuong-34-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 35: Vật Lý Hạt Cơ Bản & Vũ Trụ Học", R.drawable.chuong35, "html/chuong-35-bai-tap-va-loi-giai.html"));
        subList4a.add(new SubChapter("Chương 36: Sự Thống Nhất Của Vật Lý Đại Cương & Biên Giới Nghiên Cứu Đương Đại", R.drawable.chuong36, "html/chuong-36-bai-tap-va-loi-giai.html"));
        list.add(new MainChapter("BÀI TẬP PHẦN IV", R.drawable.baitap, subList4a));

        List<SubChapter> subList5 = new ArrayList<>();
        subList5.add(new SubChapter("Phụ lục tổng hợp ký hiệu hằng số và công thức 36 chương", R.drawable.chuongpl, "html/phu-luc-tong-hop-ky-hieu-hang-so-va-cong-thuc-36-chuong.html"));
        subList5.add(new SubChapter("Chuyên Đề M1: Phương Pháp Số Trong Vật Lý — RK4, Tích Phân Số & Sai Số Rời Rạc", R.drawable.chuongm1, "html/chuyen-de-m1-phuong-phap-so-trong-vat-ly-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M2: Động Lực Học Phi Tuyến, Dao Động Hỗn Loạn & Không Gian Pha", R.drawable.chuongm2, "html/chuyen-de-m2-dong-luc-hoc-phi-tuyen-va-hon-loan-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M3: Cơ Học Giải Tích Nhập Môn — Nguyên Lý Hamilton, Lagrange & Đối Xứng", R.drawable.chuongm3, "html/chuyen-de-m3-co-hoc-giai-tich-va-doi-xung-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M4: Vật Lý Chất Rắn, Vùng Năng Lượng & Bán Dẫn", R.drawable.chuongm4, "html/chuyen-de-m4-vat-ly-chat-ran-va-ban-dan-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M5: Thông Tin Lượng Tử, Qubit & Mặt Cầu Bloch", R.drawable.chuongm5, "html/chuyen-de-m5-luong-tu-va-thong-tin-luong-tu-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M5: Từ Tính Vật Liệu, Siêu Dẫn & Cảm Biến Lượng Tử", R.drawable.chuongm5b, "html/chuyen-de-m5-tu-tinh-sieu-dan-va-cam-bien-luong-tu-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M6: Quang Tử Học, Laser & Sợi Quang", R.drawable.chuongm6, "html/chuyen-de-m6-quang-tu-hoc-laser-va-soi-quang-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M7: Thuyết Tương Đối Rộng Nhập Môn, Sóng Hấp Dẫn & Vũ Trụ Học", R.drawable.chuongm7, "html/chuyen-de-m7-thuyet-tuong-doi-rong-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M8: Vật Lý Hạt Cơ Bản, Mô Hình Chuẩn & Vật Lý Năng Lượng Cao", R.drawable.chuongm8, "html/chuyen-de-m8-vat-ly-hat-co-ban-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M9: Vật Lý Sinh Học, Màng Tế Bào & Cơ Học Chất Lưu Trong Cơ Thể", R.drawable.chuongm9, "html/chuyen-de-m9-vat-ly-sinh-hoc-va-huyet-dong-hoc-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M10: Vật Lý Khí Quyển, Bức Xạ Nhiệt & Cân Bằng Năng Lượng Trái Đất", R.drawable.chuongm10, "html/chuyen-de-m10-vat-ly-khi-quyen-va-can-bang-nang-luong-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M11: Vật Lý Thiên Văn, Độ Sáng Sao & Tiến Hóa Sao", R.drawable.chuongm11, "html/chuyen-de-m11-vat-ly-thien-van-va-tien-hoa-sao-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M12: Thông Tin Lượng Tử, Qubit, Vướng Míu & Mật Mã Lượng Tử", R.drawable.chuongm12, "html/chuyen-de-m12-thong-tin-luong-tu-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M13: Vật Lý Chất Rắn, Vùng Năng Lượng & Bán Dẫn", R.drawable.chuongm13, "html/chuyen-de-m13-vat-ly-chat-ran-va-ban-dan-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M14: Siêu Dẫn, Cặp Cooper & Hiệu Ứng Lượng Tử Vĩ Mô", R.drawable.chuongm14, "html/chuyen-de-m14-sieu-dan-va-vat-ly-nhiet-do-thap-v6.html"));
        subList5.add(new SubChapter("Chuyên Đề M15: Vật Lý Hạt Cơ Bản, Mô Hình Chuẩn & Đối Xứng", R.drawable.chuongm15, "html/chuyen-de-m15-vat-ly-hat-co-ban-va-mo-hinh-chuan-v5.html"));
        subList5.add(new SubChapter("Chuyên Đề M16: Hấp Dẫn Lượng Tử, Lỗ Đen & Vật Lý Thiên Văn Tương Đối Tính", R.drawable.chuongm16, "html/chuyen-de-m16-hap-dan-luong-tu-va-lo-den-v5.html"));
        list.add(new MainChapter("PHẦN V: CHUYÊN ĐỀ MỞ RỘNG", R.drawable.phan_v, subList5));

        return list;
    }
}