package mattroinho.com.vatlydaicuong;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.io.IOException;
import java.io.InputStream;

public class SecondActivity extends AppCompatActivity {

    public static final String EXTRA_HTML_PATH = "extra_html_path";
    public static final String EXTRA_CHAPTER_TITLE = "extra_chapter_title";

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_second);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.second_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbarSecond);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        Intent intent = getIntent();
        String htmlPath = intent.getStringExtra(EXTRA_HTML_PATH);

        // Giữ tên ứng dụng trên Toolbar thay vì hiển thị tên chương quá dài
        setTitle(R.string.app_name);

        webView = findViewById(R.id.webViewContent);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);

        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // Bật gia tốc phần cứng GPU để cuộn trang HTML siêu mượt
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // Đánh chặn request MathJax trực tuyến và load trực tiếp từ file assets offline
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return handleMathJaxRequest(request.getUrl().toString(), super.shouldInterceptRequest(view, request));
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                return handleMathJaxRequest(url, super.shouldInterceptRequest(view, url));
            }

            private WebResourceResponse handleMathJaxRequest(String url, WebResourceResponse defaultResponse) {
                if (url != null && (url.contains("tex-mml") || url.contains("mathjax"))) {
                    try {
                        InputStream is = getAssets().open("mathjax/tex-mml-svg.js");
                        java.util.Map<String, String> headers = new java.util.HashMap<>();
                        headers.put("Access-Control-Allow-Origin", "*");
                        return new WebResourceResponse("application/javascript", "UTF-8", 200, "OK", headers, is);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                return defaultResponse;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (!isFinishing() && !isDestroyed()) {
                    view.postDelayed(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            view.evaluateJavascript(
                                "if (window.MathJax) { " +
                                "  if (window.MathJax.typesetPromise) { window.MathJax.typesetPromise(); } " +
                                "  else if (window.MathJax.typeset) { window.MathJax.typeset(); } " +
                                "}",
                                null
                            );
                        }
                    }, 200);
                }
            }
        });

        if (htmlPath != null && !htmlPath.isEmpty()) {
            String targetPath = (!htmlPath.startsWith("html/") && !htmlPath.contains("/")) ? "html/" + htmlPath : htmlPath;
            try {
                InputStream is = getAssets().open(targetPath);
                int size = is.available();
                byte[] buffer = new byte[size];
                int bytesRead = is.read(buffer);
                is.close();
                String rawHtml = new String(buffer, 0, bytesRead, java.nio.charset.StandardCharsets.UTF_8);

                // Cấu hình MathJax SVG phân biệt rõ công thức trong dòng ($...$) và công thức khối ($$...$$)
                String enhancedConfig =
                    "<script>\n" +
                    "  window.MathJax = {\n" +
                    "    tex: {\n" +
                    "      inlineMath: [['$', '$'], ['\\\\(', '\\\\)']],\n" +
                    "      displayMath: [['$$', '$$'], ['\\\\[', '\\\\]']],\n" +
                    "      processEscapes: true,\n" +
                    "      macros: {\n" +
                    "        boldsymbol: ['{\\\\mathbf{#1}}', 1],\n" +
                    "        bm: ['{\\\\mathbf{#1}}', 1]\n" +
                    "      }\n" +
                    "    },\n" +
                    "    options: { skipHtmlClass: 'tex2jax_ignore', processHtmlClass: 'tex2jax_process' },\n" +
                    "    svg: { scale: 1.02, fontCache: 'global' }\n" +
                    "  };\n" +
                    "</script>\n" +
                    "<style>\n" +
                    "  /* Ký hiệu toán trong dòng ($...$) chạy liên tục cùng văn bản, không nhảy dòng */\n" +
                    "  mjx-container:not([display=\"true\"]) {\n" +
                    "    display: inline-block !important;\n" +
                    "    margin: 0 0.15em !important;\n" +
                    "    padding: 0 !important;\n" +
                    "    vertical-align: middle !important;\n" +
                    "  }\n" +
                    "  mjx-container:not([display=\"true\"]) svg {\n" +
                    "    display: inline !important;\n" +
                    "    vertical-align: -0.15em !important;\n" +
                    "  }\n" +
                    "  /* Công thức toán khối ($$...$$) đứng riêng 1 dòng căn giữa */\n" +
                    "  mjx-container[display=\"true\"] {\n" +
                    "    display: block !important;\n" +
                    "    margin: 0.8em auto !important;\n" +
                    "    text-align: center !important;\n" +
                    "    overflow-x: auto !important;\n" +
                    "    overflow-y: hidden !important;\n" +
                    "    max-width: 100% !important;\n" +
                    "  }\n" +
                    "  mjx-container[display=\"true\"] svg {\n" +
                    "    display: inline-block !important;\n" +
                    "    max-width: 100% !important;\n" +
                    "  }\n" +
                    "</style>\n";

                // Thay thế cấu hình MathJax cũ bằng cấu hình nâng cấp SVG (bắt buộc dùng Matcher.quoteReplacement)
                String step1 = rawHtml.replaceAll(
                    "(?s)<script>\\s*window\\.MathJax\\s*=\\s*\\{.*?\\};?\\s*</script>",
                    java.util.regex.Matcher.quoteReplacement(enhancedConfig)
                );

                // Thay thế link CDN MathJax bằng link file:///android_asset/mathjax/tex-mml-svg.js cục bộ
                String processedHtml = step1.replaceAll(
                    "(?i)<script[^>]*src=[\"'][^\"']*mathjax[^\"']*[\"'][^>]*>\\s*</script>",
                    java.util.regex.Matcher.quoteReplacement("<script id=\"MathJax-script\" async src=\"file:///android_asset/mathjax/tex-mml-svg.js\"></script>")
                );

                webView.loadDataWithBaseURL("file:///android_asset/" + targetPath, processedHtml, "text/html", "UTF-8", null);
            } catch (Exception e) {
                e.printStackTrace();
                webView.loadUrl("file:///android_asset/" + targetPath);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}