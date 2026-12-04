package com.wb.qinlin.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 极简 JSON 解析器（纯 JDK，零依赖、不 import android.*）。
 *
 * <p>目的不是替代 org.json，而是让「门列表解析」「响应判定」这类纯逻辑能在桌面 JVM
 * 上用真实 JSON 文本测试——org.json 只在 Android 运行时有，测试环境拿不到。
 * 解析结果是 {@code Map<String,Object>} / {@code List<Object>} / 标量。</p>
 *
 * <p>用 {@link #NULL} 哨兵区分「键存在但值为 JSON null」与「键不存在」（后者返回 Java null），
 * 与 QinlinApi.str() 把 JSONObject.NULL 当缺省的语义一致。</p>
 */
public final class Js {

    /** JSON null 的哨兵：区别于 Java null（表示键不存在）。 */
    public static final Object NULL = new Object();

    private final String s;
    private int i;

    private Js(String s) { this.s = s; }

    public static Object parse(String text) {
        if (text == null) return null;
        Js p = new Js(text);
        p.ws();
        Object v = p.value();
        p.ws();
        if (p.i != p.s.length()) {
            throw new IllegalArgumentException("JSON 尾部多余字符 @ " + p.i);
        }
        return v;
    }

    private void ws() {
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') i++;
            else break;
        }
    }

    private Object value() {
        if (i >= s.length()) throw new IllegalArgumentException("JSON 意外结束");
        char c = s.charAt(i);
        if (c == '{') return object();
        if (c == '[') return array();
        if (c == '"') return string();
        if (c == 't') { lit("true"); return Boolean.TRUE; }
        if (c == 'f') { lit("false"); return Boolean.FALSE; }
        if (c == 'n') { lit("null"); return NULL; }
        return number();
    }

    private void lit(String word) {
        if (!s.startsWith(word, i)) {
            throw new IllegalArgumentException("JSON 非法字面量 @ " + i);
        }
        i += word.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        i++; // {
        ws();
        if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
        while (true) {
            ws();
            if (i >= s.length() || s.charAt(i) != '"') {
                throw new IllegalArgumentException("JSON 对象键必须是字符串 @ " + i);
            }
            String k = string();
            ws();
            if (i >= s.length() || s.charAt(i) != ':') {
                throw new IllegalArgumentException("JSON 对象缺少冒号 @ " + i);
            }
            i++;
            ws();
            m.put(k, value());
            ws();
            if (i >= s.length()) throw new IllegalArgumentException("JSON 对象未闭合");
            char c = s.charAt(i++);
            if (c == '}') break;
            if (c != ',') throw new IllegalArgumentException("JSON 对象分隔符错误 @ " + (i - 1));
        }
        return m;
    }

    private List<Object> array() {
        List<Object> a = new ArrayList<Object>();
        i++; // [
        ws();
        if (i < s.length() && s.charAt(i) == ']') { i++; return a; }
        while (true) {
            ws();
            a.add(value());
            ws();
            if (i >= s.length()) throw new IllegalArgumentException("JSON 数组未闭合");
            char c = s.charAt(i++);
            if (c == ']') break;
            if (c != ',') throw new IllegalArgumentException("JSON 数组分隔符错误 @ " + (i - 1));
        }
        return a;
    }

    private String string() {
        StringBuilder sb = new StringBuilder();
        i++; // "
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            if (i >= s.length()) throw new IllegalArgumentException("JSON 转义未结束");
            char e = s.charAt(i++);
            if (e == '"') sb.append('"');
            else if (e == '\\') sb.append('\\');
            else if (e == '/') sb.append('/');
            else if (e == 'b') sb.append('\b');
            else if (e == 'f') sb.append('\f');
            else if (e == 'n') sb.append('\n');
            else if (e == 'r') sb.append('\r');
            else if (e == 't') sb.append('\t');
            else if (e == 'u') {
                if (i + 4 > s.length()) throw new IllegalArgumentException("JSON \\u 转义不完整");
                int cp = Integer.parseInt(s.substring(i, i + 4), 16);
                sb.append((char) cp);
                i += 4;
            } else throw new IllegalArgumentException("JSON 非法转义 \\" + e);
        }
        throw new IllegalArgumentException("JSON 字符串未闭合");
    }

    private Object number() {
        int start = i;
        if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
        boolean floating = false;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') { i++; continue; }
            if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') { floating = true; i++; continue; }
            break;
        }
        if (i == start) throw new IllegalArgumentException("JSON 非法数字 @ " + i);
        String num = s.substring(start, i);
        try {
            if (floating) return Double.valueOf(num);
            return Long.valueOf(num);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("JSON 数字越界: " + num);
        }
    }

    // ---------- 安全取值（与 QinlinApi.str / lenientTrue 语义对齐） ----------

    /** 键不存在 / 值为 null / 字面 "null" → fallback；否则转字符串。 */
    public static String str(Object node, String key, String fallback) {
        if (!(node instanceof Map)) return fallback;
        Object v = ((Map<?, ?>) node).get(key);
        if (v == null || v == NULL) return fallback;
        String t = String.valueOf(v);
        return "null".equals(t) ? fallback : t;
    }

    /** 兼容数字值 / 数字字符串；转不出返回 def。 */
    public static int intOf(Object node, String key, int def) {
        if (!(node instanceof Map)) return def;
        Object v = ((Map<?, ?>) node).get(key);
        return intOfValue(v, def);
    }

    public static int intOfValue(Object v, int def) {
        if (v == null || v == NULL) return def;
        if (v instanceof Number) return ((Number) v).intValue();
        try {
            String t = String.valueOf(v).trim();
            if (t.length() == 0) return def;
            return Integer.parseInt(t);
        } catch (Exception ignore) {
            return def;
        }
    }

    /** 宽松布尔：true / 1 / "true" / "ok" 都认。 */
    public static boolean lenientTrue(Object v) {
        if (v == null || v == NULL) return false;
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v instanceof Number) return ((Number) v).intValue() == 1;
        String t = String.valueOf(v).trim().toLowerCase(Locale.US);
        return "true".equals(t) || "1".equals(t) || "ok".equals(t);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObj(Object v) {
        return v instanceof Map ? (Map<String, Object>) v : null;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asArr(Object v) {
        return v instanceof List ? (List<Object>) v : null;
    }
}
