package app.avisos.notas;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

/* JADX INFO: loaded from: classes.dex */
public class PhotoProvider extends ContentProvider {
    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    boolean shared(Uri uri) {
        String path = uri.getPath();
        return path != null && path.startsWith("/s/");
    }

    File fileOf(Uri uri) {
        return new File(getContext().getCacheDir(), (shared(uri) ? "share/" : "photos/") + uri.getLastPathSegment());
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        File fileFileOf = fileOf(uri);
        if (!shared(uri)) {
            if (!fileFileOf.getParentFile().exists()) {
                fileFileOf.getParentFile().mkdirs();
            }
            return ParcelFileDescriptor.open(fileFileOf, str.contains("w") ? 1006632960 : 268435456);
        }
        if (str.contains("w") || !fileFileOf.exists()) {
            throw new FileNotFoundException();
        }
        return ParcelFileDescriptor.open(fileFileOf, 268435456);
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        if (!shared(uri)) {
            return null;
        }
        File fileFileOf = fileOf(uri);
        MatrixCursor matrixCursor = new MatrixCursor(new String[]{"_display_name", "_size"});
        matrixCursor.addRow(new Object[]{uri.getLastPathSegment(), Long.valueOf(fileFileOf.length())});
        return matrixCursor;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        String lowerCase = uri.getLastPathSegment() == null ? "" : uri.getLastPathSegment().toLowerCase();
        if (lowerCase.endsWith(".jpg") || lowerCase.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lowerCase.endsWith(".png")) {
            return "image/png";
        }
        if (lowerCase.endsWith(".webp")) {
            return "image/webp";
        }
        if (lowerCase.endsWith(".gif")) {
            return "image/gif";
        }
        if (lowerCase.endsWith(".webm")) {
            return "audio/webm";
        }
        if (lowerCase.endsWith(".m4a") || lowerCase.endsWith(".mp4")) {
            return "audio/mp4";
        }
        if (lowerCase.endsWith(".ogg")) {
            return "audio/ogg";
        }
        if (lowerCase.endsWith(".mp3")) {
            return "audio/mpeg";
        }
        if (lowerCase.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (lowerCase.endsWith(".txt")) {
            return "text/plain";
        }
        return shared(uri) ? "application/octet-stream" : "image/jpeg";
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        return 0;
    }
}
