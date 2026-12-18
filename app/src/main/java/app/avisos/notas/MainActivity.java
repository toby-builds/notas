package app.avisos.notas;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    static final int REQ_FILE = 1;
    static final int REQ_PERM = 2;
    Uri camUri;
    ValueCallback<Uri[]> chooser;
    PermissionRequest pendingPerm;
    WebView wv;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setSoftInputMode(16);
        boolean z = (getResources().getConfiguration().uiMode & 48) == 32 ? REQ_FILE : false;
        int i = z ? -16777216 : -855305;
        getWindow().setBackgroundDrawable(new ColorDrawable(i));
        getWindow().setStatusBarColor(i);
        getWindow().setNavigationBarColor(i);
        int systemUiVisibility = getWindow().getDecorView().getSystemUiVisibility();
        getWindow().getDecorView().setSystemUiVisibility(z ? systemUiVisibility & (-8193) : systemUiVisibility | 8192);
        WebView webView = new WebView(this);
        this.wv = webView;
        webView.setBackgroundColor(i);
        if (Build.VERSION.SDK_INT >= 26) {
            this.wv.setImportantForAutofill(8);
            getWindow().getDecorView().setImportantForAutofill(8);
        }
        setContentView(this.wv);
        WebSettings settings = this.wv.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        this.wv.addJavascriptInterface(new Bridge(), "AndroidBridge");
        this.wv.setWebViewClient(new WebViewClient() { // from class: app.avisos.notas.MainActivity.1
            @Override // android.webkit.WebViewClient
            public WebResourceResponse shouldInterceptRequest(WebView webView2, WebResourceRequest webResourceRequest) {
                Uri url = webResourceRequest.getUrl();
                if (!"appassets.androidplatform.net".equals(url.getHost())) {
                    return null;
                }
                String path = url.getPath();
                if (path == null || path.equals("/") || path.isEmpty()) {
                    path = "/index.html";
                }
                String strSubstring = path.substring(MainActivity.REQ_FILE);
                try {
                    InputStream inputStreamOpen = MainActivity.this.getAssets().open("web/" + strSubstring);
                    String strMimeOf = MainActivity.mimeOf(strSubstring);
                    WebResourceResponse webResourceResponse = new WebResourceResponse(strMimeOf, (strMimeOf.startsWith("text/") || strMimeOf.contains("javascript")) ? "utf-8" : null, inputStreamOpen);
                    HashMap map = new HashMap();
                    map.put("Access-Control-Allow-Origin", "*");
                    webResourceResponse.setResponseHeaders(map);
                    return webResourceResponse;
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0]));
                }
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView2, WebResourceRequest webResourceRequest) {
                Uri url = webResourceRequest.getUrl();
                if ("appassets.androidplatform.net".equals(url.getHost())) {
                    return false;
                }
                try {
                    MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", url));
                    return true;
                } catch (Exception e) {
                    return true;
                }
            }
        });
        this.wv.setWebChromeClient(new AnonymousClass2());
        watchNet();
        this.wv.loadUrl("https://appassets.androidplatform.net/index.html");
    }

    /* JADX INFO: renamed from: app.avisos.notas.MainActivity$2, reason: invalid class name */
    class AnonymousClass2 extends WebChromeClient {
        AnonymousClass2() {
        }

        @Override // android.webkit.WebChromeClient
        public void onPermissionRequest(final PermissionRequest permissionRequest) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: app.avisos.notas.MainActivity$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m1lambda$onPermissionRequest$0$appavisosnotasMainActivity$2(permissionRequest);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onPermissionRequest$0$app-avisos-notas-MainActivity$2, reason: not valid java name */
        /* synthetic */ void m1lambda$onPermissionRequest$0$appavisosnotasMainActivity$2(PermissionRequest permissionRequest) {
            ArrayList arrayList = new ArrayList();
            String[] resources = permissionRequest.getResources();
            int length = resources.length;
            for (int i = 0; i < length; i += MainActivity.REQ_FILE) {
                if (resources[i].equals("android.webkit.resource.AUDIO_CAPTURE") && MainActivity.this.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                    arrayList.add("android.permission.RECORD_AUDIO");
                }
            }
            if (arrayList.isEmpty()) {
                permissionRequest.grant(permissionRequest.getResources());
            } else {
                MainActivity.this.pendingPerm = permissionRequest;
                MainActivity.this.requestPermissions((String[]) arrayList.toArray(new String[0]), MainActivity.REQ_PERM);
            }
        }

        @Override // android.webkit.WebChromeClient
        public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> valueCallback, WebChromeClient.FileChooserParams fileChooserParams) {
            if (MainActivity.this.chooser != null) {
                MainActivity.this.chooser.onReceiveValue(null);
            }
            MainActivity.this.chooser = valueCallback;
            try {
                if (fileChooserParams.isCaptureEnabled() && MainActivity.this.checkSelfPermission("android.permission.CAMERA") != 0) {
                    MainActivity.this.requestPermissions(new String[]{"android.permission.CAMERA"}, 3);
                    MainActivity.this.chooser.onReceiveValue(null);
                    MainActivity.this.chooser = null;
                    return true;
                }
                if (fileChooserParams.isCaptureEnabled()) {
                    MainActivity.this.camUri = Uri.parse("content://app.avisos.notas.prueba.photos/p/foto" + System.currentTimeMillis() + ".jpg");
                    Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
                    intent.putExtra("output", MainActivity.this.camUri);
                    intent.addFlags(3);
                    intent.setClipData(ClipData.newRawUri("foto", MainActivity.this.camUri));
                    MainActivity.this.startActivityForResult(intent, MainActivity.REQ_FILE);
                } else {
                    MainActivity.this.startActivityForResult(fileChooserParams.createIntent(), MainActivity.REQ_FILE);
                }
                return true;
            } catch (Exception e) {
                MainActivity.this.chooser.onReceiveValue(null);
                MainActivity.this.chooser = null;
                return false;
            }
        }
    }

    static String mimeOf(String str) {
        if (str.endsWith(".html")) {
            return "text/html";
        }
        if (str.endsWith(".js")) {
            return "text/javascript";
        }
        if (str.endsWith(".css")) {
            return "text/css";
        }
        if (str.endsWith(".ttf")) {
            return "font/ttf";
        }
        if (str.endsWith(".png")) {
            return "image/png";
        }
        if (str.endsWith(".gz")) {
            return "application/gzip";
        }
        return str.endsWith(".json") ? "application/json" : "application/octet-stream";
    }

    /* JADX WARN: Code duplicated, block: B:24:0x004b  */
    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        Uri[] uriArr;
        Uri data;
        if (i != REQ_FILE || this.chooser == null) {
            return;
        }
        if (i2 != -1) {
            uriArr = null;
        } else {
            if (intent != null && intent.getData() != null) {
                data = intent.getData();
            } else if (intent == null || intent.getClipData() == null) {
                data = this.camUri;
                if (data == null) {
                    uriArr = null;
                }
            } else {
                int itemCount = intent.getClipData().getItemCount();
                Uri[] uriArr2 = new Uri[itemCount];
                for (int i3 = 0; i3 < itemCount; i3 += REQ_FILE) {
                    uriArr2[i3] = intent.getClipData().getItemAt(i3).getUri();
                }
                uriArr = uriArr2;
            }
            uriArr = new Uri[]{data};
        }
        this.chooser.onReceiveValue(uriArr);
        this.chooser = null;
        this.camUri = null;
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        PermissionRequest permissionRequest;
        if (i != REQ_PERM || (permissionRequest = this.pendingPerm) == null) {
            return;
        }
        boolean z = false;
        if (iArr.length > 0 && iArr[0] == 0) {
            z = true;
        }
        if (z) {
            permissionRequest.grant(permissionRequest.getResources());
        } else {
            permissionRequest.deny();
        }
        this.pendingPerm = null;
    }

    /* JADX INFO: renamed from: lambda$onKeyDown$0$app-avisos-notas-MainActivity, reason: not valid java name */
    /* synthetic */ void m0lambda$onKeyDown$0$appavisosnotasMainActivity(String str) {
        if ("true".equals(str)) {
            return;
        }
        finish();
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return super.onKeyDown(i, keyEvent);
        }
        this.wv.evaluateJavascript("(window.notasBack?window.notasBack():false)", new ValueCallback() { // from class: app.avisos.notas.MainActivity$$ExternalSyntheticLambda0
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                this.f$0.m0lambda$onKeyDown$0$appavisosnotasMainActivity((String) obj);
            }
        });
        return true;
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        WebView webView = this.wv;
        if (webView != null) {
            webView.evaluateJavascript("window.themeChanged&&window.themeChanged()", null);
        }
    }

    boolean netOk() {
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork == null) {
                return false;
            }
            NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
            return networkCapabilities != null && networkCapabilities.hasCapability(12) && networkCapabilities.hasCapability(16);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: renamed from: app.avisos.notas.MainActivity$3, reason: invalid class name */
    class AnonymousClass3 extends ConnectivityManager.NetworkCallback {
        AnonymousClass3() {
        }

        /* JADX INFO: renamed from: lambda$ping$0$app-avisos-notas-MainActivity$3, reason: not valid java name */
        /* synthetic */ void m2lambda$ping$0$appavisosnotasMainActivity$3() {
            MainActivity.this.wv.evaluateJavascript("window.netChanged&&window.netChanged()", null);
        }

        void ping() {
            if (MainActivity.this.wv != null) {
                MainActivity.this.wv.post(new Runnable() { // from class: app.avisos.notas.MainActivity$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m2lambda$ping$0$appavisosnotasMainActivity$3();
                    }
                });
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onAvailable(Network network) {
            ping();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            ping();
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            ping();
        }
    }

    void watchNet() {
        try {
            ((ConnectivityManager) getSystemService("connectivity")).registerDefaultNetworkCallback(new AnonymousClass3());
        } catch (Throwable th) {
        }
    }

    class Bridge {
        @JavascriptInterface
        public void bars(String str, String str2) {
            int color;
            try {
                color = Color.parseColor(str);
            } catch (IllegalArgumentException unused) {
                color = -16777216;
            }
            MainActivity.this.getWindow().setStatusBarColor(color);
            MainActivity.this.getWindow().setNavigationBarColor(color);
            View decorView = MainActivity.this.getWindow().getDecorView();
            int systemUiVisibility = decorView.getSystemUiVisibility() & (-8209);
            if ("l".equals(str2)) {
                systemUiVisibility |= 8208;
            }
            decorView.setSystemUiVisibility(systemUiVisibility);
        }

        @JavascriptInterface
        public String linkMeta(String str) {
            return LinkKit.meta(str);
        }

        @JavascriptInterface
        public void pdfClose() {
            PdfKit.close();
        }

        @JavascriptInterface
        public int pdfOpen(String str) {
            return PdfKit.open(str);
        }

        @JavascriptInterface
        public String pdfPage(int i, int i2) {
            return PdfKit.page(i, i2);
        }

        Bridge() {
        }

        SharedPreferences sp() {
            return MainActivity.this.getSharedPreferences("bio", 0);
        }

        void js(final String str) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: app.avisos.notas.MainActivity$Bridge$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m3lambda$js$0$appavisosnotasMainActivity$Bridge(str);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$js$0$app-avisos-notas-MainActivity$Bridge, reason: not valid java name */
        /* synthetic */ void m3lambda$js$0$appavisosnotasMainActivity$Bridge(String str) {
            MainActivity.this.wv.evaluateJavascript(str, null);
        }

        void res(boolean z, String str) {
            js("window.bioResult&&window.bioResult(" + z + "," + JSONObject.quote(str) + ")");
        }

        @JavascriptInterface
        public boolean bioAvailable() {
            try {
                if (Build.VERSION.SDK_INT < 29) {
                    return false;
                }
                BiometricManager biometricManager = (BiometricManager) MainActivity.this.getSystemService(BiometricManager.class);
                return (Build.VERSION.SDK_INT >= 30 ? biometricManager.canAuthenticate(15) : biometricManager.canAuthenticate()) == 0;
            } catch (Throwable th) {
                return false;
            }
        }

        SharedPreferences rp() {
            return MainActivity.this.getSharedPreferences("rem", 0);
        }

        @JavascriptInterface
        public boolean isDark() {
            return (MainActivity.this.getResources().getConfiguration().uiMode & 48) == 32;
        }

        @JavascriptInterface
        public boolean remAvail() {
            return true;
        }

        @JavascriptInterface
        public boolean remOn() {
            return rp().contains("ct") && rp().contains("iv");
        }

        @JavascriptInterface
        public void remClear() {
            rp().edit().clear().apply();
            try {
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                keyStore.load(null);
                keyStore.deleteEntry("notas_dev");
            } catch (Throwable th) {
            }
        }

        @JavascriptInterface
        public boolean remSave(String str) {
            try {
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                keyStore.load(null);
                if (!keyStore.containsAlias("notas_dev")) {
                    KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
                    keyGenerator.init(new KeyGenParameterSpec.Builder("notas_dev", 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
                    keyGenerator.generateKey();
                }
                SecretKey secretKey = (SecretKey) keyStore.getKey("notas_dev", null);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(MainActivity.REQ_FILE, secretKey);
                rp().edit().putString("ct", Base64.encodeToString(cipher.doFinal(str.getBytes("UTF-8")), MainActivity.REQ_PERM)).putString("iv", Base64.encodeToString(cipher.getIV(), MainActivity.REQ_PERM)).apply();
                return true;
            } catch (Throwable th) {
                return false;
            }
        }

        @JavascriptInterface
        public String remGet() {
            try {
                if (!remOn()) {
                    return "";
                }
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                keyStore.load(null);
                SecretKey secretKey = (SecretKey) keyStore.getKey("notas_dev", null);
                if (secretKey == null) {
                    return "";
                }
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(MainActivity.REQ_PERM, secretKey, new GCMParameterSpec(128, Base64.decode(rp().getString("iv", ""), MainActivity.REQ_PERM)));
                return new String(cipher.doFinal(Base64.decode(rp().getString("ct", ""), MainActivity.REQ_PERM)), "UTF-8");
            } catch (Throwable th) {
                return "";
            }
        }

        @JavascriptInterface
        public void sharePub(String str) {
            MainActivity.this.getSharedPreferences("share", 0).edit().putString("pub", str).apply();
        }

        @JavascriptInterface
        public String inboxList() {
            try {
                JSONArray jSONArray = new JSONArray();
                File[] fileArrListFiles = new File(MainActivity.this.getFilesDir(), "inbox").listFiles();
                if (fileArrListFiles == null) {
                    return "[]";
                }
                Arrays.sort(fileArrListFiles);
                int length = fileArrListFiles.length;
                int i = 0;
                int i2 = 0;
                while (i < length) {
                    File file = fileArrListFiles[i];
                    int i3 = i2 + MainActivity.REQ_FILE;
                    if (i2 >= 200) {
                        break;
                    }
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    FileInputStream fileInputStream = new FileInputStream(file);
                    byte[] bArr = new byte[8192];
                    while (true) {
                        int i4 = fileInputStream.read(bArr);
                        if (i4 > 0) {
                            byteArrayOutputStream.write(bArr, 0, i4);
                        }
                    }
                    fileInputStream.close();
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("n", file.getName());
                    jSONObject.put("d", byteArrayOutputStream.toString("UTF-8"));
                    jSONArray.put(jSONObject);
                    i += MainActivity.REQ_FILE;
                    i2 = i3;
                }
                return jSONArray.toString();
            } catch (Throwable th) {
                return "[]";
            }
        }

        @JavascriptInterface
        public String inboxNames() {
            try {
                JSONArray jSONArray = new JSONArray();
                File[] fileArrListFiles = new File(MainActivity.this.getFilesDir(), "inbox").listFiles();
                if (fileArrListFiles == null) {
                    return "[]";
                }
                Arrays.sort(fileArrListFiles);
                int length = fileArrListFiles.length;
                int i = 0;
                int i2 = 0;
                while (i < length) {
                    File file = fileArrListFiles[i];
                    int i3 = i2 + MainActivity.REQ_FILE;
                    if (i2 >= 200) {
                        break;
                    }
                    jSONArray.put(file.getName());
                    i += MainActivity.REQ_FILE;
                    i2 = i3;
                }
                return jSONArray.toString();
            } catch (Throwable th) {
                return "[]";
            }
        }

        @JavascriptInterface
        public String inboxGet(String str) {
            try {
                if (!str.contains("/") && !str.contains("..")) {
                    File file = new File(new File(MainActivity.this.getFilesDir(), "inbox"), str);
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    FileInputStream fileInputStream = new FileInputStream(file);
                    byte[] bArr = new byte[65536];
                    while (true) {
                        int i = fileInputStream.read(bArr);
                        if (i <= 0) {
                            fileInputStream.close();
                            return byteArrayOutputStream.toString("UTF-8");
                        }
                        byteArrayOutputStream.write(bArr, 0, i);
                    }
                }
                return "";
            } catch (Throwable th) {
                return "";
            }
        }

        @JavascriptInterface
        public void inboxDel(String str) {
            try {
                if (!str.contains("/") && !str.contains("..")) {
                    new File(new File(MainActivity.this.getFilesDir(), "inbox"), str).delete();
                }
            } catch (Throwable th) {
            }
        }

        @JavascriptInterface
        public void inboxClear() {
            try {
                File[] fileArrListFiles = new File(MainActivity.this.getFilesDir(), "inbox").listFiles();
                if (fileArrListFiles != null) {
                    int length = fileArrListFiles.length;
                    for (int i = 0; i < length; i += MainActivity.REQ_FILE) {
                        fileArrListFiles[i].delete();
                    }
                }
                MainActivity.this.getSharedPreferences("share", 0).edit().clear().apply();
            } catch (Throwable th) {
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* JADX INFO: renamed from: delTree, reason: merged with bridge method [inline-methods] */
        public void m7lambda$shareOut$2$appavisosnotasMainActivity$Bridge(File file) {
            try {
                File[] fileArrListFiles = file.listFiles();
                if (fileArrListFiles != null) {
                    int length = fileArrListFiles.length;
                    for (int i = 0; i < length; i += MainActivity.REQ_FILE) {
                        fileArrListFiles[i].delete();
                    }
                }
                file.delete();
            } catch (Throwable th) {
            }
        }

        @JavascriptInterface
        public void shareClean() {
            m7lambda$shareOut$2$appavisosnotasMainActivity$Bridge(new File(MainActivity.this.getCacheDir(), "share"));
        }

        @JavascriptInterface
        public String shareOut(String str, String str2, String str3) {
            final Intent intent;
            try {
                File file = new File(MainActivity.this.getCacheDir(), "share");
                m7lambda$shareOut$2$appavisosnotasMainActivity$Bridge(file);
                file.mkdirs();
                JSONArray jSONArray = new JSONArray(str3);
                ArrayList<? extends Parcelable> arrayList = new ArrayList<>();
                ArrayList arrayList2 = new ArrayList();
                StringBuilder sb = new StringBuilder();
                long length = 0;
                int i = 0;
                while (i < jSONArray.length()) {
                    JSONObject jSONObject = jSONArray.getJSONObject(i);
                    String strReplaceAll = jSONObject.getString("n").replaceAll("[^A-Za-z0-9._-]", "_");
                    if (strReplaceAll.isEmpty() || strReplaceAll.startsWith(".")) {
                        strReplaceAll = "archivo" + i;
                    }
                    byte[] bArrDecode = Base64.decode(jSONObject.getString("d"), 0);
                    File file2 = new File(file, strReplaceAll);
                    JSONArray jSONArray2 = jSONArray;
                    FileOutputStream fileOutputStream = new FileOutputStream(file2);
                    fileOutputStream.write(bArrDecode);
                    fileOutputStream.close();
                    File file3 = file;
                    if (file2.length() != bArrDecode.length) {
                        return "ERR|No se pudo escribir " + strReplaceAll + " (" + file2.length() + " de " + bArrDecode.length + " bytes)";
                    }
                    Uri uri = Uri.parse("content://app.avisos.notas.prueba.photos/s/" + Uri.encode(strReplaceAll));
                    try {
                        InputStream inputStreamOpenInputStream = MainActivity.this.getContentResolver().openInputStream(uri);
                        int i2 = inputStreamOpenInputStream.read();
                        inputStreamOpenInputStream.close();
                        if (i2 < 0 && bArrDecode.length > 0) {
                            return "ERR|El proveedor devolvió un archivo vacío: " + strReplaceAll;
                        }
                        arrayList.add(uri);
                        arrayList2.add(jSONObject.optString("m", "application/octet-stream"));
                        length += (long) bArrDecode.length;
                        sb.append(strReplaceAll).append(" ").append(bArrDecode.length / 1024).append(" KB; ");
                        i += MainActivity.REQ_FILE;
                        jSONArray = jSONArray2;
                        file = file3;
                    } catch (Throwable th) {
                        return "ERR|El proveedor no puede leer " + strReplaceAll + ": " + th;
                    }
                }
                final File file4 = file;
                if (arrayList.isEmpty()) {
                    intent = new Intent("android.intent.action.SEND");
                    intent.setType("text/plain");
                    intent.putExtra("android.intent.extra.TEXT", str2);
                    if (!str.isEmpty()) {
                        intent.putExtra("android.intent.extra.SUBJECT", str);
                    }
                } else {
                    if (arrayList.size() == MainActivity.REQ_FILE) {
                        intent = new Intent("android.intent.action.SEND");
                        intent.setType((String) arrayList2.get(0));
                        intent.putExtra("android.intent.extra.STREAM", arrayList.get(0));
                    } else {
                        Intent intent2 = new Intent("android.intent.action.SEND_MULTIPLE");
                        String str4 = ((String) arrayList2.get(0)).split("/")[0];
                        Iterator it = arrayList2.iterator();
                        boolean z = MainActivity.REQ_FILE;
                        while (it.hasNext()) {
                            if (!((String) it.next()).startsWith(str4 + "/")) {
                                z = false;
                            }
                        }
                        intent2.setType(z ? str4 + "/*" : "*/*");
                        intent2.putParcelableArrayListExtra("android.intent.extra.STREAM", arrayList);
                        intent = intent2;
                    }
                    if (!str.isEmpty()) {
                        intent.putExtra("android.intent.extra.SUBJECT", str);
                    }
                    ClipData clipDataNewRawUri = ClipData.newRawUri("nota", (Uri) arrayList.get(0));
                    for (int i3 = MainActivity.REQ_FILE; i3 < arrayList.size(); i3 += MainActivity.REQ_FILE) {
                        clipDataNewRawUri.addItem(new ClipData.Item((Uri) arrayList.get(i3)));
                    }
                    intent.setClipData(clipDataNewRawUri);
                    intent.addFlags(MainActivity.REQ_FILE);
                }
                MainActivity.this.runOnUiThread(new Runnable() { // from class: app.avisos.notas.MainActivity$Bridge$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m6lambda$shareOut$1$appavisosnotasMainActivity$Bridge(intent);
                    }
                });
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: app.avisos.notas.MainActivity$Bridge$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m7lambda$shareOut$2$appavisosnotasMainActivity$Bridge(file4);
                    }
                }, 600000L);
                return "OK|" + arrayList.size() + "|" + (length / 1024) + "|" + ((Object) sb) + "tipo " + intent.getType();
            } catch (Throwable th2) {
                return "ERR|" + th2;
            }
        }

        /* JADX INFO: renamed from: lambda$shareOut$1$app-avisos-notas-MainActivity$Bridge, reason: not valid java name */
        /* synthetic */ void m6lambda$shareOut$1$appavisosnotasMainActivity$Bridge(Intent intent) {
            try {
                MainActivity.this.startActivity(Intent.createChooser(intent, "Compartir nota"));
            } catch (Throwable th) {
                MainActivity.this.wv.evaluateJavascript("window.shareErr&&window.shareErr('" + String.valueOf(th).replace("\\", "/").replace("'", " ").replace("\n", " ") + "')", null);
            }
        }

        @JavascriptInterface
        public boolean netOnline() {
            return MainActivity.this.netOk();
        }

        @JavascriptInterface
        public boolean bioEnrolled() {
            return sp().contains("ct") && sp().contains("iv");
        }

        @JavascriptInterface
        public void bioClear() {
            sp().edit().clear().apply();
            try {
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                keyStore.load(null);
                keyStore.deleteEntry("notas_bio");
            } catch (Throwable th) {
            }
        }

        void prompt(final Cipher cipher, final boolean z, final String str) {
            MainActivity.this.runOnUiThread(new Runnable() { // from class: app.avisos.notas.MainActivity$Bridge$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m5lambda$prompt$4$appavisosnotasMainActivity$Bridge(z, cipher, str);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$prompt$4$app-avisos-notas-MainActivity$Bridge, reason: not valid java name */
        /* synthetic */ void m5lambda$prompt$4$appavisosnotasMainActivity$Bridge(final boolean z, Cipher cipher, final String str) {
            try {
                BiometricPrompt.Builder subtitle = new BiometricPrompt.Builder(MainActivity.this).setTitle("Notas").setSubtitle(z ? "Activa la huella" : "Desbloquear con huella");
                if (Build.VERSION.SDK_INT >= 30) {
                    subtitle.setAllowedAuthenticators(15);
                }
                subtitle.setNegativeButton("Usar contraseña", MainActivity.this.getMainExecutor(), new DialogInterface.OnClickListener() { // from class: app.avisos.notas.MainActivity$Bridge$$ExternalSyntheticLambda2
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        this.f$0.m4lambda$prompt$3$appavisosnotasMainActivity$Bridge(dialogInterface, i);
                    }
                });
                subtitle.build().authenticate(new BiometricPrompt.CryptoObject(cipher), new CancellationSignal(), MainActivity.this.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() { // from class: app.avisos.notas.MainActivity.Bridge.1
                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult authenticationResult) {
                        try {
                            Cipher cipher2 = authenticationResult.getCryptoObject().getCipher();
                            if (z) {
                                Bridge.this.sp().edit().putString("ct", Base64.encodeToString(cipher2.doFinal(str.getBytes("UTF-8")), MainActivity.REQ_PERM)).putString("iv", Base64.encodeToString(cipher2.getIV(), MainActivity.REQ_PERM)).apply();
                                Bridge.this.res(true, "");
                            } else {
                                Bridge.this.res(true, new String(cipher2.doFinal(Base64.decode(Bridge.this.sp().getString("ct", ""), MainActivity.REQ_PERM)), "UTF-8"));
                            }
                        } catch (Throwable th) {
                            Bridge.this.res(false, "dec: " + th);
                        }
                    }

                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationError(int i, CharSequence charSequence) {
                        Bridge.this.res(false, (i == 10 || i == 13) ? "cancel" : "e" + i + ": " + ((Object) charSequence));
                    }

                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationFailed() {
                    }
                });
            } catch (Throwable th) {
                res(false, "prompt: " + th);
            }
        }

        /* JADX INFO: renamed from: lambda$prompt$3$app-avisos-notas-MainActivity$Bridge, reason: not valid java name */
        /* synthetic */ void m4lambda$prompt$3$appavisosnotasMainActivity$Bridge(DialogInterface dialogInterface, int i) {
            res(false, "cancel");
        }

        @JavascriptInterface
        public void bioEnroll(String str) {
            try {
                bioClear();
                KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
                KeyGenParameterSpec.Builder invalidatedByBiometricEnrollment = new KeyGenParameterSpec.Builder("notas_bio", 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).setUserAuthenticationRequired(true).setInvalidatedByBiometricEnrollment(true);
                if (Build.VERSION.SDK_INT >= 30) {
                    invalidatedByBiometricEnrollment.setUserAuthenticationParameters(0, MainActivity.REQ_PERM);
                }
                keyGenerator.init(invalidatedByBiometricEnrollment.build());
                SecretKey secretKeyGenerateKey = keyGenerator.generateKey();
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(MainActivity.REQ_FILE, secretKeyGenerateKey);
                prompt(cipher, true, str);
            } catch (Throwable th) {
                res(false, "enroll: " + th);
            }
        }

        @JavascriptInterface
        public void bioUnlock() {
            String str;
            try {
                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                keyStore.load(null);
                SecretKey secretKey = (SecretKey) keyStore.getKey("notas_bio", null);
                byte[] bArrDecode = Base64.decode(sp().getString("iv", ""), MainActivity.REQ_PERM);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(MainActivity.REQ_PERM, secretKey, new GCMParameterSpec(128, bArrDecode));
                prompt(cipher, false, null);
            } catch (KeyPermanentlyInvalidatedException e) {
                str = "invalid";
                res(false, str);
            } catch (Throwable th) {
                str = "key: " + th;
                res(false, str);
            }
        }

        @JavascriptInterface
        public void copyText(String str) {
            ((ClipboardManager) MainActivity.this.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("Notas", str));
        }

        @JavascriptInterface
        public void openUrl(String str) {
            try {
                MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
            } catch (Exception e) {
            }
        }

        @JavascriptInterface
        public boolean saveFile(String str, String str2, String str3) {
            try {
                byte[] bArrDecode = Base64.decode(str3, 0);
                ContentValues contentValues = new ContentValues();
                contentValues.put("_display_name", str);
                contentValues.put("mime_type", str2);
                if (Build.VERSION.SDK_INT < 29) {
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), str));
                    fileOutputStream.write(bArrDecode);
                    fileOutputStream.close();
                    return true;
                }
                contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                OutputStream outputStreamOpenOutputStream = MainActivity.this.getContentResolver().openOutputStream(MainActivity.this.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues));
                outputStreamOpenOutputStream.write(bArrDecode);
                outputStreamOpenOutputStream.close();
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
