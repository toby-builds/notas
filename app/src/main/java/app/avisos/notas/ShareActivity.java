package app.avisos.notas;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ShareActivity extends Activity {
    static final long MAX = 20971520;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        String strSave;
        super.onCreate(bundle);
        final Intent intent = getIntent();
        final ArrayList arrayList = new ArrayList();
        try {
            if ("android.intent.action.SEND_MULTIPLE".equals(intent.getAction())) {
                ArrayList parcelableArrayListExtra = intent.getParcelableArrayListExtra("android.intent.extra.STREAM");
                if (parcelableArrayListExtra != null) {
                    arrayList.addAll(parcelableArrayListExtra);
                }
            } else {
                Uri uri = (Uri) intent.getParcelableExtra("android.intent.extra.STREAM");
                if (uri != null) {
                    arrayList.add(uri);
                }
            }
        } catch (Throwable th) {
        }
        if (!arrayList.isEmpty()) {
            Toast.makeText(this, "Guardando en Notas...", 0).show();
            new Thread(new Runnable() { // from class: app.avisos.notas.ShareActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m9lambda$onCreate$1$appavisosnotasShareActivity(intent, arrayList);
                }
            }).start();
        } else {
            try {
                strSave = save(intent, null);
            } catch (Throwable th2) {
                strSave = "No se pudo guardar";
            }
            m8lambda$onCreate$0$appavisosnotasShareActivity(strSave, false);
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$app-avisos-notas-ShareActivity, reason: not valid java name */
    /* synthetic */ void m9lambda$onCreate$1$appavisosnotasShareActivity(Intent intent, ArrayList arrayList) {
        final String strSave;
        final boolean zStartsWith;
        try {
            strSave = save(intent, arrayList);
            zStartsWith = strSave.startsWith("Guardado");
        } catch (Throwable th) {
            strSave = "No se pudo guardar: " + th;
            zStartsWith = false;
        }
        runOnUiThread(new Runnable() { // from class: app.avisos.notas.ShareActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m8lambda$onCreate$0$appavisosnotasShareActivity(strSave, zStartsWith);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX INFO: renamed from: done, reason: merged with bridge method [inline-methods] */
    public void m8lambda$onCreate$0$appavisosnotasShareActivity(String str, boolean z) {
        Toast.makeText(this, str, 1).show();
        if (z) {
            try {
                Intent intent = new Intent(this, (Class<?>) MainActivity.class);
                intent.addFlags(805306368);
                startActivity(intent);
            } catch (Throwable th) {
            }
        }
        finish();
    }

    String nameOf(Uri uri, int i) {
        String lastPathSegment = null;
        try {
            Cursor cursorQuery = getContentResolver().query(uri, new String[]{"_display_name"}, null, null, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        lastPathSegment = cursorQuery.getString(0);
                    }
                } catch (Throwable th) {
                    if (cursorQuery != null) {
                        try {
                            cursorQuery.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Throwable th3) {
        }
        if ((lastPathSegment == null || lastPathSegment.isEmpty()) && ((lastPathSegment = uri.getLastPathSegment()) == null || lastPathSegment.isEmpty())) {
            lastPathSegment = "archivo-" + (i + 1);
        }
        return lastPathSegment.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    String save(Intent intent, ArrayList<Uri> arrayList) throws Exception {
        int i;
        ArrayList<Uri> arrayList2 = arrayList;
        String stringExtra = intent.getStringExtra("android.intent.extra.TEXT");
        String stringExtra2 = intent.getStringExtra("android.intent.extra.SUBJECT");
        if (stringExtra2 == null) {
            stringExtra2 = intent.getStringExtra("android.intent.extra.TITLE");
        }
        String string = getSharedPreferences("share", 0).getString("pub", "");
        int i2 = 1;
        boolean z = (arrayList2 == null || arrayList.isEmpty()) ? false : true;
        if (!z && (stringExtra == null || stringExtra.trim().isEmpty())) {
            return "No hay nada que guardar";
        }
        if (stringExtra != null && stringExtra.length() > 200000) {
            return "Es demasiado grande para guardarlo";
        }
        if (string.isEmpty()) {
            return "Abre Notas una vez para activar Compartir";
        }
        JSONObject jSONObject = new JSONObject();
        if (stringExtra2 == null) {
            stringExtra2 = "";
        }
        jSONObject.put("t", stringExtra2);
        if (stringExtra == null) {
            stringExtra = "";
        }
        jSONObject.put("x", stringExtra);
        jSONObject.put("ts", System.currentTimeMillis());
        if (!z) {
            i = 0;
        } else {
            JSONArray jSONArray = new JSONArray();
            long j = 0;
            int i3 = 0;
            int i4 = 0;
            while (i3 < arrayList.size()) {
                Uri uri = arrayList2.get(i3);
                String type = getContentResolver().getType(uri);
                if (type == null) {
                    type = "application/octet-stream";
                }
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
                if (inputStreamOpenInputStream == null) {
                    return "No pude leer el archivo " + (i3 + i2);
                }
                byte[] bArr = new byte[65536];
                while (true) {
                    int i5 = inputStreamOpenInputStream.read(bArr);
                    if (i5 > 0) {
                        byteArrayOutputStream.write(bArr, 0, i5);
                        JSONArray jSONArray2 = jSONArray;
                        j += (long) i5;
                        if (j > MAX) {
                            inputStreamOpenInputStream.close();
                            return "Demasiado grande (máximo 20 MB en total). No se guardó nada";
                        }
                        jSONArray = jSONArray2;
                    }
                }
                inputStreamOpenInputStream.close();
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("n", nameOf(uri, i3));
                jSONObject2.put("m", type);
                jSONObject2.put("d", ShareCrypto.b64(byteArrayOutputStream.toByteArray()));
                jSONArray = jSONArray;
                jSONArray.put(jSONObject2);
                i4++;
                i3++;
                arrayList2 = arrayList;
                i2 = 1;
            }
            jSONObject.put("f", jSONArray);
            i = i4;
        }
        String strSeal = ShareCrypto.seal(string, jSONObject.toString().getBytes("UTF-8"));
        File file = new File(getFilesDir(), "inbox");
        file.mkdirs();
        FileOutputStream fileOutputStream = new FileOutputStream(new File(file, System.currentTimeMillis() + "-" + ((int) (Math.random() * 100000.0d)) + ".json"));
        fileOutputStream.write(strSeal.getBytes("UTF-8"));
        fileOutputStream.close();
        if (z) {
            return "Guardado en Notas: " + i + (i > 1 ? " archivos" : " archivo");
        }
        return "Guardado en Notas (Rápidas)";
    }
}
