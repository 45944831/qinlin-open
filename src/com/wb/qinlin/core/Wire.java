package com.wb.qinlin.core;

import java.net.URLEncoder;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 网关协议层的纯算法：签名、手机号加密、URL/表单编码。
 *
 * <p>零依赖、不 import android.*，因此可以在桌面 JVM 上用固定输入→固定输出
 * （golden vector）验证。这些函数一旦被改动而签名不再匹配，真机表现只是 code 121，
 * 根因很难定位；用 golden vector 能在打包前立刻发现。</p>
 *
 * <p>本类不含任何网络/日志逻辑，QinlinApi 直接委托调用，保证「测试的就是生产代码」。</p>
 */
public final class Wire {

    private Wire() {}

    // ---------- 协议常量（与 QinlinApi 共用同一份真值） ----------

    public static final String BASE = "https://mobileapi3.qinlinkeji.com";
    public static final String SMS_URL =
            "https://gateway2.qinlinkeji.com/member/sms/sendSecurityCode";
    public static final String APPID = "gbDjIZQSOpCMX49P";
    public static final String APP_SECRET = "OKFoQ9MmNXQtcyXROo4PnaFkfDPTHuDg";
    /** 手机号 AES 密钥（16 字节 = AES-128）。 */
    public static final byte[] PHONE_KEY =
            hexToBytes("FBC213C4C7BEEBD2AA4EDBF0F681C41B");
    public static final String SIGN_SUFFIX = "key=qiAnlPinP";
    public static final String VERSION_NAME = "5.2.6";
    public static final String VERSION_CODE = "3146";
    public static final String USER_AGENT = "Dart/3.8 (dart:io)";

    /** 部分网关接口会把这些字段强转成数值；传字符串会触发服务端 ClassCastException。 */
    public static final String[] NUMERIC_KEYS = {
            "timestamp", "appChannel", "communityId", "doorControlId"
    };

    // ---------- 编码工具 ----------

    public static byte[] hexToBytes(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    public static String bytesToHexUpper(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format(Locale.US, "%02X", x & 0xFF));
        return sb.toString();
    }

    public static String bytesToHexLower(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format(Locale.US, "%02x", x & 0xFF));
        return sb.toString();
    }

    public static String md5Upper(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        return bytesToHexUpper(md.digest(s.getBytes("UTF-8")));
    }

    /** 按 key 字典序拼接 k=v&...，追加后缀后取 MD5 大写；null 值跳过。 */
    public static String sign(TreeMap<String, String> fields, String suffix) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            String v = e.getValue();
            if (v == null) continue;
            if (sb.length() > 0) sb.append('&');
            sb.append(e.getKey()).append('=').append(v);
        }
        sb.append('&').append(suffix);
        return md5Upper(sb.toString());
    }

    /** 手机号 AES-128-ECB + PKCS5Padding，输出大写十六进制。 */
    public static String encryptPhone(String phone, byte[] key) throws Exception {
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"));
        return bytesToHexUpper(c.doFinal(phone.getBytes("UTF-8")));
    }

    // ---------- URL / 表单编码 ----------

    public static String urlEncode(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    /** 把 params 按字典序拼成 URL 查询串（跳过 null 值）。 */
    public static String buildUrl(String base, TreeMap<String, String> params) throws Exception {
        if (params == null || params.isEmpty()) return base;
        StringBuilder sb = new StringBuilder(base).append('?');
        boolean first = true;
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (e.getValue() == null) continue;
            if (!first) sb.append('&');
            first = false;
            sb.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue()));
        }
        return sb.toString();
    }

    /** 把 fields 按字典序拼成 application/x-www-form-urlencoded 主体（跳过 null 值）。 */
    public static String formBody(TreeMap<String, String> fields) throws Exception {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (e.getValue() == null) continue;
            if (!first) sb.append('&');
            first = false;
            sb.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue()));
        }
        return sb.toString();
    }

    public static boolean isNumericKey(String k) {
        if (k == null) return false;
        for (String n : NUMERIC_KEYS) if (n.equals(k)) return true;
        return false;
    }

    /**
     * 数值字段的规范化：能解析成 64 位整数就转成数字字面量，否则保持字符串。
     * jsonBody 用它决定写 {@code "cid":123} 还是 {@code "cid":"abc"}。
     */
    public static String numericLiteral(String v) {
        try {
            return Long.toString(Long.parseLong(v));
        } catch (Exception ignore) {
            return null;
        }
    }
}
