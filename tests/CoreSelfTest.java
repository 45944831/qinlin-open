import com.wb.qinlin.core.DoorParser;
import com.wb.qinlin.core.Js;
import com.wb.qinlin.core.ResponseCheck;
import com.wb.qinlin.core.SecureFormat;
import com.wb.qinlin.core.Text;
import com.wb.qinlin.core.Verify;
import com.wb.qinlin.core.Wire;
import java.util.List;
import java.util.TreeMap;

/**
 * core 包的零依赖自检。不依赖 Android、不需要 JUnit：
 *
 * <pre>
 *   python run-tests.py            # 编译 + 运行
 * </pre>
 *
 * 覆盖的是「改一行就可能悄悄坏掉、而真机很难复现」的那批纯逻辑：
 * 手机号 / 验证码字符集、TTL 衰减（含系统时间回拨）、改名截断（含 emoji）。
 */
public final class CoreSelfTest {

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        phoneCases();
        smsCodeCases();
        ttlCases();
        truncateCases();
        try {
            wireCases();
        } catch (Exception e) {
            failed++;
            System.out.println("  FAIL wireCases 抛异常 " + e);
        }
        jsonCases();
        doorParserCases();
        responseCases();
        secureFormatCases();

        System.out.println();
        System.out.println("PASS " + passed + " / FAIL " + failed);
        if (failed > 0) System.exit(1);
    }

    // ---------- 手机号 ----------

    private static void phoneCases() {
        section("Verify.phone");
        check("正常号", Verify.phone("13800138000"));
        check("首位 2 拒绝", !Verify.phone("23800138000"));
        check("10 位拒绝", !Verify.phone("1380013800"));
        check("12 位拒绝", !Verify.phone("138001380000"));
        check("含空格拒绝", !Verify.phone("138 0013800"));
        check("中文数字拒绝", !Verify.phone("1380013800一"));
        check("全角数字拒绝", !Verify.phone("１３８００１３８０００"));
        check("null 拒绝", !Verify.phone(null));
        check("空串拒绝", !Verify.phone(""));

        // 不合格原因要能分清「长度不对」和「11 位但不是 1 开头」，提示才不会答非所问
        section("Verify.phoneIssue");
        check("合格为空", Verify.phoneIssue("13800138000").length() == 0);
        check("null 报长度 0", "长度 0".equals(Verify.phoneIssue(null)));
        check("10 位报长度", "长度 10".equals(Verify.phoneIssue("1380013800")));
        check("首位非 1", "首位非 1".equals(Verify.phoneIssue("23800138000")));
        check("含空格报非数字", "含非数字".equals(Verify.phoneIssue("138 0013800")));
    }

    // ---------- 验证码 ----------

    private static void smsCodeCases() {
        section("Verify.smsCode");
        check("4 位", Verify.smsCode("1234"));
        check("6 位", Verify.smsCode("123456"));
        check("8 位", Verify.smsCode("12345678"));
        check("3 位拒绝", !Verify.smsCode("123"));
        check("9 位拒绝", !Verify.smsCode("123456789"));
        check("含字母拒绝", !Verify.smsCode("12a456"));
        check("含空格拒绝", !Verify.smsCode(" 23456"));
        check("null 拒绝", !Verify.smsCode(null));
    }

    // ---------- 有效期衰减 ----------

    private static void ttlCases() {
        section("Verify.ttlRemain");
        long now = 1_700_000_000L;
        eq("未知 TTL → -1", -1, Verify.ttlRemain(-1, now, now));
        eq("刚探活 → 原值", 7776000, Verify.ttlRemain(7776000, now, now));
        eq("过 10 天 → 减 10 天", 7776000 - 10 * 86400,
                Verify.ttlRemain(7776000, now - 10 * 86400L, now));
        eq("已过期 → 0", 0, Verify.ttlRemain(100, now - 200, now));
        eq("无基准时间 → 原值", 100, Verify.ttlRemain(100, 0, now));
        eq("时间回拨 → 原值", 100, Verify.ttlRemain(100, now + 5000, now));
        eq("恰好到期 → 0", 0, Verify.ttlRemain(100, now - 100, now));
    }

    // ---------- 截断 ----------

    private static void truncateCases() {
        section("Text.limitCodepoints");
        eq("短名原样", "车库闸", Text.limitCodepoints("车库闸", 5));
        eq("5 字原样", "一二三四五", Text.limitCodepoints("一二三四五", 5));
        eq("6 字截断", "一二三四五", Text.limitCodepoints("一二三四五六", 5));
        eq("emoji 不被切半", "🥰🥰", Text.limitCodepoints("🥰🥰🥰", 2));
        eq("null → 空串", "", Text.limitCodepoints(null, 5));
        eq("max=0 → 空串", "", Text.limitCodepoints("abc", 0));

        section("Text.shorten");
        eq("不超长原样", "abc", Text.shorten("abc", 5));
        eq("超长加省略号", "ab…", Text.shorten("abcdef", 2));
        eq("null → 空串", "", Text.shorten(null, 5));
    }

    // ---------- 协议层 golden vector ----------

    /**
     * 固定输入→固定输出，锁定签名/加密算法。这些值与 QinlinApi 委托调用的是同一份
     * core/Wire 代码：任何人改动算法导致签名不匹配（真机表现为 code 121），
     * 这里会先失败，不必等到装机才发现。
     */
    private static void wireCases() throws Exception {
        section("Wire.md5Upper");
        eq("MD5(abc)", "900150983CD24FB0D6963F7D28E17F72", Wire.md5Upper("abc"));
        eq("MD5(empty)", "D41D8CD98F00B204E9800998ECF8427E", Wire.md5Upper(""));

        section("Wire.sign");
        TreeMap<String, String> open = new TreeMap<String, String>();
        open.put("token", "SESSION123");
        open.put("appChannel", "1");
        open.put("communityId", "10001");
        open.put("doorControlId", "10002");
        open.put("timestamp", "1700000000000");
        open.put("nonce", "12345");
        open.put("version", "5.2.6");
        eq("开门请求签名", "DAF58AE56A6AAFA020A02D259823B9F7",
                Wire.sign(open, Wire.SIGN_SUFFIX));

        TreeMap<String, String> sms = new TreeMap<String, String>();
        sms.put("appid", Wire.APPID);
        sms.put("mobile", "13800138000");
        sms.put("nonce", "1234");
        sms.put("timestamp", "1700000000000");
        sms.put("version", "v2");
        eq("短信请求签名", "B493D82CD3D4FBCF06E6BE2868AE4153",
                Wire.sign(sms, "appsecret=" + Wire.APP_SECRET));

        section("Wire.encryptPhone");
        eq("手机号A加密", "38C1CCB03057298251BF91A0E6EA1BF3",
                Wire.encryptPhone("13800138000", Wire.PHONE_KEY));
        eq("手机号B加密", "BDF508970FE4870BA68D4240BB4A69F8",
                Wire.encryptPhone("19900000000", Wire.PHONE_KEY));
        check("同号加密确定性（ECB 无随机 IV）",
                Wire.encryptPhone("13800138000", Wire.PHONE_KEY).equals(
                        Wire.encryptPhone("13800138000", Wire.PHONE_KEY)));

        section("Wire.encode");
        eq("URL 编码含 +/&", "%E7%A9%BA%E9%97%B4%2B%26%3D", Wire.urlEncode("空间+&="));
        TreeMap<String, String> q = new TreeMap<String, String>();
        q.put("sessionId", "abc+123");
        q.put("appChannel", "1");
        q.put("doorControlId", "10002");
        eq("buildUrl 字典序+编码",
                "https://mobileapi3.qinlinkeji.com/api/open/doorcontrol/v2/open"
                        + "?appChannel=1&doorControlId=10002&sessionId=abc%2B123",
                Wire.buildUrl(Wire.BASE + "/api/open/doorcontrol/v2/open", q));
        eq("formBody 字典序+编码", "appChannel=1&doorControlId=10002&sessionId=abc%2B123",
                Wire.formBody(q));

        section("Wire.numeric");
        check("communityId 是数值字段", Wire.isNumericKey("communityId"));
        check("doorName 不是数值字段", !Wire.isNumericKey("doorName"));
        eq("数字字面量", "123", Wire.numericLiteral("123"));
        check("非数字→null", Wire.numericLiteral("abc") == null);
    }

    // ---------- 极简 JSON 解析 ----------

    private static void jsonCases() {
        section("Js.parse");
        Object o = Js.parse("{\"code\":0,\"data\":{\"n\":1},\"msg\":null,\"ok\":true}");
        eq("数字字段", 0, Js.intOf(o, "code", -1));
        eq("布尔字段", Boolean.TRUE, Js.asObj(o).get("ok"));
        check("null 值哨兵", Js.asObj(o).get("msg") == Js.NULL);
        check("缺失键与 null 不同", !Js.asObj(o).containsKey("missing"));
        eq("str 遇 null 用缺省", "fb", Js.str(o, "msg", "fb"));
        eq("str 遇缺失用缺省", "fb", Js.str(o, "missing", "fb"));

        Object arr = Js.parse("[{\"doorControlId\":1},{\"doorControlId\":2}]");
        check("数组解析", Js.asArr(arr) != null && Js.asArr(arr).size() == 2);

        section("Js.lenientTrue");
        check("布尔 true", Js.lenientTrue(Boolean.TRUE));
        check("数字 1", Js.lenientTrue(Integer.valueOf(1)));
        check("字符串 true", Js.lenientTrue("true"));
        check("字符串 ok", Js.lenientTrue("OK"));
        check("数字 0 为假", !Js.lenientTrue(Integer.valueOf(0)));
        check("null 为假", !Js.lenientTrue(Js.NULL));
    }

    // ---------- 门列表解析 ----------

    private static void doorParserCases() {
        section("DoorParser 扁平数组");
        DoorParser.Result r1 = DoorParser.parse(
                Js.parse("[{\"doorControlId\":101,\"doorControlName\":\"南门\"},"
                        + "{\"doorControlId\":102,\"doorName\":\"北门\",\"online\":\"online\"}]"), 7);
        eq("两扇门", 2, r1.doors.size());
        eq("首门 id", 101, r1.doors.get(0).id);
        eq("首门名称", "南门", r1.doors.get(0).name);
        eq("首门类型", "门", r1.doors.get(0).kind);
        eq("次门 online", "online", r1.doors.get(1).online);
        eq("数组分支无授权标记", -1, r1.authorizeExpired);

        section("DoorParser 分组对象");
        String grouped = "{\"authorizeExpired\":0,"
                + "\"gateDoorList\":[{\"doorControlId\":1,\"doorControlName\":\"小区门\"}],"
                + "\"buildingDoorList\":[{\"doorControlId\":2,\"doorControlName\":\"楼栋门\"}],"
                + "\"commonlyUsedDoor\":{\"doorControlId\":3,\"doorControlName\":\"常用门\"}}";
        DoorParser.Result r2 = DoorParser.parse(Js.parse(grouped), 7);
        eq("分组+单对象共 3 扇", 3, r2.doors.size());
        eq("单对象也被解析", "常用门", r2.doors.get(2).name);
        eq("单对象类型=常用门", "常用门", r2.doors.get(2).kind);
        eq("授权标记=0", 0, r2.authorizeExpired);

        section("DoorParser 去重与异常");
        String dup = "{\"doorList\":[{\"doorControlId\":9,\"doorControlName\":\"A\"},"
                + "{\"doorControlId\":9,\"doorControlName\":\"B\"},"
                + "{\"doorControlId\":-1,\"doorControlName\":\"无效\"}]}";
        DoorParser.Result r3 = DoorParser.parse(Js.parse(dup), 7);
        eq("重复 id 去重", 1, r3.doors.size());
        eq("保留首次出现的名字", "A", r3.doors.get(0).name);
        DoorParser.Result r4 = DoorParser.parse(Js.parse("\"不是对象\""), 7);
        eq("非法 data 返回空", 0, r4.doors.size());
    }

    // ---------- 响应判定与脱敏 ----------

    private static void responseCases() {
        section("ResponseCheck.isOk");
        check("code 0", ResponseCheck.isOk("0", true, false));
        check("code 200", ResponseCheck.isOk("200", true, false));
        check("有 code 时 success 不盖 401", !ResponseCheck.isOk("401", true, true));
        check("无 code 看 success", ResponseCheck.isOk("", false, true));

        section("ResponseCheck.classify");
        eq("成功", ResponseCheck.Verdict.OK,
                ResponseCheck.classify("0", true, false, "", true));
        eq("401 带凭证→过期", ResponseCheck.Verdict.SESSION_EXPIRED,
                ResponseCheck.classify("401", true, false, "", true));
        eq("401 不带凭证→普通拒绝", ResponseCheck.Verdict.QINLIN_REJECTED,
                ResponseCheck.classify("401", true, false, "", false));
        eq("登录失效文案", ResponseCheck.Verdict.SESSION_EXPIRED,
                ResponseCheck.classify("500", true, false, "登录已过期，请重新登录", true));
        eq("英文失效文案", ResponseCheck.Verdict.SESSION_EXPIRED,
                ResponseCheck.classify("-1", true, false, "token expired", true));
        eq("121→签名拒绝", ResponseCheck.Verdict.SIGN_REJECTED,
                ResponseCheck.classify("121", true, false, "签名错误", true));
        eq("普通业务拒绝", ResponseCheck.Verdict.QINLIN_REJECTED,
                ResponseCheck.classify("1001", true, false, "门离线", true));

        section("ResponseCheck.reason");
        eq("message 优先", "门离线", ResponseCheck.reason("门离线", "", ""));
        eq("忽略无信息 message", "exception=堆栈",
                ResponseCheck.reason("No message available", "堆栈", ""));
        eq("拼接 exception/error", "失败 | exception=E | error=R",
                ResponseCheck.reason("失败", "E", "R"));

        section("ResponseCheck.redact（与生产日志同一套）");
        String dirty = "{\"sessionId\":\"abc123456\",\"token\":\"xyz789012\","
                + "\"mobile\":\"13800138000\"}";
        String clean = ResponseCheck.redact(dirty);
        check("sessionId 抹掉", clean.contains("\"sessionId\":\"***\""));
        check("token 抹掉", clean.contains("\"token\":\"***\""));
        check("手机号打码", clean.contains("***手机号***") && !clean.contains("13800138000"));
        eq("null 输入", "", ResponseCheck.redact(null));
        eq("时间戳不误伤", "1700000000000", ResponseCheck.redact("1700000000000"));
    }

    // ---------- 敏感字段密文格式与 AAD ----------

    private static void secureFormatCases() {
        section("SecureFormat.kind");
        eq("v2 密文", SecureFormat.Kind.V2, SecureFormat.kind("enc:v2:aa:bb"));
        eq("v1 密文", SecureFormat.Kind.V1, SecureFormat.kind("enc:v1:aa:bb"));
        eq("历史明文", SecureFormat.Kind.PLAIN, SecureFormat.kind("session123"));
        eq("空串", SecureFormat.Kind.PLAIN, SecureFormat.kind(""));
        eq("null", SecureFormat.Kind.PLAIN, SecureFormat.kind(null));
        check("isEncrypted v2", SecureFormat.isEncrypted("enc:v2:aa:bb"));
        check("isEncrypted 明文为假", !SecureFormat.isEncrypted("plain"));

        section("SecureFormat.aad");
        String aadSession = new String(SecureFormat.aad("session"), java.nio.charset.Charset.forName("UTF-8"));
        eq("AAD 绑定字段名", "qinlin:session", aadSession);
        check("不同字段 AAD 不同", !java.util.Arrays.equals(
                SecureFormat.aad("session"), SecureFormat.aad("phone")));
        check("同字段 AAD 稳定", java.util.Arrays.equals(
                SecureFormat.aad("phone"), SecureFormat.aad("phone")));

        section("SecureFormat.splitCipher");
        String[] parts = SecureFormat.splitCipher("ivb64:ctb64");
        check("拆分成功", parts != null && parts.length == 2);
        eq("iv", "ivb64", parts[0]);
        eq("ct", "ctb64", parts[1]);
        check("无冒号→null", SecureFormat.splitCipher("nocolon") == null);
        check("空 ct→null", SecureFormat.splitCipher("iv:") == null);
        check("空 iv→null", SecureFormat.splitCipher(":ct") == null);

        section("SecureFormat.migrateAction");
        eq("v2 跳过", SecureFormat.MigrateAction.SKIP,
                SecureFormat.migrateAction("enc:v2:aa:bb"));
        eq("v1 解密再升级", SecureFormat.MigrateAction.DECRYPT_THEN_ENCRYPT,
                SecureFormat.migrateAction("enc:v1:aa:bb"));
        eq("明文加密", SecureFormat.MigrateAction.ENCRYPT,
                SecureFormat.migrateAction("plain"));
        eq("空值跳过", SecureFormat.MigrateAction.SKIP, SecureFormat.migrateAction(""));
        eq("null 跳过", SecureFormat.MigrateAction.SKIP, SecureFormat.migrateAction(null));
    }

    // ---------- 断言小工具 ----------

    private static void section(String name) {
        System.out.println("-- " + name);
    }

    private static void check(String what, boolean cond) {
        if (cond) {
            passed++;
        } else {
            failed++;
            System.out.println("  FAIL " + what);
        }
    }

    private static void eq(String what, Object expect, Object actual) {
        boolean ok = expect == null ? actual == null : expect.equals(actual);
        if (!ok) {
            failed++;
            System.out.println("  FAIL " + what + "  expect=" + expect + " actual=" + actual);
        } else {
            passed++;
        }
    }

    private static void eq(String what, int expect, int actual) {
        eq(what, Integer.valueOf(expect), Integer.valueOf(actual));
    }
}
