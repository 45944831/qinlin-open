package com.wb.qinlin.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 门列表响应解析的纯逻辑：从 QinlinApi.parseDoors 等价抽取，零 Android 依赖。
 *
 * <p>历史上这里出过两次静默 bug：{@code commonlyUsedDoor} 是单个对象却被当数组跳过、
 * 顶层 {@code authorizeExpired} 被丢弃。抽到 core 后用真实 JSON 文本做归一化测试，
 * 上游再变结构也能在打包前发现，而不是等用户反映「少了一扇门」。</p>
 */
public final class DoorParser {

    private DoorParser() {}

    /** 解析出的一扇门（不含 communityId，由调用方按小区补全）。 */
    public static final class DoorSpec {
        public final int id;
        public final String name;
        public final String kind;
        public final String online;

        DoorSpec(int id, String name, String kind, String online) {
            this.id = id;
            this.name = name;
            this.kind = kind;
            this.online = online;
        }
    }

    public static final class Result {
        public final List<DoorSpec> doors;
        /** -1 = 上游未返回字段；0 = 无到期限制；≥1 = 有到期限制。 */
        public final int authorizeExpired;

        Result(List<DoorSpec> doors, int authorizeExpired) {
            this.doors = doors;
            this.authorizeExpired = authorizeExpired;
        }
    }

    /** 分组键→门类型，顺序与 QinlinApi 保持一致（顺序影响去重时保留哪个 kind）。 */
    private static final String[] KEYS = {
            "buildingDoorList", "gateDoorList", "customDoorList", "commonlyUsedDoor",
            "userDoorDTOS", "doorList", "doors", "data", "list"
    };

    /**
     * @param data core.Js.parse 出来的节点（Map 或 List）
     * @param communityId 小区 id，仅用于占位（DoorSpec 不带它，由调用方补）
     */
    public static Result parse(Object data, int communityId) {
        List<DoorSpec> out = new ArrayList<DoorSpec>();

        if (data instanceof List) {
            for (Object o : (List<?>) data) addDoor(o, "门", out);
            return new Result(out, -1);   // 扁平数组分支：原实现不读 authorizeExpired
        }
        Map<String, Object> o = Js.asObj(data);
        if (o == null) return new Result(out, -1);

        int authorizeExpired = o.containsKey("authorizeExpired")
                ? Js.intOf(o, "authorizeExpired", -1) : -1;

        for (String key : KEYS) {
            if (!o.containsKey(key)) continue;
            String kind = kindOf(key);
            Object v = o.get(key);
            List<Object> arr = Js.asArr(v);
            if (arr != null) {
                for (Object item : arr) addDoor(item, kind, out);
                continue;
            }
            Map<String, Object> single = Js.asObj(v);
            if (single != null) {
                // commonlyUsedDoor 等键在上游是单个对象而非数组：必须按单门解析
                addDoor(single, kind, out);
            }
        }
        return new Result(out, authorizeExpired);
    }

    public static String kindOf(String key) {
        if (key == null) return "门";
        if ("gateDoorList".equals(key)) return "小区门";
        if ("buildingDoorList".equals(key)) return "楼栋门";
        if ("customDoorList".equals(key)) return "自定义门";
        if ("commonlyUsedDoor".equals(key)) return "常用门";
        return "门";
    }

    private static void addDoor(Object node, String kind, List<DoorSpec> out) {
        Map<String, Object> d = Js.asObj(node);
        if (d == null) return;
        int id = Js.intOf(d, "doorControlId", -1);
        if (id <= 0) return;
        String name = Js.str(d, "doorControlName", Js.str(d, "doorName", "门禁 " + id));
        for (DoorSpec existing : out) if (existing.id == id) return;   // 按 id 去重
        String online = Js.str(d, "online", "");
        out.add(new DoorSpec(id, name, kind, online));
    }
}
