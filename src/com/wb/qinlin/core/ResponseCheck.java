package com.wb.qinlin.core;

import java.util.Locale;

/**
 * 业务响应判定与脱敏的纯逻辑：从 QinlinApi.unwrap / redact / reason 等价抽取。
 *
 * <p>README 明确写着「121 / 5xx / 弱网超时分支未能直接验证」——其实判定本身是纯字符串
 * 运算，不需要真机。抽到 core 后用伪造响应即可覆盖：code/success 主从、401 与各种
 * 登录失效文案、121 签名拒绝、以及日志脱敏（安全相关，最该有回归测试）。</p>
 */
public final class ResponseCheck {

    private ResponseCheck() {}

    public enum Verdict {
        OK,
        SESSION_EXPIRED,   // 401 / 登录失效文案，且 authenticated
        SIGN_REJECTED,     // code 121
        QINLIN_REJECTED    // 其它业务拒绝
    }

    /**
     * 成功判定：给了 code 就只认 code（0/200）；没给 code 才看 success。
     * 防止 success:true 盖掉 code=401/121 这类关键失败。
     */
    public static boolean isOk(String code, boolean hasCode, boolean success) {
        if (hasCode) return "0".equals(code) || "200".equals(code);
        return success;
    }

    /** 登录失效判定：401 或明确的失效文案。 */
    public static boolean isExpired(String code, String msg) {
        if ("401".equals(code)) return true;
        if (msg == null) return false;
        return msg.contains("请重新登录") || msg.contains("请先登录")
                || msg.contains("未登录") || msg.contains("登录已过期")
                || msg.contains("登录过期") || msg.contains("登录失效")
                || msg.contains("登录状态失效") || msg.contains("登录状态已失效")
                || msg.toLowerCase(Locale.US).contains("session expired")
                || msg.toLowerCase(Locale.US).contains("invalid session")
                || msg.toLowerCase(Locale.US).contains("token expired");
    }

    /**
     * 综合判定。authenticated=false 时不认登录失效（短信/登录接口本身可能返回相关文案）。
     */
    public static Verdict classify(String code, boolean hasCode, boolean success,
                                   String msg, boolean authenticated) {
        if (isOk(code, hasCode, success)) return Verdict.OK;
        if (authenticated && isExpired(code, msg)) return Verdict.SESSION_EXPIRED;
        if ("121".equals(code)) return Verdict.SIGN_REJECTED;
        return Verdict.QINLIN_REJECTED;
    }

    /**
     * 从多个字段拼「可读原因」：message 之外还要看 exception / error。
     * 服务端 5xx 时 message 常只有 No message available，真实异常在 exception 里。
     */
    public static String reason(String message, String exception, String error) {
        StringBuilder sb = new StringBuilder();
        if (message != null && message.length() > 0
                && !"No message available".equalsIgnoreCase(message)) {
            sb.append(message);
        }
        appendField(sb, "exception", exception);
        appendField(sb, "error", error);
        return sb.toString().trim();
    }

    private static void appendField(StringBuilder sb, String key, String v) {
        if (v == null || v.length() == 0) return;
        if (sb.length() > 0) sb.append(" | ");
        sb.append(key).append('=').append(v.length() > 200 ? v.substring(0, 200) + "…" : v);
    }

    /** 单条日志上限，与 AppLog.MAX_MSG 一致。 */
    public static final int MAX_MSG = 1500;

    /**
     * 兜底脱敏：与 AppLog.sanitize 同一套规则，AppLog 已委托到本方法。
     * 抹掉手机号 / sessionId / token / openid / smsCode / sign，换行拉平，超长截断。
     * 数字边界限定避免把 13 位毫秒时间戳误当手机号切掉。
     */
    public static String redact(String s) {
        if (s == null) return "";
        String v = s.replaceAll("(?<!\\d)1[3-9]\\d{9}(?!\\d)", "***手机号***");
        v = v.replaceAll("\"(sessionId|token|openid|smsCode|sign)\"\\s*:\\s*\"[^\"]*\"",
                "\"$1\":\"***\"");
        v = v.replaceAll("(?i)(sessionId|token|openid|smsCode|sign)\\s*[=:]\\s*\"?[A-Za-z0-9_\\-]{8,}\"?",
                "$1=***");
        v = v.replace("\r", " ").replace("\n", " | ");
        return v.length() > MAX_MSG ? v.substring(0, MAX_MSG) + "…(截断)" : v;
    }
}
