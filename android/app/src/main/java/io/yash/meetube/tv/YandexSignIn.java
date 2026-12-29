// Yandex's sign-in on the TV itself, for Yandex's lively voices (YandexAccount): Yandex's own pages in a web view of
// their own over the app, moved about with the remote's arrows (the web view's spatial navigation, on where there is no
// touch screen), signed in there by Yandex's QR code with the phone's camera (or the Yandex ID app), or by login. Once access is
// allowed, Yandex sends the web view to its page that shows the code (oauth.yandex.ru/verification_code?code=...): the
// code is taken from that address before the page loads, and handed back to MainActivity, which asks Yandex for the
// token. Nothing is typed. Only Yandex's sites open here; the web view has no bridge to the app, and the TV keeps no
// Yandex session: Yandex's cookies and storage are forgotten as the sign-in starts and ends.
package io.yash.meetube.tv;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.regex.Pattern;

public class YandexSignIn extends Activity {
    /** The intent's address of the sign-in (YandexAccount.link), and the result's code, state and Yandex's error */
    static final String LINK = "link";
    static final String CODE = "code";
    static final String STATE = "state";
    static final String ERROR = "error";
    private static final String DONE_HOST = "oauth.yandex.ru";
    private static final String DONE_PATH = "/verification_code";
    /** Yandex's own sites (its sign-in goes through several); any other is not opened */
    private static final Pattern YANDEX = Pattern.compile(
            "(^|\\.)(ya\\.ru|yandex\\.(ru|com|net|by|kz|uz|az|kg|md|tj|tm|ee|lv|lt|fr|eu|com\\.tr|com\\.am|com\\.ge|co\\.il))$");
    /** Where Yandex's sign-in keeps cookies and storage (forget) */
    private static final String[] HOSTS = { "oauth.yandex.ru", "passport.yandex.ru", "sso.passport.yandex.ru",
            "id.yandex.ru", "yandex.ru", "www.yandex.ru", "sso.yandex.ru", "mc.yandex.ru", "ya.ru", "passport.ya.ru",
            "sso.ya.ru", "id.ya.ru", "yandex.com", "passport.yandex.com", "sso.yandex.com" };

    private WebView web;
    /** The result was given (the code page seen, or Yandex's error) */
    private boolean done;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String link = getIntent().getStringExtra(LINK);
        if (link == null || !link.startsWith("https://" + DONE_HOST + "/authorize?")) {
            finish();
            return;
        }
        forget();
        web = new WebView(this);
        MainActivity.opaque(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setUserAgentString(asBrowser(s.getUserAgentString()));
        s.setTextZoom(100);
        // Yandex's pages laid out at 1280 wide, as the app's own (at the screen's density, its sign-in's QR code ran
        // off the bottom of a 1080p screen)
        web.setInitialScale(Math.max(1, getResources().getDisplayMetrics().widthPixels * 100 / 1280));
        web.setWebViewClient(new WebViewClient() {
            @Override
            @TargetApi(Build.VERSION_CODES.N)
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // (frames inside Yandex's pages load as they ask)
                return request.isForMainFrame() && stopsAt(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return stopsAt(Uri.parse(url));
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                // (a navigation the calls above did not see: a form's answer, a redirect on an older web view)
                if (stopsAt(Uri.parse(url))) {
                    view.stopLoading();
                }
            }

            @Override
            @TargetApi(Build.VERSION_CODES.O)
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                // (its page's process ended: the sign-in is given up, the app's own page is not taken with it)
                finishWith(RESULT_CANCELED, null);
                return true;
            }
        });
        setContentView(web);
        web.requestFocus();
        web.loadUrl(link);
    }

    /** Whether the web view does not open this address: Yandex's code page (the result taken from it), or another
     * site's */
    private boolean stopsAt(Uri uri) {
        if (uri == null || done) {
            return true;
        }
        String host = uri.getHost();
        if ("https".equals(uri.getScheme()) && DONE_HOST.equals(host) && DONE_PATH.equals(uri.getPath())) {
            Intent result = new Intent()
                    .putExtra(CODE, uri.getQueryParameter("code"))
                    .putExtra(STATE, uri.getQueryParameter("state"))
                    .putExtra(ERROR, uri.getQueryParameter("error"));
            finishWith(RESULT_OK, result);
            return true;
        }
        return !("https".equals(uri.getScheme()) && host != null && YANDEX.matcher(host).find());
    }

    private void finishWith(int code, Intent result) {
        if (done) {
            return;
        }
        done = true;
        setResult(code, result);
        finish();
    }

    /** Back goes back a page of Yandex's, and from its first closes the sign-in */
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK && web != null) {
            if (e.getAction() == KeyEvent.ACTION_UP) {
                if (web.canGoBack()) {
                    web.goBack();
                } else {
                    finishWith(RESULT_CANCELED, null);
                }
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            ((ViewGroup) web.getParent()).removeView(web);
            web.destroy();
            web = null;
            forget();
        }
        super.onDestroy();
    }

    /** The web view's own name without what marks it as one (Yandex may offer less to an app's web view than to the
     * browser it is built on) */
    private static String asBrowser(String agent) {
        return agent.replace("; wv)", ")").replaceFirst(" Version/[0-9.]+", "");
    }

    /** Yandex's cookies and storage forgotten (the app's web view shares them: YouTube's are kept). The cookie store
     * removes only all at once, so each of Yandex's is set to one that has run out, as its own site set it: on the host
     * alone, or on a domain above it */
    static void forget() {
        CookieManager cookies = CookieManager.getInstance();
        WebStorage storage = WebStorage.getInstance();
        for (String host : HOSTS) {
            String url = "https://" + host + "/";
            storage.deleteOrigin("https://" + host);
            String all = cookies.getCookie(url);
            if (all == null) {
                continue;
            }
            for (String pair : all.split(";")) {
                int eq = pair.indexOf('=');
                String name = (eq < 0 ? pair : pair.substring(0, eq)).trim();
                if (name.isEmpty()) {
                    continue;
                }
                // (and as one kept for the site's own frames alone: Partitioned)
                for (String kept : new String[] { "", "; Partitioned" }) {
                    String gone = name + "=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/; Secure" + kept;
                    cookies.setCookie(url, gone);
                    for (String domain = host; domain.indexOf('.') > 0; domain = domain.substring(domain.indexOf('.') + 1)) {
                        cookies.setCookie(url, gone + "; Domain=." + domain);
                    }
                }
            }
        }
        cookies.flush();
    }
}
