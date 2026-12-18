package app.avisos.notas;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class LinkKit {
    public static String meta(String str) {
        if (str == null || str.length() == 0) {
            return "{}";
        }
        HttpURLConnection httpURLConnection = null;
        try {
            URL url = new URL(str);
            String protocol = url.getProtocol();
            if (!"http".equals(protocol) && !"https".equals(protocol)) {
                return "{}";
            }
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) url.openConnection();
            try {
                httpURLConnection2.setConnectTimeout(2500);
                httpURLConnection2.setReadTimeout(3000);
                httpURLConnection2.setInstanceFollowRedirects(true);
                httpURLConnection2.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) Notas");
                httpURLConnection2.setRequestProperty("Accept", "text/html,application/xhtml+xml");
                if (httpURLConnection2.getResponseCode() / 100 != 2) {
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th) {
                        }
                    }
                    return "{}";
                }
                InputStream inputStream = httpURLConnection2.getInputStream();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[8192];
                int i = 0;
                do {
                    int i2 = inputStream.read(bArr);
                    if (i2 <= 0) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, i2);
                    i += i2;
                } while (i <= 200000);
                inputStream.close();
                String string = byteArrayOutputStream.toString("UTF-8");
                String strMetaContent = metaContent(string, "og:title");
                if (vacio(strMetaContent)) {
                    strMetaContent = metaContent(string, "twitter:title");
                }
                if (vacio(strMetaContent)) {
                    Matcher matcher = Pattern.compile("<title[^>]*>([^<]{1,300})</title>", 34).matcher(string);
                    if (matcher.find()) {
                        strMetaContent = matcher.group(1);
                    }
                }
                String strMetaContent2 = metaContent(string, "og:image");
                if (vacio(strMetaContent2)) {
                    strMetaContent2 = metaContent(string, "og:image:url");
                }
                if (vacio(strMetaContent2)) {
                    strMetaContent2 = metaContent(string, "twitter:image");
                }
                String str2 = "{\"title\":" + js(strMetaContent) + ",\"image\":" + js(strMetaContent2) + ",\"site\":" + js(metaContent(string, "og:site_name")) + "}";
                if (httpURLConnection2 != null) {
                    try {
                        httpURLConnection2.disconnect();
                    } catch (Throwable th2) {
                    }
                }
                return str2;
            } catch (Throwable th3) {
                httpURLConnection = httpURLConnection2;
            }
        } catch (Throwable th4) {
        }
        if (httpURLConnection != null) {
            try {
                httpURLConnection.disconnect();
            } catch (Throwable th5) {
            }
        }
        return "{}";
    }

    private static boolean vacio(String str) {
        return str == null || str.trim().length() == 0;
    }

    private static String metaContent(String str, String str2) {
        Matcher matcher = Pattern.compile("<meta[^>]*>", 2).matcher(str);
        String lowerCase = str2.toLowerCase();
        while (matcher.find()) {
            String strGroup = matcher.group();
            if (strGroup.toLowerCase().contains(lowerCase)) {
                String strAttr = attr(strGroup, "content");
                if (!vacio(strAttr)) {
                    return strAttr;
                }
            }
        }
        return null;
    }

    private static String attr(String str, String str2) {
        Matcher matcher = Pattern.compile(str2 + "\\s*=\\s*(\"([^\"]*)\"|'([^']*)')", 2).matcher(str);
        if (matcher.find()) {
            return matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
        }
        return null;
    }

    private static String js(String str) {
        if (str == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt == '\"' || cCharAt == '\\') {
                sb.append('\\').append(cCharAt);
            } else if (cCharAt == '\n') {
                sb.append("\\n");
            } else if (cCharAt == '\r') {
                sb.append("\\r");
            } else if (cCharAt == '\t') {
                sb.append("\\t");
            } else if (cCharAt < ' ') {
                sb.append(' ');
            } else {
                sb.append(cCharAt);
            }
        }
        return sb.append('\"').toString();
    }
}
