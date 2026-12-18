package app.avisos.notas;

import java.io.ByteArrayOutputStream;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class ShareCrypto {
    static final String AL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    static String b64(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bArr.length; i += 3) {
            int i2 = i + 1;
            int i3 = i + 2;
            int i4 = ((bArr[i] & 255) << 16) | (i2 < bArr.length ? (bArr[i2] & 255) << 8 : 0) | (i3 < bArr.length ? bArr[i3] & 255 : 0);
            char cCharAt = '=';
            StringBuilder sbAppend = sb.append(AL.charAt((i4 >> 18) & 63)).append(AL.charAt((i4 >> 12) & 63)).append(i2 < bArr.length ? AL.charAt((i4 >> 6) & 63) : '=');
            if (i3 < bArr.length) {
                cCharAt = AL.charAt(i4 & 63);
            }
            sbAppend.append(cCharAt);
        }
        return sb.toString();
    }

    static byte[] unb64(String str) {
        String strReplaceAll = str.replaceAll("[^A-Za-z0-9+/]", "");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int iIndexOf = 0;
        int i = 0;
        for (int i2 = 0; i2 < strReplaceAll.length(); i2++) {
            iIndexOf = (iIndexOf << 6) | AL.indexOf(strReplaceAll.charAt(i2));
            i += 6;
            if (i >= 8) {
                i -= 8;
                byteArrayOutputStream.write((iIndexOf >> i) & 255);
            }
        }
        return byteArrayOutputStream.toByteArray();
    }

    public static String seal(String str, byte[] bArr) throws Exception {
        PublicKey publicKeyGeneratePublic = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(unb64(str)));
        byte[] bArr2 = new byte[32];
        byte[] bArr3 = new byte[12];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(bArr2);
        secureRandom.nextBytes(bArr3);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(1, new SecretKeySpec(bArr2, "AES"), new GCMParameterSpec(128, bArr3));
        byte[] bArrDoFinal = cipher.doFinal(bArr);
        Cipher cipher2 = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher2.init(1, publicKeyGeneratePublic, new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        return "{\"k\":\"" + b64(cipher2.doFinal(bArr2)) + "\",\"iv\":\"" + b64(bArr3) + "\",\"ct\":\"" + b64(bArrDoFinal) + "\"}";
    }
}
