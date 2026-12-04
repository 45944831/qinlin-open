package com.wb.qinlin.core;

import java.nio.charset.Charset;

/**
 * 敏感字段密文格式与 AAD 的纯逻辑：从 SecureStore 抽取，零 Android 依赖。
 *
 * <p>真正的 AES-GCM 加解密依赖 Android Keystore，只能真机验证；但「这段值是什么格式」
 * 「AAD 怎么构造」「密文怎么拆分 iv/ct」「迁移时该跳过还是升级」全是字符串运算，
 * 可以在桌面 JVM 上测试。字段搬运防护（AAD 绑字段名）是安全底线，必须有回归测试。</p>
 */
public final class SecureFormat {

    private SecureFormat() {}

    /** 当前写入格式（带 AAD）。 */
    public static final String PREFIX = "enc:v2:";
    /** 历史格式（无 AAD），只读兼容，不再写入。 */
    public static final String PREFIX_V1 = "enc:v1:";

    public enum Kind { PLAIN, V1, V2 }

    public static Kind kind(String raw) {
        if (raw == null) return Kind.PLAIN;
        if (raw.startsWith(PREFIX)) return Kind.V2;
        if (raw.startsWith(PREFIX_V1)) return Kind.V1;
        return Kind.PLAIN;
    }

    public static boolean isEncrypted(String raw) {
        return kind(raw) != Kind.PLAIN;
    }

    /**
     * AAD：把字段名绑进密文完整性校验，防止密文在字段间搬运
     * （把 session 的密文贴到 phone 解不开）。
     */
    public static byte[] aad(String key) {
        return ("qinlin:" + key).getBytes(Charset.forName("UTF-8"));
    }

    /** 去掉前缀后的密文体。 */
    public static String body(String raw, Kind kind) {
        if (raw == null || kind == Kind.PLAIN) return "";
        int n = (kind == Kind.V2 ? PREFIX : PREFIX_V1).length();
        return raw.length() > n ? raw.substring(n) : "";
    }

    /** 密文体形如 {@code <ivB64>:<ctB64>}，拆不开返回 null。 */
    public static String[] splitCipher(String payload) {
        if (payload == null) return null;
        int sep = payload.indexOf(':');
        if (sep <= 0 || sep >= payload.length() - 1) return null;
        return new String[]{payload.substring(0, sep), payload.substring(sep + 1)};
    }

    /**
     * 启动迁移的决策，纯逻辑部分：
     * V2 → 跳过；V1 → 需先解密再升级；PLAIN（非空）→ 直接加密。空值一律跳过。
     */
    public enum MigrateAction { SKIP, DECRYPT_THEN_ENCRYPT, ENCRYPT }

    public static MigrateAction migrateAction(String raw) {
        if (raw == null || raw.length() == 0) return MigrateAction.SKIP;
        switch (kind(raw)) {
            case V2: return MigrateAction.SKIP;
            case V1: return MigrateAction.DECRYPT_THEN_ENCRYPT;
            default: return MigrateAction.ENCRYPT;
        }
    }
}
