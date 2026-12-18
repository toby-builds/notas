package app.avisos.notas;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: classes2.dex */
public class PdfKit {
    private static File archivo;
    private static PdfRenderer motor;
    private static ParcelFileDescriptor pfd;

    public static int open(String str) {
        close();
        try {
            archivo = File.createTempFile("lector", ".pdf");
            FileOutputStream fileOutputStream = new FileOutputStream(archivo);
            fileOutputStream.write(Base64.decode(str, 0));
            fileOutputStream.close();
            pfd = ParcelFileDescriptor.open(archivo, 268435456);
            motor = new PdfRenderer(pfd);
            return motor.getPageCount();
        } catch (Throwable th) {
            close();
            return -1;
        }
    }

    public static String page(int i, int i2) {
        if (motor == null) {
            return "";
        }
        try {
            int pageCount = motor.getPageCount();
            if (i >= 0 && i < pageCount) {
                PdfRenderer.Page pageOpenPage = motor.openPage(i);
                if (i2 <= 0) {
                    i2 = 1000;
                }
                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i2, (int) Math.max(1L, Math.round((((double) pageOpenPage.getHeight()) * ((double) i2)) / ((double) pageOpenPage.getWidth()))), Bitmap.Config.ARGB_8888);
                bitmapCreateBitmap.eraseColor(-1);
                pageOpenPage.render(bitmapCreateBitmap, null, null, 1);
                pageOpenPage.close();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmapCreateBitmap.compress(Bitmap.CompressFormat.JPEG, 90, byteArrayOutputStream);
                bitmapCreateBitmap.recycle();
                return Base64.encodeToString(byteArrayOutputStream.toByteArray(), 2);
            }
            return "";
        } catch (Throwable th) {
            return "";
        }
    }

    public static void close() {
        try {
            if (motor != null) {
                motor.close();
            }
        } catch (Throwable th) {
        }
        try {
            if (pfd != null) {
                pfd.close();
            }
        } catch (Throwable th2) {
        }
        try {
            if (archivo != null) {
                archivo.delete();
            }
        } catch (Throwable th3) {
        }
        motor = null;
        pfd = null;
        archivo = null;
    }
}
