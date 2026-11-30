package com.wb.qinlin;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * 主界面：只显示「当前选中的那一扇门 + 一键开门」。
 * 点右上角「门列表 ▸」以悬浮二级界面选门，选中的门立刻回填到主界面卡片。
 * 全部网络操作在后台线程执行；界面完全用代码构建，无第三方 UI 库。
 */
public class MainActivity extends Activity {

    private static final int REQ_DOOR = 1001;
    /** 日志二级弹窗：只用来在返回时刷新入口上的条数。 */
    private static final int REQ_LOG = 1002;
    /** 小组件设置浮层：返回后刷新桌面（改名/换色/绑门可能已变）。 */
    private static final int REQ_WIDGET_CFG = 1003;

    /**
     * 主界面配色。全部来自 res/values/colors.xml（深色版本在 values-night），
     * 本类不再持有任何色值——四个界面共用同一份语义色板，深色模式自动生效。
     *
     * <p>这些字段在 onCreate 里由 {@link #loadPalette()} 填充：资源色必须在
     * Context 附着之后才能取，不能写成编译期常量。</p>
     */
    private int C_BG, C_SURFACE, C_INK, C_SUB, C_MUTED, C_FAINT;
    private int C_BLUE, C_BLUE_FILL, C_RED, C_GREEN, C_NAVY, C_STEEL, C_FAIL;
    private int C_DOOR_BG, C_DOOR_BG_OFF, C_BLUE_SOFT, C_STROKE, C_RETRY_BG, C_RETRY_INK;
    private int C_TOGGLE_BG, C_TOGGLE_EDGE, C_LOGOUT_EDGE, C_EDGE;
    private int C_PILL_ON, C_PILL_OFF, C_LAST_BG, C_LAST_EDGE;
    private int C_METRIC_DIV, C_HAIRLINE, C_BANNER_1, C_BANNER_2, C_BANNER_EDGE, C_BANNER_SUB;
    private int C_HANDLE_OFF, C_BTN_TOP, C_BTN_BOTTOM, C_BTN_EDGE, C_BTN_PRESS_BOTTOM;
    private int C_BTN_PRESS_EDGE, C_BTN_OFF_BOTTOM;
    private int C_SEAM, C_SEAM_OFF, C_SEAM_BUSY;
    private int C_SURFACE_TOP, C_SURFACE_BOTTOM, C_HIGHLIGHT, C_BG_GLOW;
    private int C_CHIP_TOP, C_CHIP_BOTTOM, C_CHIP_EDGE, C_ACCENT;

    private void loadPalette() {
        C_BG = getColor(R.color.q_bg);
        C_SURFACE = getColor(R.color.q_surface);
        C_INK = getColor(R.color.q_ink);
        C_SUB = getColor(R.color.q_sub);
        C_MUTED = getColor(R.color.q_muted);
        C_FAINT = getColor(R.color.q_faint);
        C_BLUE = getColor(R.color.q_blue);
        C_BLUE_FILL = getColor(R.color.q_blue_fill);
        C_RED = getColor(R.color.q_red);
        C_GREEN = getColor(R.color.q_green);
        C_NAVY = getColor(R.color.q_navy);
        C_STEEL = getColor(R.color.q_steel);
        C_FAIL = getColor(R.color.q_fail);
        C_DOOR_BG = getColor(R.color.q_door_bg);
        C_DOOR_BG_OFF = getColor(R.color.q_door_bg_off);
        C_BLUE_SOFT = getColor(R.color.q_blue_soft);
        C_STROKE = getColor(R.color.q_edge_strong);
        C_RETRY_BG = getColor(R.color.q_retry_bg);
        C_RETRY_INK = getColor(R.color.q_retry_ink);
        C_TOGGLE_BG = getColor(R.color.q_toggle_bg);
        C_TOGGLE_EDGE = getColor(R.color.q_toggle_edge);
        C_LOGOUT_EDGE = getColor(R.color.q_logout_edge);
        C_EDGE = getColor(R.color.q_edge);
        C_PILL_ON = getColor(R.color.q_pill_on);
        C_PILL_OFF = getColor(R.color.q_pill_off);
        C_LAST_BG = getColor(R.color.q_last_bg);
        C_LAST_EDGE = getColor(R.color.q_last_edge);
        C_METRIC_DIV = getColor(R.color.q_hairline);
        C_HAIRLINE = getColor(R.color.q_hairline);
        C_BANNER_1 = getColor(R.color.q_banner_1);
        C_BANNER_2 = getColor(R.color.q_banner_2);
        C_BANNER_EDGE = getColor(R.color.q_banner_edge);
        C_BANNER_SUB = getColor(R.color.q_banner_sub);
        C_HANDLE_OFF = getColor(R.color.q_handle_off);
        C_BTN_TOP = getColor(R.color.q_btn_top);
        C_BTN_BOTTOM = getColor(R.color.q_btn_bottom);
        C_BTN_EDGE = getColor(R.color.q_btn_edge);
        C_BTN_PRESS_BOTTOM = getColor(R.color.q_btn_press_bottom);
        C_BTN_PRESS_EDGE = getColor(R.color.q_btn_press_edge);
        C_BTN_OFF_BOTTOM = getColor(R.color.q_btn_off_bottom);
        C_SEAM = getColor(R.color.q_seam);
        C_SEAM_OFF = getColor(R.color.q_seam_off);
        C_SEAM_BUSY = getColor(R.color.q_seam_busy);
        C_SURFACE_TOP = getColor(R.color.q_surface_top);
        C_SURFACE_BOTTOM = getColor(R.color.q_surface_bottom);
        C_HIGHLIGHT = getColor(R.color.q_highlight);
        C_BG_GLOW = getColor(R.color.q_bg_glow);
        C_CHIP_TOP = getColor(R.color.q_chip_top);
        C_CHIP_BOTTOM = getColor(R.color.q_chip_bottom);
        C_CHIP_EDGE = getColor(R.color.q_chip_edge);
        C_ACCENT = getColor(R.color.q_accent);
    }

    /** 记录卡默认展示行数；点「展开」一次展开到 20 行（再多对「上次开成没成」没有意义）。 */
    private static final int DEFAULT_RECORDS = 3;
    /** 展开上限：不超过 OpenRecord.MAX（60），但一次铺 60 行会把主界面顶得很长。 */
    private static final int RECORDS_EXPANDED = 20;

    /** 启动 / 开门耗时打点：真机可直接从日志读出首帧与端到端耗时，验证优化效果。 */
    private long createT0;
    private boolean firstFrameLogged;

    /** 只在登录态真正变化时留痕，避免 onResume 反复刷日志。 */
    private Boolean lastLoginState;

    private EditText phoneEt;
    private EditText codeEt;
    /** 登录表单的两个按钮：请求在途时禁用，给出「已收到，别重复点」的视觉反馈。 */
    private Button smsBtn;
    private Button loginBtn;
    /**
     * 在途防护：以前按钮是局部变量、也没有任何标志位，连点会并发登录。
     * 服务端按账号单会话，旧请求后到会用已作废的凭证覆盖新 session。
     */
    private boolean sendingSms;
    private boolean loggingIn;
    /** 凭证被服务端判超时但本机仍保留时，给一条「不收短信即可恢复」的退路。 */
    private Button retryBtn;

    /**
     * 日志入口按钮：主界面不再内嵌日志区，点它打开二级弹窗（与门列表同款浮层）。
     * 按钮上带条数，收起状态下也能看出后台确实在记录。
     */
    private Button logToggle;
    /**
     * 未登录态的「组件设置」入口。
     *
     * <p>组件设置原本只挂在门卡底部，而门卡在未登录时整块隐藏，于是没登录就改不了
     * 组件名 / 主题色 / 绑门（2026-11-26 真机测试发现）。这里补一个独立入口，
     * 只在「未登录 + 桌面上确实已经放了组件」时出现——新用户首屏不会多一行无关链接。</p>
     */
    private TextView widgetCfgLink;
    private int logCount;
    /** 弹窗是否已打开：避免连点入口叠出多个窗口。 */
    private boolean logPanelOpen;
    /** 门列表 / 组件设置浮层同理：连点会在栈里叠两个实例，返回时要按两次才回主界面。 */
    private boolean doorListOpen;
    private boolean widgetCfgOpen;
    /**
     * 本次运行是否已经弹过「首次选门」引导。
     * 只在本 Activity 实例内生效：避免 onResume 反复拉起门列表，
     * 又能在重新登录（onboardingShown 复位）后照常再引导一次。
     */
    private boolean onboardingShown;
    /** 正在打开的门列表是不是「首次选门」引导：决定选完后的提示文案。 */
    private boolean doorListOnboarding;

    /** 开门按钮，以及把它推到单手舒适区的两块弹性留白（上：推开按钮，下：吸收剩余高度）。 */
    private Button openBtn;
    private View centerSpacer;
    private View bottomSpacer;
    private boolean centering;
    /** 单手操作：开门请求进行中禁止连点，避免拇指重复触发多条开门指令。 */
    private boolean opening;
    private Runnable resetOpenBtnTask;

    /** 开门成功的顶部横幅：替代屏幕下方的 Toast，点按钮时不会被手指挡住。 */
    private View openBanner;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideBannerTask = new Runnable() {
        @Override public void run() { dismissOpenedBanner(); }
    };
    /** 合并刷新入口上的条数：短时间内多条日志只更新一次文本。 */
    private final Runnable countTask = new Runnable() {
        @Override public void run() { updateLogToggleText(); }
    };

    /** 订阅 AppLog：主界面只更新入口条数，日志正文由二级弹窗自己渲染。 */
    private final AppLog.Listener logListener = new AppLog.Listener() {
        @Override public void onLog(final AppLog.Entry e) {
            uiHandler.removeCallbacks(countTask);
            uiHandler.postDelayed(countTask, 120);
        }
    };

    /** 「选中的门」卡片：门形图示 + 名称 + 区域/在线 + id。 */
    private TextView doorTagTv;
    private TextView selectedDoorTv;
    private TextView doorStateTv;
    private TextView doorMetaTv;
    /** 门牌状态细缝：位置固定，只在线 / 未就绪 / 开门中三态之间换色。 */
    private View doorSeam;
    private GradientDrawable doorCardBg;
    private GradientDrawable doorPlateBg;
    private GradientDrawable doorHandleBg;
    /**
     * 门形图示本体：纯色块拼的图形，读屏原本什么也读不到。
     * 现在按「有没有选门 / 门在不在线」给它一句 contentDescription。
     */
    private View doorGlyph;

    /** 未登录时的「登录后可以做什么」说明卡：填掉原来近半屏的空白。 */
    private LinearLayout guestCard;

    /** 登录表单整体（未登录时显示）；已登录时整块隐藏。 */
    private LinearLayout loginBox;
    /** 品牌标题区：仅未登录时显示，已登录时账号卡片已表明身份。 */
    private LinearLayout brandBox;
    /** 顶部常驻的登录态卡片（在 ScrollView 之外，状态框自动滚动不会把它推走）。 */
    private LinearLayout accountBox;
    private TextView accountTv;
    private TextView communityTv;
    private TextView avatarTv;
    /** 开门区（门卡片 + 主按钮下方的记录卡）：整体随登录态显示/隐藏。 */
    private LinearLayout openArea;

    /** 门卡内的三格指标：今日开门 / 上次响应 / 网关直连。 */
    private TextView statTodayTv;
    private TextView statRespTv;
    private TextView statGwTv;
    /** 「上次开门」摘要条：左为时间与结果，右为耗时。 */
    private TextView lastOpenTv;
    private TextView lastMsTv;
    /** 在线胶囊的底色：在线/离线两种状态换色。 */
    private GradientDrawable onlinePillBg;

    /** 最近开门记录卡与其行容器。 */
    private LinearLayout recordsCard;
    private LinearLayout recordsBox;
    private TextView recordsMoreTv;
    private int recordsLimit = DEFAULT_RECORDS;
    /** 底部版本行：未登录时页面被登录表单占满，这行会被挤出屏幕，索性只对已登录显示。 */
    private TextView versionFooter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        createT0 = System.currentTimeMillis();
        super.onCreate(savedInstanceState);
        loadPalette();              // 资源色必须在 super.onCreate 之后取
        applyStatusBarTint();
        AppLog.init(this);
        Prefs.migrateSecureFields(this);   // 历史明文凭证一次性升级为 Keystore 密文（幂等、不丢数据）
        QinlinApi.setOpenid(Prefs.openid(this));
        QinlinApi.PREFERRED_COMM_MODE = Prefs.commMode(this);   // 沿用上次成功的小区请求姿势
        buildUi();

        // 订阅新日志：只用来刷新入口按钮上的条数（日志正文由弹窗渲染），
        // 主线程不再为每条日志重建一次长文本。
        AppLog.addListener(logListener);
        AppLog.startup(this);       // 识别覆盖安装 / 版本变化 + 记录本机状态快照
        AppLog.i(AppLog.SYS, "注入设备标识 openid=" + AppLog.fp(Prefs.openid(this)));

        String savedPhone = Prefs.phone(this);
        if (savedPhone.length() > 0) phoneEt.setText(savedPhone);
        refreshDoorLabel();
        applyLoginState();          // 重进 App 时按本机凭证恢复登录态 / 未登录态

        probeOnForegroundAsync();   // 按需探活：冷启动检查一次凭证是否已被作废（带短节流防抖）

        if (!Prefs.loggedIn(this)) {
            AppLog.i(AppLog.SYS, Prefs.sessionExpired(this)
                    ? "本机凭证仍在，但上次被服务端判为失效（常见原因：官方 App 重新登录踢掉本会话）；可点「重试连接」或重新短信登录。"
                    : "首次使用：输入手机号 → 获取验证码 → 登录。凭证仅保存在本机。");
        } else {
            AppLog.ok(AppLog.LOGIN, "检测到本机凭证 " + AppLog.fp(Prefs.session(this))
                    + "，可直接开门；若提示凭证失效请重新登录");
        }

        // 已登录但本机还没存过小区名（例如刚升级到登录态版本）：先看门列表缓存——
        // 缓存里本来就带小区名（同一账号），直接复用可省一次 communityInfo 请求；
        // 没有缓存才后台静默补齐，不弹 busy、不滚动状态框，避免一打开 App 就跳到页面底部。
        String savedSession = Prefs.session(this);
        if (Prefs.loggedIn(this) && Prefs.communityName(this).length() == 0) {
            DoorCache.Data dc = DoorCache.load(this);
            if (dc != null && dc.communityName.length() > 0) {
                Prefs.setCommunityName(this, dc.communityName);
                AppLog.i(AppLog.DOORS, "从门列表缓存补齐小区名：" + dc.communityName + "（省一次联网）");
                applyLoginState();   // 顶部账号卡片标题此时才有内容可显示
            } else {
                loadCommunityName(savedSession);
            }
        }

        // 首次使用 / 还没确认过要控制的门：进门列表选门，选完再回主界面。
        // 已经选过门的账号，冷启动一律直接进主界面，不再打扰。
        maybeShowOnboarding();
    }

    @Override
    protected void onDestroy() {
        AppLog.removeListener(logListener);
        uiHandler.removeCallbacks(hideBannerTask);
        uiHandler.removeCallbacks(countTask);
        if (resetOpenBtnTask != null) uiHandler.removeCallbacks(resetOpenBtnTask);
        super.onDestroy();
    }

    /** 从悬浮门列表返回后，立刻把选中的门刷新到主界面。 */
    @Override
    protected void onResume() {
        super.onResume();
        // 兜底复位：日志弹窗无论怎么退出，回到主界面后入口都必须还能点
        logPanelOpen = false;
        doorListOpen = false;
        widgetCfgOpen = false;
        updateLogToggleText();
        refreshDoorLabel();
        applyLoginState();
        refreshStats();        // 回到前台补刷「网关直连」与记录（可能在别处开过门）
        probeOnForegroundAsync(); // 回到前台再检查一次（短时间内不重复发请求）
        // 桌面小部件跟着界面状态走：登录 / 换门 / 退出后，桌面上那张卡片要立刻反映最新的门
        OpenWidget.refreshAll(this);
    }

    /** 键盘收起、窗口尺寸变化、切回前台后重新对齐按钮。 */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) centerOpenButton();
    }

    /**
     * Manifest 已声明 orientation|screenSize|keyboardHidden：旋转不重建 Activity，
     * 登录表单里已输入的手机号 / 验证码不会丢，开门中的按钮状态与防连点标志也原样保留
     * （重建会把 opening 复位，理论上可再次下发开门指令——这是原本的隐患之一）。
     * 代价是窗口尺寸变了要自己重新校正按钮位置。
     */
    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        centerOpenButton();   // 旋转后窗口高度变化，把按钮重新校回 57% 单手区
    }

    /**
     * 打开分类日志二级弹窗：与门列表一样的悬浮浮层，盖在主界面之上，
     * 主界面保持原样（开门按钮不会被顶走），关掉就回到原状态。
     */
    private void openLogPanel() {
        if (logPanelOpen) return;
        logPanelOpen = true;
        try {
            startActivityForResult(new Intent(this, LogActivity.class), REQ_LOG);
        } catch (Exception e) {
            logPanelOpen = false;
            AppLog.e(AppLog.ERR, "打开日志弹窗失败 " + AppLog.stack(e));
            toast("打开日志失败：" + e.getMessage());
        }
    }

    /** 入口文案：带上条数，收起状态下也能看出后台确实在写日志。 */
    private void updateLogToggleText() {
        if (logToggle == null) return;
        logCount = AppLog.size();
        logToggle.setText(logCount > 0
                ? "▾ 查看分类日志 · 共 " + logCount + " 条"
                : "▾ 查看分类日志");
    }

    /** 悬浮门列表选中一扇门：即时把结果写进主界面卡片 + 持久可见的反馈。 */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_LOG) {
            logPanelOpen = false;
            updateLogToggleText();      // 弹窗里可能清空 / 筛选过，回来刷新条数
            return;
        }
        if (requestCode == REQ_WIDGET_CFG) {
            widgetCfgOpen = false;
            // 设置界面里可能改了默认门的绑定，回来刷新桌面卡片与门信息
            OpenWidget.refreshAll(this);
            refreshDoorLabel();
            return;
        }
        if (requestCode == REQ_DOOR) {
            doorListOpen = false;
            boolean wasOnboarding = doorListOnboarding;
            doorListOnboarding = false;
            if (resultCode != RESULT_OK || data == null) {
                // 首次引导被跳过：不标记确认，下次冷启动仍会再引导一次
                if (wasOnboarding) {
                    AppLog.w(AppLog.DOORS, "首次选门引导被跳过：本机仍无确认的门，下次启动会再提示");
                }
                return;
            }
            refreshDoorLabel();
            String name = data.getStringExtra("door_name");
            if (name == null) name = Prefs.doorName(this);
            // 确认完成标记按手机号记：以后冷启动 / 重新登录直接进主界面，换账号才重新引导
            Prefs.setDoorConfirmed(this, Prefs.phone(this));
            AppLog.ok(AppLog.DOORS, "选门已回填主界面 | 名称=" + name
                    + " | did=" + Prefs.doorId(this) + " cid=" + Prefs.communityId(this)
                    + " | 已标记该手机号完成首次选门引导");
            toast(wasOnboarding
                    ? "已选好：" + name + "，以后打开 App 直接进入开门界面"
                    : "已选择：" + name);
            if (wasOnboarding) statusOk("首次选门完成：当前开门已设为「" + name
                    + "」。以后打开 App 或重新登录都直接进主界面。");
            return;
        }
    }

    /** 统一的小工具收敛在 {@link Ui}，这里只保留一行委托，调用点不用改。 */
    private int dp(int v) {
        return Ui.dp(this, v);
    }

    /**
     * 状态栏 / 导航栏与页面同色，图标颜色跟着明暗翻转。
     *
     * <p>旧版直接继承系统 Theme.Material.Light.NoActionBar，状态栏保留默认灰 #757575，
     * 压在 #F5F7FB 的页面上像一条没做完的带子——这是审计里最扎眼的一条。
     * 主题里已声明过一次（API 27+ 生效），这里直接用系统 UI 标志再设一遍：
     * 一是盖住个别 ROM 对主题项的改写，二是 {@code windowLightNavigationBar}
     * 属性要 API 27，而 {@code SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR} 常量 API 26 就有，
     * 用代码设能让 minSdk 26 的机器也拿到浅色导航栏图标。</p>
     */
    private void applyStatusBarTint() {
        try {
            getWindow().setStatusBarColor(C_BG);
            getWindow().setNavigationBarColor(C_BG);
            boolean night = (getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            int flags = getWindow().getDecorView().getSystemUiVisibility();
            if (night) {
                flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            getWindow().getDecorView().setSystemUiVisibility(flags);
        } catch (Throwable t) {
            AppLog.w(AppLog.UI, "系统栏着色失败：" + t);
        }
    }

    /**
     * 边衬适配：把状态栏 / 导航栏 / 刘海的高度加到根容器内边距上。
     *
     * <p>targetSdk 33 下系统默认让内容避让系统栏（这些 insets 已被 DecorView 消费，
     * 读到的就是 0，行为与改动前完全一致）；但 targetSdk 升到 35 会强制 edge-to-edge，
     * 那时内容会直接压到状态栏底下。提前把这条通路接好，将来只改 targetSdk 即可。</p>
     */
    private void applyWindowInsets(final View root) {
        final int baseL = root.getPaddingLeft();
        final int baseT = root.getPaddingTop();
        final int baseR = root.getPaddingRight();
        final int baseB = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                // 用旧版 getter：API 26 起一直可用，且被消费时明确返回 0。
                // 不引用 WindowInsets.Type（API 30 才有的类），避免低版本校验期找不到类。
                v.setPadding(baseL + insets.getSystemWindowInsetLeft(),
                        baseT + insets.getSystemWindowInsetTop(),
                        baseR + insets.getSystemWindowInsetRight(),
                        baseB + insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        root.requestApplyInsets();
    }

    private TextView label(String text, int sizeSp, int color, boolean bold) {
        return Ui.label(this, text, sizeSp, color, bold);
    }

    /**
     * 通用次要按钮：圆角 12dp + 系统涟漪。
     *
     * <p>旧实现 {@code setBackgroundColor(bg)} 会把 Button 自带的 StateList（含 ripple）
     * 整个换掉，于是登录页最重要的两个按钮是方角、无按下态的，和全站圆角容器割裂。
     * 现在统一走 {@link Ui#rippled}：圆角内容 + 裁在圆角内的涟漪。</p>
     */
    private Button button(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(Ui.T_BODY);
        // Button 的原生默认 gravity 是 center_vertical|fill_horizontal（文字水平填充＝左对齐）。
        // 换了自绘背景也换不掉这个默认值，所有按钮都显式居中，开门大按钮尤其明显。
        b.setGravity(Gravity.CENTER);
        b.setBackground(Ui.rippled(this, bg, Ui.R_MD, 0));
        b.setMinHeight(dp(46));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    /**
     * 开门主按钮的三态背景：朱红渐变 + 顶部高光边，按压深红，请求中置灰。
     * 纯平色在屏幕上像一块贴纸；两档红 + 1px 亮边让它重新有了「可按下去」的体积。
     * 两端白字对比度均 >= 4.5:1（浅 4.53 / 5.44，深 4.50 / 5.97）。
     */
    private StateListDrawable makeOpenButtonDrawable() {
        GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] { C_BTN_TOP, C_BTN_BOTTOM });
        normal.setCornerRadius(dp(Ui.R_PRESS));
        normal.setStroke(dp(1), C_BTN_EDGE);

        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(C_BTN_PRESS_BOTTOM);
        pressed.setCornerRadius(dp(Ui.R_PRESS));
        pressed.setStroke(dp(1), C_BTN_PRESS_EDGE);

        GradientDrawable disabled = new GradientDrawable();
        disabled.setColor(C_BTN_OFF_BOTTOM);
        disabled.setCornerRadius(dp(Ui.R_PRESS));
        disabled.setStroke(dp(1), C_STEEL);

        StateListDrawable s = new StateListDrawable();
        s.addState(new int[] { android.R.attr.state_pressed }, pressed);
        s.addState(new int[] { -android.R.attr.state_enabled }, disabled);
        s.addState(new int[] {}, normal);
        return s;
    }

    /** 状态细缝只换颜色，不换位置；读屏语义由旁边的文字承担，不靠颜色单独传意。 */
    private void setSeam(int color) {
        if (doorSeam != null) Ui.setSeamColor(doorSeam, color);
    }

    /** 开门请求期间把按钮就地置为「开门中…」并禁用（StateListDrawable 自动切灰）。 */
    private void applyOpenButtonState(boolean busy, String label) {
        if (openBtn == null) return;
        openBtn.setEnabled(!busy);
        openBtn.setText(label);
        if (busy) setSeam(C_SEAM_BUSY);
        if (busy) {
            openBtn.animate().cancel();
            openBtn.setScaleX(1f);
            openBtn.setScaleY(1f);
        }
    }

    /**
     * 后台线程回到界面前的存活检查：开门请求最长可跑十几秒，
     * 期间 Activity 可能已 finish / destroy，这时绝不能再碰它的 View。
     */
    private boolean uiAlive() {
        return !isFinishing() && !isDestroyed();
    }

    /** 成功 / 失败都复位按钮；成功后短暂显示「已开门 ✓」，不用低头看日志也能确认。 */
    private void finishOpen(final boolean success) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (!uiAlive()) return;
                opening = false;
                if (resetOpenBtnTask != null) uiHandler.removeCallbacks(resetOpenBtnTask);
                applyOpenButtonState(false, success ? "已开门" : "开  门");
                // 开门结果先在细缝上停两秒，再回落到「门在不在线」的常态。
                setSeam(success ? C_SEAM : C_SEAM_BUSY);
                uiHandler.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (uiAlive()) refreshDoorLabelUi();
                    }
                }, 2000);
                if (openBtn != null) {
                    openBtn.animate().cancel();
                    openBtn.setScaleX(1f);
                    openBtn.setScaleY(1f);
                    // 开门期间按钮是 disabled，触控监听不会收到 ACTION_UP，阴影会停在按下态。
                    // 结果回来时主动恢复，避免成功提示过后按钮还「陷着」。
                    openBtn.setElevation(dp(10));
                }
                if (success) {
                    resetOpenBtnTask = new Runnable() {
                        @Override public void run() {
                            if (openBtn != null) openBtn.setText("开  门");
                        }
                    };
                    uiHandler.postDelayed(resetOpenBtnTask, 2000);
                }
            }
        });
    }

    /**
     * 把开门按钮的触控热区向外扩展（左右 +12dp、上 +8dp、下 +24dp）。
     * 单手拇指自然落点通常偏下偏右，按在按钮边缘外一点也能命中；
     * 热区按父容器坐标系计算，由 centerOpenButton() 在每次布局完成后重设。
     */
    private void expandOpenButtonHitArea() {
        if (openBtn == null || !(openBtn.getParent() instanceof View)) return;
        View parent = (View) openBtn.getParent();
        if (openBtn.getVisibility() != View.VISIBLE) {
            // 关键：按钮隐藏后 getHitRect() 返回的是上一次布局的旧矩形（宽高都 > 0），
            // 旧代码据此继续 setTouchDelegate —— 于是登录表单的空白处点击会被转给
            // 一个看不见的开门按钮，凭证超时态下甚至会经自动恢复真的把门打开。
            parent.setTouchDelegate(null);
            return;
        }
        Rect r = new Rect();
        openBtn.getHitRect(r);
        if (r.width() <= 0 || r.height() <= 0) return;
        r.left = Math.max(0, r.left - dp(12));
        r.right += dp(12);
        r.top = Math.max(0, r.top - dp(8));
        r.bottom += dp(24);
        parent.setTouchDelegate(new TouchDelegate(r, openBtn));
    }

    /** 撤掉开门按钮的扩展热区（按钮被隐藏时调用，不依赖下一次布局）。 */
    private void clearOpenButtonHitArea() {
        if (openBtn == null) return;
        if (openBtn.getParent() instanceof View) {
            ((View) openBtn.getParent()).setTouchDelegate(null);
        }
    }

    /**
     * 门形图示：浅蓝圆角方块 + 门轮廓 + 红色把手。
     * 外框与门板的描边色由 refreshDoorLabel() 按「是否已选门」切换，
     * 未选门时整体转灰，一眼能看出当前没有可开的门。
     */
    private View makeDoorGlyph() {
        FrameLayout icon = new FrameLayout(this);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(64)));

        doorCardBg = new GradientDrawable();
        doorCardBg.setColor(C_DOOR_BG);
        doorCardBg.setCornerRadius(dp(Ui.R_MD));   // 面板 12dp，与本世界一致
        doorCardBg.setStroke(dp(1), C_EDGE);       // 发丝边，不再用蓝描边抢门号
        icon.setBackground(doorCardBg);

        doorPlateBg = new GradientDrawable();
        doorPlateBg.setColor(Color.TRANSPARENT);
        doorPlateBg.setCornerRadius(dp(Ui.R_SM));
        doorPlateBg.setStroke(dp(1), C_SEAM_OFF);
        View plate = new View(this);
        plate.setBackground(doorPlateBg);
        icon.addView(plate, new FrameLayout.LayoutParams(dp(28), dp(38), Gravity.CENTER));

        doorHandleBg = new GradientDrawable();
        doorHandleBg.setShape(GradientDrawable.OVAL);
        doorHandleBg.setColor(C_RED);
        View knob = new View(this);
        knob.setBackground(doorHandleBg);
        FrameLayout.LayoutParams klp = new FrameLayout.LayoutParams(
                dp(5), dp(5), Gravity.CENTER);
        klp.leftMargin = dp(18);
        klp.topMargin = dp(6);
        icon.addView(knob, klp);
        // 图示是纯色块拼的，读屏默认读不到任何信息；给一句状态描述，随选中态更新。
        icon.setContentDescription("门形图示：还没有选择门");
        doorGlyph = icon;
        return icon;
    }

    private void buildUi() {
        // ---- 页面容器：整页浅底，卡片直接落在页面上 ----
        // 旧版是「红卡里再套白卡」，两层边框把开门区推高、又显得拥挤；
        // 现在红只留给开门按钮，门信息用一张白卡承载，视觉重心落在按钮上。
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(C_BG);
        page.setPadding(dp(14), dp(6), dp(14), dp(20));   // 底部留出导航条/手势条的高度

        // ---- 1. 顶部：未登录 = 品牌 + 登录表单；已登录 = 一行账号 + 小区名 + 退出 ----
        brandBox = new LinearLayout(this);
        brandBox.setOrientation(LinearLayout.VERTICAL);
        brandBox.addView(label("qinlin · 无广告", Ui.T_HEADLINE, C_INK, true));
        TextView sub = label("手机本机直连云端网关\n无服务器 / 无域名 / 无广告 SDK",
                12, C_SUB, false);
        sub.setPadding(0, dp(4), 0, dp(6));
        brandBox.addView(sub);

        loginBox = new LinearLayout(this);
        loginBox.setOrientation(LinearLayout.VERTICAL);
        loginBox.setPadding(0, dp(4), 0, 0);
        // 标签与输入框建立 labelFor 关联：无障碍树里两者原本是孤立节点，
        // 读屏只会念 hint，念不出「这是手机号还是验证码」。
        TextView phoneLab = label("手机号", Ui.T_BODY, C_INK, true);
        loginBox.addView(phoneLab);
        phoneEt = new EditText(this);
        phoneEt.setId(View.generateViewId());
        phoneEt.setHint("11 位手机号");
        phoneEt.setContentDescription("手机号，11 位数字");
        phoneLab.setLabelFor(phoneEt.getId());
        phoneEt.setInputType(InputType.TYPE_CLASS_PHONE);
        // 长度硬限制：粘贴超长字符串时直接截断，省得先报错再手改
        phoneEt.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(11)});
        phoneEt.setSingleLine(true);
        loginBox.addView(phoneEt);

        codeEt = new EditText(this);
        codeEt.setHint("短信验证码");
        codeEt.setContentDescription("短信验证码，4 到 8 位数字");
        codeEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        codeEt.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(8)});
        codeEt.setSingleLine(true);
        loginBox.addView(codeEt);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(6), 0, 0);
        smsBtn = button("发送验证码", C_BLUE_SOFT,
                C_NAVY);
        loginBtn = button("登录", C_BLUE_FILL, Color.WHITE);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        half.setMargins(0, dp(6), dp(4), 0);
        smsBtn.setLayoutParams(half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        half2.setMargins(dp(4), dp(6), 0, 0);
        loginBtn.setLayoutParams(half2);
        row.addView(smsBtn);
        row.addView(loginBtn);
        loginBox.addView(row);

        // 服务端会话超时后本机凭证仍在：先给一次「重新检查登录状态」的机会，
        // 只有确认恢复不了才需要重新收短信。默认隐藏，避免干扰首次登录。
        retryBtn = button("凭证已失效？点此重试连接", C_RETRY_BG,
                C_RETRY_INK);
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        retryLp.topMargin = dp(6);
        retryBtn.setLayoutParams(retryLp);
        retryBtn.setVisibility(View.GONE);
        retryBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { retrySession(); }
        });
        loginBox.addView(retryBtn);

        smsBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { doSendSms(); }
        });
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { doLogin(); }
        });

        accountBox = buildAccountHeader();   // 已登录时替代上面两块

        page.addView(brandBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(loginBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(accountBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- 1.5 未登录说明卡：登录表单下方原本空掉近半屏，这里用三步说明填住 ----
        guestCard = buildGuestCard();
        LinearLayout.LayoutParams guestLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        guestLp.topMargin = dp(18);
        page.addView(guestCard, guestLp);

        // ---- 2. 开门卡 ----
        openArea = new LinearLayout(this);
        openArea.setOrientation(LinearLayout.VERTICAL);
        openArea.addView(buildDoorCard());
        LinearLayout.LayoutParams openAreaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        openAreaLp.topMargin = dp(12);
        page.addView(openArea, openAreaLp);

        // ---- 3. 顶部弹性留白：把开门按钮推到窗口纵向 57%（单手拇指舒适弧内）----
        centerSpacer = new View(this);
        centerSpacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0));
        page.addView(centerSpacer);

        // ---- 4. 开门按钮：整屏最大的触控区，高度取屏幕高 13%（96~116dp）----
        openBtn = button("开  门", Color.TRANSPARENT, Color.WHITE);
        openBtn.setTextSize(Ui.T_DISPLAY);
        openBtn.setTypeface(Typeface.DEFAULT_BOLD);
        openBtn.setBackground(makeOpenButtonDrawable());
        // 阴影交给系统 elevation：API 21+ 原生支持，圆角 outline 由背景自动推导，
        // 不需要自绘 shadow layer（那会让文字也发虚）。按压收回的动作在下方触控监听里做。
        openBtn.setElevation(dp(10));
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int btnH = Math.max(dp(96), Math.min(dp(116), (int) (screenH * 0.13f)));
        LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, btnH);
        openLp.topMargin = dp(10);
        openBtn.setLayoutParams(openLp);
        page.addView(openBtn);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // 点击瞬间先给一次触觉反馈：不用等网络返回就知道「按到了」
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                doOpen();
            }
        });
        // 按下轻微缩小再回弹，给单手点击一个明确的触觉外反馈；返回 false 不影响点击分发。
        openBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (!v.isEnabled()) return false;
                // 系统开了「移除动画」就不做缩放下压：动画时长缩放为 0 时它不会消失，
                // 而是让按钮一步缩到 97% 停在那里——一个静止的变形，比不动更碍眼。
                // 触觉反馈和涟漪不受影响，按下的确认感仍然在。
                // 无论动画开关如何，按压都收阴影——这是状态反馈，不是装饰动效。
                boolean down = e.getAction() == MotionEvent.ACTION_DOWN;
                boolean up = e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL;
                if (down) v.setElevation(dp(3));
                if (up) v.setElevation(dp(10));
                if (!Ui.motionOn(MainActivity.this)) {
                    if (down) {
                        // 按住期间用户改了系统设置时可能残留缩放，按下这一下顺手复位。
                        v.setScaleX(1f);
                        v.setScaleY(1f);
                    }
                    return false;
                }
                if (down) {
                    v.animate().cancel();
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
                } else if (up) {
                    v.animate().cancel();
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            }
        });

        // ---- 5. 最近开门记录：填掉按钮下方空间，同时是「门到底开没开」的现场凭证 ----
        recordsCard = buildRecordsCard();
        LinearLayout.LayoutParams recLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        recLp.topMargin = dp(12);
        page.addView(recordsCard, recLp);

        // ---- 6. 底部收口：日志入口 + 版本行，剩余高度由这段弹性空间吸收 ----
        bottomSpacer = new View(this);
        bottomSpacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        page.addView(bottomSpacer);

        logToggle = new Button(this);
        logToggle.setAllCaps(false);
        logToggle.setTextSize(Ui.T_BODY);
        logToggle.setTypeface(Typeface.DEFAULT_BOLD);
        logToggle.setTextColor(C_NAVY);
        logToggle.setGravity(Gravity.CENTER);   // Button 原生默认左对齐，显式居中
        GradientDrawable toggleBg = new GradientDrawable();
        toggleBg.setColor(C_TOGGLE_BG);
        toggleBg.setCornerRadius(dp(Ui.R_MD));
        toggleBg.setStroke(dp(1), C_TOGGLE_EDGE);
        logToggle.setBackground(toggleBg);
        logToggle.setMinHeight(dp(46));
        logToggle.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.topMargin = dp(8);
        logToggle.setLayoutParams(toggleLp);
        logToggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                openLogPanel();
            }
        });
        updateLogToggleText();
        // 未登录态的组件设置入口（详见字段注释）：默认隐藏，由 applyLoginStateUi 按需显示
        widgetCfgLink = Ui.action(this, "组件设置（改名 / 换色 / 绑门）", C_BLUE);
        widgetCfgLink.setGravity(Gravity.CENTER);
        widgetCfgLink.setPadding(0, dp(10), 0, dp(2));
        widgetCfgLink.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openWidgetConfig(); }
        });
        widgetCfgLink.setVisibility(View.GONE);
        page.addView(widgetCfgLink);
        page.addView(logToggle);
        versionFooter = makeVersionFooter();
        page.addView(versionFooter);

        // 顶层叠加：可滚动的页面 + 屏幕最上方的「已开门」横幅。
        // 横幅盖在顶部而不是出现在屏幕下方，点开门按钮时手指遮不到。
        //
        // 为什么整页套 ScrollView：声明 configChanges 后旋转不重建，横屏 / 分屏时
        // 可用高度只剩一半，而页面内容高约 650dp —— 旧的 MATCH_PARENT 直铺会把
        // 开门按钮和它下面的记录卡整块裁到屏幕外，且没有任何滚动手段，只能退出重进。
        // fillViewport=true 保证竖屏内容不足时仍撑满整屏，视觉与原来完全一致。
        ScrollView scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroller.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout rootLayer = new FrameLayout(this);
        rootLayer.addView(scroller, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        openBanner = makeOpenBanner();
        FrameLayout.LayoutParams bannerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        bannerLp.setMargins(dp(12), dp(8), dp(12), 0);
        openBanner.setLayoutParams(bannerLp);
        openBanner.setVisibility(View.GONE);
        openBanner.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dismissOpenedBanner(); }
        });
        rootLayer.addView(openBanner);
        // 页面底：顶部一点环境径向光，往下淡出成纯底色。极轻，只为把卡片从背景里托出来。
        rootLayer.setBackground(Ui.ambient(this, C_BG_GLOW, C_BG, getResources().getDisplayMetrics().heightPixels));
        setContentView(rootLayer);
        applyWindowInsets(rootLayer);        // 见方法注释：targetSdk 33 下读到 0，不影响现有布局

        refreshStats();         // 记录 / 指标首帧就位（本机数据，不联网）
        centerOpenButton();     // 首帧布局完成后校正按钮位置
    }

    /**
     * 已登录时的顶部信息行：一行账号 + 小区名当标题 + 退出胶囊。
     * 旧版是一张 96dp 的蓝色大卡，占地方又只说了「账号 138****8000」；
     * 现在把小区名升成标题——用户更需要确认「我在哪个小区」。
     */
    private LinearLayout buildAccountHeader() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(0, dp(2), 0, 0);

        // 圆角头像牌：用小区名首字，给顶栏一个视觉锚点，也把「这是谁家」前置。
        avatarTv = label("门", Ui.T_BODY, Color.WHITE, true);
        avatarTv.setGravity(Gravity.CENTER);
        avatarTv.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        avatarTv.setBackground(Ui.rippled(this, C_BLUE_FILL, Ui.R_MD, 0));
        avatarTv.setElevation(dp(4));
        box.addView(avatarTv);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(9), 0, 0, 0);
        accountTv = label("已登录", Ui.T_CAPTION, C_SEAM, true);
        accountTv.setCompoundDrawablesWithIntrinsicBounds(
                Ui.dot(this, C_SEAM, 6), null, null, null);
        accountTv.setCompoundDrawablePadding(dp(6));
        info.addView(accountTv);
        communityTv = label("小区：—", Ui.T_TITLE, C_INK, true);
        communityTv.setPadding(0, dp(3), 0, 0);
        communityTv.setSingleLine(true);
        communityTv.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(communityTv);

        TextView logout = label("退出", Ui.T_CAPTION, C_RED, true);
        logout.setTextSize(Ui.T_BODY_S);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(C_SURFACE);
        pill.setCornerRadius(dp(Ui.R_PILL));
        pill.setStroke(dp(1), C_LOGOUT_EDGE);
        logout.setBackground(pill);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(dp(14), dp(7), dp(14), dp(7));
        logout.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { doLogout(); }
        });
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = dp(12);
        box.addView(info, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(logout, pillLp);
        box.setVisibility(View.GONE);   // 由 applyLoginState() 按凭证决定
        return box;
    }

    /**
     * 未登录说明卡：登录表单下方原先是近半屏空白（底部弹性留白把日志入口推到了屏幕最下面）。
     * 这里用三步说明把中间填住——既解释了这个 App 怎么用，也顺带回答了
     * 「为什么不用装官方 App」「数据存哪儿」这两个首次使用必然会问的问题。
     */
    private LinearLayout buildGuestCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(Ui.roundRect(this, C_SURFACE, Ui.R_MD, 1, C_EDGE));
        card.setElevation(dp(1));

        card.addView(label("登录后可以做什么", Ui.T_BODY, C_INK, true));
        card.addView(guestStep("1", "登录", "手机号 + 短信验证码，凭证只存本机"));
        card.addView(guestStep("2", "选门", "挑一扇要控制的门，设为默认开门"));
        card.addView(guestStep("3", "开门", "App 内一键，或桌面小组件直接点"));

        TextView note = label("手机直连云端网关 · 不经过第三方服务器 · 无广告 SDK · 无后台常驻",
                Ui.T_CAPTION, C_MUTED, false);
        note.setPadding(0, dp(13), 0, 0);
        note.setLineSpacing(dp(2), 1f);
        card.addView(note);
        return card;
    }

    /** 说明卡里的一行：圆形序号 + 标题 + 一句说明。 */
    private View guestStep(String num, String title, String desc) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(11);
        row.setLayoutParams(rowLp);
        row.setGravity(Gravity.TOP);

        TextView n = label(num, Ui.T_CAPTION, C_NAVY, true);
        n.setGravity(Gravity.CENTER);
        n.setBackground(Ui.roundRect(this, C_BLUE_SOFT, Ui.R_PILL, 0, 0));
        row.addView(n, new LinearLayout.LayoutParams(dp(22), dp(22)));

        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.setPadding(dp(10), 0, 0, 0);
        txt.addView(label(title, Ui.T_BODY_S, C_INK, true));
        TextView d = label(desc, Ui.T_CAPTION, C_MUTED, false);
        d.setPadding(0, dp(2), 0, 0);
        txt.addView(d);
        row.addView(txt, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /** 开门卡：一屏内交代「开哪扇门 / 上次怎样 / 今天开了几次 / 怎么换门」。 */
    private LinearLayout buildDoorCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(18), dp(20), dp(16));
        // 面板：12dp 渐变（上浅下深）+ 1px 描边 + 6dp 柔和投影。
        // 之前刻意 elevation 0 + 纯色，远看就是一块贴纸；现在恢复一层光和一层影，
        // 但仍不用大圆角、高饱和渐变，保持门牌的克制。
        card.setBackground(Ui.panel(this, C_SURFACE_TOP, C_SURFACE_BOTTOM, C_EDGE, Ui.R_MD));
        card.setElevation(dp(6));

        TextView eyebrow = label("当前门 · CURRENT DOOR", Ui.T_CAPTION, C_ACCENT, true);
        eyebrow.setPadding(0, 0, 0, dp(2));
        card.addView(eyebrow);

        // 门形图示 + 门名 / 区域 + 在线胶囊
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        row1.addView(makeDoorGlyph());

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(13), 0, dp(4), 0);
        selectedDoorTv = label("尚未选择门", Ui.T_DISPLAY, C_INK, true);
        selectedDoorTv.setMaxLines(2);
        selectedDoorTv.setLineSpacing(0, 1.05f);
        info.addView(selectedDoorTv);

        // 状态细缝：全屏唯一的状态指示器，位置永远在门号正下方，只换颜色不换位置。
        doorSeam = Ui.seam(this, C_SEAM);
        LinearLayout.LayoutParams seamLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seamLp.topMargin = dp(12);
        info.addView(doorSeam, seamLp);

        doorStateTv = label("", Ui.T_BODY_S, C_SUB, false);
        doorStateTv.setTextSize(Ui.T_BODY_S);
        doorStateTv.setMaxLines(2);
        doorStateTv.setPadding(0, dp(9), 0, 0);
        info.addView(doorStateTv);
        row1.addView(info, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        doorTagTv = label("在线", Ui.T_CAPTION, C_GREEN, true);
        doorTagTv.setTextSize(Ui.T_CAPTION);
        onlinePillBg = new GradientDrawable();
        onlinePillBg.setColor(C_PILL_ON);
        onlinePillBg.setCornerRadius(dp(Ui.R_PILL));
        doorTagTv.setBackground(onlinePillBg);
        doorTagTv.setPadding(dp(9), dp(3), dp(9), dp(3));
        doorTagTv.setVisibility(View.GONE);
        row1.addView(doorTagTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(row1);

        // 「上次开门」摘要条：比翻记录快一眼
        LinearLayout lastRow = new LinearLayout(this);
        lastRow.setOrientation(LinearLayout.HORIZONTAL);
        lastRow.setGravity(Gravity.CENTER_VERTICAL);
        lastRow.setPadding(0, dp(10), 0, 0);
        // 不在门牌里再套一张卡片：面板内部只用一条发丝线分层。
        card.addView(divider(dp(14)));
        LinearLayout.LayoutParams lastLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        card.addView(lastRow, lastLp);

        lastRow.addView(label("上次开门", Ui.T_CAPTION, C_SUB, false));
        lastOpenTv = label("暂无记录", Ui.T_BODY_S, C_MUTED, true);
        lastOpenTv.setSingleLine(true);
        lastOpenTv.setEllipsize(TextUtils.TruncateAt.END);
        lastOpenTv.setPadding(dp(8), 0, 0, 0);
        lastRow.addView(lastOpenTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        lastMsTv = label("", Ui.T_CAPTION, C_GREEN, true);
        lastRow.addView(lastMsTv);

        // 三格指标：竖分隔线 + 等分，没有额外一层卡片边框
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.topMargin = dp(12);
        card.addView(metrics, mLp);
        statTodayTv = addMetric(metrics, "今日开门");
        addMetricDivider(metrics);
        statRespTv = addMetric(metrics, "上次响应");
        addMetricDivider(metrics);
        statGwTv = addMetric(metrics, "网关直连");

        // 注意提示：原来贴在按钮下方、像免责声明；放进卡里位置更合理，也顺带填掉一段空白
        card.addView(divider(dp(9)));
        LinearLayout warn = new LinearLayout(this);
        warn.setOrientation(LinearLayout.HORIZONTAL);
        warn.setPadding(0, dp(8), 0, 0);
        TextView warnKey = label("注意", Ui.T_CAPTION, C_FAIL, true);
        warnKey.setTextSize(Ui.T_CAPTION);
        warn.addView(warnKey);
        TextView warnTv = label("成功响应仅表示平台已接受指令，请现场确认门是否打开。",
                10, C_MUTED, false);
        warnTv.setTextSize(Ui.T_CAPTION);
        warnTv.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams warnLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        warnLp.leftMargin = dp(7);
        warn.addView(warnTv, warnLp);
        card.addView(warn);

        // 卡底：门 ID / 会话写入时间 + 切换门
        card.addView(divider(dp(9)));
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, dp(7), 0, 0);
        doorMetaTv = label("", Ui.T_CAPTION, C_FAINT, false);
        doorMetaTv.setTextSize(Ui.T_CAPTION);
        doorMetaTv.setSingleLine(true);
        doorMetaTv.setEllipsize(TextUtils.TruncateAt.END);
        bottom.addView(doorMetaTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView widgetCfgTv = Ui.action(this, "组件设置", C_BLUE);
        widgetCfgTv.setTextSize(Ui.T_CAPTION);
        widgetCfgTv.setPadding(dp(10), dp(6), dp(6), dp(6));
        widgetCfgTv.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openWidgetConfig(); }
        });
        bottom.addView(widgetCfgTv);
        TextView switchTv = Ui.action(this, "切换门", C_BLUE);
        switchTv.setTextSize(Ui.T_BODY_S);
        switchTv.setPadding(dp(8), dp(6), 0, dp(6));
        switchTv.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDoorList(); }
        });
        bottom.addView(switchTv);
        card.addView(bottom);
        return card;
    }

    /** 打开小组件设置浮层：管理桌面上已放置组件的改名/换色/绑门。 */
    private void openWidgetConfig() {
        if (widgetCfgOpen) {
            AppLog.i(AppLog.UI, "忽略重复点击：小组件设置界面已打开");
            return;
        }
        widgetCfgOpen = true;
        AppLog.i(AppLog.UI, "打开小组件设置界面");
        Intent i = new Intent(this, WidgetConfigActivity.class);
        try {
            startActivityForResult(i, REQ_WIDGET_CFG);
        } catch (Exception e) {
            widgetCfgOpen = false;   // 起不来就复位，别让入口永久失效
            AppLog.w(AppLog.UI, "打开小组件设置失败：" + AppLog.stack(e));
        }
    }

    /** 一格指标：小标题 + 数值，装在独立的 chip 里，和面板形成第二层。 */
    private TextView addMetric(LinearLayout parent, String key) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);   // 独立 chip 内，标题与数值都居中
        col.setPadding(dp(10), dp(9), dp(10), dp(9));
        col.setBackground(Ui.chip(this, C_CHIP_TOP, C_CHIP_BOTTOM, C_CHIP_EDGE, Ui.R_MD));
        TextView k = label(key, Ui.T_CAPTION, C_MUTED, false);
        k.setGravity(Gravity.CENTER);
        col.addView(k);
        TextView v = label("—", Ui.T_TITLE, C_INK, true);
        v.setGravity(Gravity.CENTER);
        Ui.mono(v);                 // 数值用等宽表格数字，刷新时列宽不跳
        v.setPadding(0, dp(3), 0, 0);
        col.addView(v);
        parent.addView(col, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return v;
    }

    /** chip 之间只留间距，不用竖线——有了独立底，线就多余了。 */
    private void addMetricDivider(LinearLayout parent) {
        View gap = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(1));
        parent.addView(gap, lp);
    }

    /** 1px 分隔线，带顶部外边距（用来替代层层嵌套的卡片边框）。 */
    private View divider(int topMarginDp) {
        View d = new View(this);
        d.setBackgroundColor(C_HAIRLINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = dp(topMarginDp);
        d.setLayoutParams(lp);
        return d;
    }

    /** 最近开门记录卡：默认 3 行，点「展开」一次展开到 {@link #RECORDS_EXPANDED} 行。 */
    private LinearLayout buildRecordsCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_SURFACE);
        bg.setCornerRadius(dp(Ui.R_MD));
        bg.setStroke(dp(1), C_EDGE);
        card.setBackground(bg);
        card.setElevation(dp(1));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label("最近开门记录", Ui.T_BODY_S, C_INK, true);
        title.setTextSize(Ui.T_BODY);
        head.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        recordsMoreTv = Ui.action(this, "展开", C_BLUE);
        recordsMoreTv.setTextSize(Ui.T_BODY_S);
        recordsMoreTv.setPadding(dp(12), dp(6), 0, dp(6));
        recordsMoreTv.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                recordsLimit = recordsLimit > DEFAULT_RECORDS ? DEFAULT_RECORDS
                        : Math.min(OpenRecord.count(MainActivity.this), RECORDS_EXPANDED);
                if (recordsLimit < DEFAULT_RECORDS) recordsLimit = DEFAULT_RECORDS;
                renderRecords();
            }
        });
        head.addView(recordsMoreTv);
        card.addView(head);

        recordsBox = new LinearLayout(this);
        recordsBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(recordsBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    /** 重画记录行：默认 3 行，展开后最多 {@link #RECORDS_EXPANDED} 行；空状态给一句说明而不是留白。 */
    private void renderRecords() {
        if (recordsBox == null) return;
        recordsBox.removeAllViews();
        List<OpenRecord.Item> items = OpenRecord.recent(this, recordsLimit);
        if (items.isEmpty()) {
            TextView empty = label("还没有开门记录，打开一次门就会记在这里", Ui.T_BODY_S, C_MUTED, false);
            empty.setTextSize(Ui.T_BODY_S);
            empty.setPadding(0, dp(11), 0, dp(3));
            recordsBox.addView(empty);
            if (recordsMoreTv != null) recordsMoreTv.setVisibility(View.GONE);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            final OpenRecord.Item it = items.get(i);
            final boolean lastRow = i == items.size() - 1;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(7), 0, dp(7));

            View dot = new View(this);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(it.ok ? C_GREEN : C_RED);
            dot.setBackground(dotBg);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
            dotLp.rightMargin = dp(9);
            row.addView(dot, dotLp);

            TextView time = label(OpenRecord.relative(it.at), Ui.T_CAPTION, C_SUB, false);
            time.setSingleLine(true);
            row.addView(time, new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT));

            // 入口标签：区分「应用内按钮」与「桌面小部件」，旧记录没有该字段就不显示
            String src = OpenRecord.sourceLabel(it.from);
            String tail = src.length() > 0 ? " · " + src : "";
            String text;
            if (it.ok) {
                text = (it.door.length() > 0 ? "已开门 · " + it.door : "已开门") + tail;
            } else {
                text = (it.note.length() > 0 ? "失败 · " + it.note : "失败") + tail;
            }
            TextView result = label(text, Ui.T_BODY_S, it.ok ? C_INK : C_FAIL, false);
            result.setSingleLine(true);
            result.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams resultLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            resultLp.leftMargin = dp(4);
            row.addView(result, resultLp);

            TextView ms = label(it.ok ? OpenRecord.seconds(it.ms) + "s" : "—", Ui.T_CAPTION, C_MUTED, false);
            row.addView(ms);
            recordsBox.addView(row);
            if (!lastRow) recordsBox.addView(divider(0));
        }

        if (recordsMoreTv != null) {
            int total = OpenRecord.count(this);
            // 旧判断是 total > recordsLimit 就显示「全部 ▸」：记录多于 10 条时
            // 展开完仍是「全部 ▸」，永远看不到「收起 ▴」，而点了也只给 10 条（名不副实）。
            // 现在按「当前是否展开」决定文案，两个状态各对应一个动作。
            if (recordsLimit > DEFAULT_RECORDS) {
                recordsMoreTv.setText("收起");
                recordsMoreTv.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
                recordsMoreTv.setVisibility(View.VISIBLE);
            } else if (total > DEFAULT_RECORDS) {
                recordsMoreTv.setText("展开");
                recordsMoreTv.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, Ui.chevron(this, C_BLUE), null);
                recordsMoreTv.setVisibility(View.VISIBLE);
            } else {
                recordsMoreTv.setVisibility(View.GONE);
            }
        }
    }

    /** 刷新「上次开门 / 今日开门 / 上次响应 / 网关直连」+ 记录列表（全部本机数据）。 */
    private void refreshStats() {
        if (statTodayTv == null) return;
        setMetric(statTodayTv, String.valueOf(OpenRecord.todayCount(this)), "次");

        OpenRecord.Item last = OpenRecord.last(this);
        if (last != null && last.ok && last.ms > 0) {
            setMetric(statRespTv, OpenRecord.seconds(last.ms), "秒");
        } else {
            setMetric(statRespTv, "—", null);
        }

        boolean online = Net.online(this);
        statGwTv.setText(online ? "正常" : "离线");
        statGwTv.setTextColor(online ? C_GREEN : C_FAIL);

        if (lastOpenTv != null && lastMsTv != null) {
            if (last == null) {
                lastOpenTv.setText("暂无记录");
                lastOpenTv.setTextColor(C_MUTED);
                lastMsTv.setText("");
            } else {
                lastOpenTv.setText(OpenRecord.relative(last.at)
                        + " · " + (last.ok ? "成功" : "失败"));
                lastOpenTv.setTextColor(last.ok ? C_INK : C_FAIL);
                lastMsTv.setText(last.ok && last.ms > 0
                        ? OpenRecord.seconds(last.ms) + "s" : "");
                lastMsTv.setTextColor(last.ok ? C_GREEN : C_MUTED);
            }
        }
        renderRecords();
    }

    /** 数值 + 小号单位：单位用绝对字号缩到 11dp 并压低对比，主数值保持 15sp 粗体。 */
    private void setMetric(TextView tv, String value, String unit) {
        if (unit == null || unit.length() == 0) {
            tv.setText(value);
            return;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder(value).append(" ").append(unit);
        int start = sb.length() - unit.length();
        sb.setSpan(new AbsoluteSizeSpan(11, true), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new ForegroundColorSpan(C_SUB), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tv.setText(sb);
    }

    /** 底部版本行：一眼说明「不联网存数据、无广告 SDK」。 */
    private TextView makeVersionFooter() {
        String ver = "v1.0";
        try {
            ver = "v" + getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignore) {
            // 取不到版本号就用默认值，不影响界面
        }
        TextView t = label("网关直连 · " + ver + " · 无广告 · 无第三方 SDK",
                10, C_FAINT, false);
        t.setTextSize(Ui.T_CAPTION);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(7), 0, dp(2));
        return t;
    }

    /** 顶部「已开门」横幅：同色状态牌 + 自绘对勾 + 主副文案，不做渐变。 */
    private View makeOpenBanner() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_BANNER_1);
        bg.setCornerRadius(dp(Ui.R_MD));
        bg.setStroke(dp(1), C_BANNER_EDGE);
        bar.setBackground(bg);
        bar.setElevation(dp(4));

        TextView mark = new TextView(this);
        // 自绘对勾：不靠 ✓ 字形，读屏也只读一次「已开门」。
        mark.setCompoundDrawablesWithIntrinsicBounds(
                Ui.check(this, C_BANNER_2), null, null, null);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.WHITE);
        mark.setBackground(circle);
        bar.addView(mark, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setPadding(dp(12), 0, 0, 0);
        text.addView(label("已开门", Ui.T_TITLE, Color.WHITE, true));
        TextView sub = label("平台已接受指令 · 请现场确认门是否打开", Ui.T_BODY_S,
                C_BANNER_SUB, false);
        sub.setPadding(0, dp(2), 0, 0);
        text.addView(sub);
        bar.addView(text, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    /** 从屏幕最上方滑入，3.5 秒后自动收起；连续开门会重置计时。 */
    private void showOpenedBanner() {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (!uiAlive()) return;
                uiHandler.removeCallbacks(hideBannerTask);
                if (openBanner == null) return;
                openBanner.setVisibility(View.VISIBLE);
                openBanner.animate().cancel();
                // 关掉系统动画：直接摆到位，不做「先瞬移到屏幕外再瞬移回来」的垂帘动作。
                if (!Ui.motionOn(MainActivity.this)) {
                    openBanner.setAlpha(1f);
                    openBanner.setTranslationY(0f);
                } else {
                    openBanner.setAlpha(0f);
                    openBanner.setTranslationY(-dp(90));
                    openBanner.animate().alpha(1f).translationY(0f).setDuration(220).start();
                }
                uiHandler.postDelayed(hideBannerTask, 3500);
            }
        });
    }

    /** 点一下横幅可立即收起；自动收起也走这里。 */
    private void dismissOpenedBanner() {
        uiHandler.removeCallbacks(hideBannerTask);
        if (openBanner == null || openBanner.getVisibility() != View.VISIBLE) return;
        openBanner.animate().cancel();
        if (!Ui.motionOn(this)) {
            // 一步收起：不留 200ms 的空转，也避免「先瞬移到顶部」的闪烁。
            openBanner.setAlpha(0f);
            openBanner.setTranslationY(0f);
            openBanner.setVisibility(View.GONE);
            return;
        }
        openBanner.animate().alpha(0f).translationY(-dp(90)).setDuration(200)
                .withEndAction(new Runnable() {
                    @Override public void run() { openBanner.setVisibility(View.GONE); }
                }).start();
    }

    /**
     * 让红色「开门」按钮的中心落在窗口纵向 57% 处（单手拇指舒适弧内）。
     * 在 onPreDraw 里实测按钮与窗口位置，自校正顶部留白高度（加减量 = 目标 - 实测），
     * 因此不同屏幕尺寸、登录态切换、字体缩放都能对齐，而不是写死一个 dp 值。
     *
     * 关键约束：留白只能吃掉下方那段弹性空间（bottomSpacer），不能凭空撑高页面，
     * 否则记录卡会被挤出屏幕。所以上限取「窗口高度 30%」与「下方弹性空间实际高度」的较小值。
     */
    private void centerOpenButton() {
        if (centerSpacer == null || openBtn == null || centering) return;
        centering = true;
        centerSpacer.getViewTreeObserver().addOnPreDrawListener(
                new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                ViewTreeObserver obs = centerSpacer.getViewTreeObserver();
                if (obs.isAlive()) obs.removeOnPreDrawListener(this);
                centering = false;
                if (!firstFrameLogged) {
                    firstFrameLogged = true;
                    AppLog.i(AppLog.SYS, "启动到首帧耗时 "
                            + (System.currentTimeMillis() - createT0) + "ms"
                            + "（含界面构建 / 状态快照 / 布局测量）");
                }

                View decor = getWindow().getDecorView();
                if (decor.getHeight() <= 0) return true;
                expandOpenButtonHitArea();   // 布局完成后按按钮实际位置重设拇指热区
                int[] b = new int[2];
                openBtn.getLocationOnScreen(b);
                int[] r = new int[2];
                decor.getLocationOnScreen(r);
                int target = r[1] + (int) (decor.getHeight() * 0.57f);   // 目标：纵向 57%
                int delta = target - (b[1] + openBtn.getHeight() / 2);

                ViewGroup.LayoutParams lp = centerSpacer.getLayoutParams();
                boolean logged = Prefs.loggedIn(MainActivity.this);
                if (!logged) {
                    // 未登录时顶部是完整登录表单，强行下推会与表单重叠：保持自然排布，
                    // 只把可能残留的弹性留白清零（例如刚退出登录）。
                    if (lp.height != 0) {
                        lp.height = 0;
                        centerSpacer.setLayoutParams(lp);
                        centerOpenButton();
                    }
                    return true;
                }
                // 横屏 / 分屏：可用高度本来就紧张，留白只会把开门按钮和记录卡推出屏幕。
                // 直接归零让内容紧凑排布（整页已可滚动，宁可少一点「拇指弧」也不要把按钮藏起来）。
                boolean landscape = decor.getWidth() > decor.getHeight();
                int max = landscape ? 0 : (int) (decor.getHeight() * 0.30);
                if (!landscape && bottomSpacer != null && bottomSpacer.getHeight() > 0) {
                    // 下方还有多少空间可让：让多少都不会把记录卡挤出屏幕
                    max = Math.min(max, lp.height + bottomSpacer.getHeight());
                }
                int next = Math.max(0, Math.min(max, lp.height + delta));
                if (Math.abs(next - lp.height) > 2) {
                    lp.height = next;
                    centerSpacer.setLayoutParams(lp);
                    centerOpenButton();   // 布局变化后再校正一次，直到稳定
                }
                return true;
            }
        });
    }

    /** 打开悬浮门列表（用户主动点「门列表 ▸」）；选中结果由 onActivityResult() 带回主界面。 */
    private void openDoorList() { openDoorList(false); }

    private void openDoorList(boolean onboarding) {
        if (!Prefs.loggedIn(this)) {
            AppLog.w(AppLog.DOORS, "门列表入口前置校验失败：未登录或凭证已被标记超时");
            notifyUser("请先登录（或点「重试连接」），再点门列表选门");
            return;
        }
        if (doorListOpen) {
            AppLog.i(AppLog.DOORS, "忽略重复点击：门列表浮层已打开");
            return;
        }
        doorListOpen = true;
        doorListOnboarding = onboarding;
        AppLog.i(AppLog.DOORS, (onboarding ? "首次选门引导：自动" : "用户主动")
                + "打开悬浮门列表 | session=" + AppLog.fp(Prefs.session(this)));
        Intent i = new Intent(this, DoorListActivity.class);
        i.putExtra(DoorListActivity.EXTRA_ONBOARDING, onboarding);
        try {
            startActivityForResult(i, REQ_DOOR);
        } catch (Exception e) {
            doorListOpen = false;
            AppLog.w(AppLog.DOORS, "打开门列表失败：" + AppLog.stack(e));
            notifyUser("打开门列表失败，请稍后重试");
        }
    }

    /**
     * 首次使用（或还没确认过要控制的门）时，直接弹出悬浮门列表让用户选门。
     * 选完才回到主界面；已经选过门的账号冷启动不弹，直接进主界面。
     */
    private void maybeShowOnboarding() {
        if (onboardingShown) return;
        if (!Prefs.loggedIn(this)) return;   // 未登录 / 凭证超时：先走登录表单
        if (!Prefs.needsOnboarding(this)) return;
        onboardingShown = true;
        AppLog.i(AppLog.DOORS, "尚未确认要控制的门（did=" + Prefs.doorId(this)
                + " cid=" + Prefs.communityId(this) + "）→ 先进门列表选门");
        toast("首次使用：请先选择要控制的门");
        // 等主界面首帧画完再弹浮层：否则浮层背后是空白，视觉上像直接进了门列表页
        uiHandler.postDelayed(new Runnable() {
            @Override public void run() {
                if (!uiAlive()) return;
                openDoorList(true);
            }
        }, 260);
    }

    // ---------- 登录态切换 ----------

    /** 11 位、以 1 开头、全为数字（输入法只限制键盘，粘贴可以塞进任何字符）。 */
    private static boolean validPhone(String p) {
        // 规则收敛到 core.Verify：纯函数、可被 run-tests.py 覆盖
        return com.wb.qinlin.core.Verify.phone(p);
    }

    /** 短信验证码：4~8 位纯数字。放宽上下限是为了兼容上游日后改长度，不是放水。 */
    private static boolean validSmsCode(String c) {
        return com.wb.qinlin.core.Verify.smsCode(c);
    }

    /**
     * 手机号不合格时的提示：长度、首位、字符集分开说。
     * 旧实现一律提示「请输入 11 位手机号」，用户输满 11 位却以 2 开头时会觉得提示答非所问。
     */
    private static String phoneHint(String p) {
        String issue = com.wb.qinlin.core.Verify.phoneIssue(p);
        if (issue.startsWith("长度")) return "请输入 11 位手机号";
        if (issue.equals("首位非 1")) return "手机号格式不正确：需以 1 开头";
        return "手机号只能包含数字";
    }

    /** 返回字符串里数字字符的个数，用于「是否全为数字」判断。 */
    private static int digitsOnly(String s) {
        if (s == null) return 0;
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') n++;
        }
        return n;
    }

    private static String maskPhone(String p) {
        if (p == null || p.length() != 11) return p == null ? "" : p;
        return p.substring(0, 3) + "****" + p.substring(7);
    }

    /**
     * 按本机凭证切换界面：已登录 → 顶部常驻卡片（账号 / 小区名 / 退出按钮），隐藏登录表单；
     * 未登录或凭证失效 → 显示手机号 / 验证码 / 登录按钮。可在后台线程安全调用。
     */
    private void applyLoginState() {
        // onCreate / onResume 本来就在主线程：直接执行，省掉一次消息投递，
        // 让登录态卡片首帧就位；后台线程（凭证失效检查）仍走 runOnUiThread。
        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyLoginStateUi();
        } else {
            runOnUiThread(new Runnable() {
                @Override public void run() { applyLoginStateUi(); }
            });
        }
    }

    private void applyLoginStateUi() {
        boolean logged = Prefs.loggedIn(MainActivity.this);
        boolean expired = Prefs.sessionExpired(MainActivity.this);
        if (lastLoginState == null || lastLoginState.booleanValue() != logged) {
            AppLog.i(AppLog.LOGIN, "登录态 → " + (logged
                    ? "已登录，本机凭证 " + AppLog.fp(Prefs.session(MainActivity.this))
                    : expired ? "未登录（凭证被判超时，本机凭证仍保留，可点「重试连接」）" : "未登录"));
            lastLoginState = Boolean.valueOf(logged);
        }
        loginBox.setVisibility(logged ? View.GONE : View.VISIBLE);
        if (retryBtn != null) {
            retryBtn.setVisibility(!logged && expired ? View.VISIBLE : View.GONE);
        }
        brandBox.setVisibility(logged ? View.GONE : View.VISIBLE);
        if (guestCard != null) {
            guestCard.setVisibility(logged ? View.GONE : View.VISIBLE);
        }
        accountBox.setVisibility(logged ? View.VISIBLE : View.GONE);
        // 开门区（门卡片）必须跟着登录态走：退出登录后旧账号的门名、在线状态和
        // 红色开门按钮留在界面上，既是误导（点了也开不了），也泄露了上一个账号的信息。
        if (openArea != null) {
            openArea.setVisibility(logged ? View.VISIBLE : View.GONE);
        }
        // 主开门按钮同理：未登录时整屏最大的红色按钮没有意义，隐藏后登录表单更清爽
        if (openBtn != null) {
            openBtn.setVisibility(logged ? View.VISIBLE : View.GONE);
            // 同步撤掉扩展热区：GONE 之后旧矩形仍会被 TouchDelegate 命中
            if (!logged) clearOpenButtonHitArea();
        }
        // 记录卡只对已登录用户有意义：未登录时开门按钮都按不了，留着只是占位
        if (recordsCard != null) {
            recordsCard.setVisibility(logged ? View.VISIBLE : View.GONE);
        }
        if (versionFooter != null) {
            versionFooter.setVisibility(logged ? View.VISIBLE : View.GONE);
        }
        // 未登录也能配组件：登录表单里没有门卡，入口只能独立出来。
        // 只在「确实放过组件」时显示——没有组件时点进去只会看到空列表。
        if (widgetCfgLink != null) {
            boolean hasWidget = false;
            if (!logged) {
                try {
                    hasWidget = OpenWidget.listInstalled(MainActivity.this).size() > 0;
                } catch (Throwable t) {
                    AppLog.w(AppLog.UI, "统计桌面组件失败：" + t);
                }
            }
            widgetCfgLink.setVisibility(!logged && hasWidget ? View.VISIBLE : View.GONE);
        }
        if (logged) {
            // N1：checkLogin 的 data 就是会话剩余有效期（真机实测 7776000 秒 = 90 天，滑动过期）。
            // 放在账号行而不是门卡底行：语义上属于「登录态」，宽度也够，不会被省略号截掉。
            String ttlText = Prefs.sessionTtlText(MainActivity.this);
            boolean soon = Prefs.sessionTtlRemainSeconds(MainActivity.this) < 30L * 86400L;
            accountTv.setText("已登录 · " + maskPhone(Prefs.phone(MainActivity.this))
                    + (ttlText.length() == 0 ? ""
                        : soon ? " · 凭证仅剩 " + ttlText : " · 凭证 " + ttlText));
            String cname = Prefs.communityName(MainActivity.this);
            communityTv.setText(cname.length() > 0 ? cname : "读取中…");
            if (avatarTv != null) {
                avatarTv.setText(cname.length() > 0 ? cname.substring(0, 1) : "门");
            }
        }
        refreshStats();        // 记录 / 指标跟着登录态一起刷新（本机数据）
        centerOpenButton();   // 登录态切换会改变上方高度，重新校正按钮位置
    }

    /**
     * 按需探活：只在冷启动 / 回前台时检查一次凭证是否已被服务端作废，
     * 带 {@link SessionGuard} 的短节流防抖（5 分钟），避免反复切前后台时重复发请求。
     * 不做任何定时或后台唤醒——服务端按账号单会话，新登录会作废旧凭证，轮询挡不住。
     * 只有登录态真的发生变化（例如从「已超时」自动恢复）才刷新界面，避免无谓重排。
     */
    private void probeOnForegroundAsync() {
        final Context c = getApplicationContext();
        final boolean before = Prefs.loggedIn(c);
        new Thread(new Runnable() {
            @Override public void run() {
                SessionGuard.probeIfStale(c, false);
                final boolean after = Prefs.loggedIn(c);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!uiAlive()) return;
                        if (before != after) {
                            applyLoginState();
                            OpenWidget.refreshAll(MainActivity.this);
                            if (after) toast("登录状态已自动恢复，可以继续开门");
                        } else {
                            // 探活顺带带回了「会话剩余有效期」，登录态没变也要补刷一次顶部信息，
                            // 否则首帧渲染时 TTL 还没落盘，用户永远看不到「凭证 X 天」这行。
                            applyLoginState();
                        }
                    }
                });
            }
        }, "session-probe").start();
    }

    /** 「重试连接」：不重发短信，直接用本机保留的凭证再探活一次。 */
    private void retrySession() {
        final Context c = getApplicationContext();
        toast("正在重新检查登录状态…");
        new Thread(new Runnable() {
            @Override public void run() {
                // 三态结果：只有 EXPIRED 才是「凭证真的失效」；
                // 网络异常 / 网关给不出结论时不能吓唬用户去重新收短信。
                final int r = SessionGuard.probeNow(c);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!uiAlive()) return;
                        applyLoginState();
                        OpenWidget.refreshAll(MainActivity.this);
                        if (r == SessionGuard.OK) {
                            toast("登录状态已恢复，可以继续开门");
                        } else if (r == SessionGuard.NET_FAIL) {
                            toast("网络异常，暂时无法确认登录状态，请稍后重试");
                        } else if (r == SessionGuard.BIZ_REJECT) {
                            toast("探活接口暂时不可用，请稍后重试（凭证仍保留）");
                        } else if (r == SessionGuard.UNKNOWN) {
                            toast("正在检查登录状态，请稍候再试");
                        } else {
                            toast("服务端仍判定凭证失效（常见于官方 App 重新登录），请重新获取验证码登录");
                        }
                    }
                });
            }
        }, "session-retry").start();
    }

    /** 静默补齐小区名：只查 communityInfo，不改状态框、不自动滚动。 */
    private void loadCommunityName(final String token) {
        final String trace = AppLog.newTrace();
        AppLog.i(AppLog.DOORS, trace, "启动后静默补齐小区名 | session=" + AppLog.fp(token));
        new Thread(new Runnable() {
            @Override public void run() {
                AppLog.bind(trace);
                try {
                    List<QinlinApi.Community> cs = QinlinApi.communities(token);
                    Prefs.setCommMode(MainActivity.this, QinlinApi.PREFERRED_COMM_MODE);
                    StringBuilder names = new StringBuilder();
                    for (QinlinApi.Community c : cs) {
                        if (names.length() > 0) names.append("、");
                        names.append(c.name);
                    }
                    Prefs.setCommunityName(MainActivity.this,
                            names.length() > 0 ? names.toString() : "未读取到小区信息");
                    AppLog.ok(AppLog.DOORS, "小区名补齐成功：" + names);
                } catch (QinlinApi.ApiException e) {
                    if ("SESSION_EXPIRED".equals(e.code)) {
                        // 二次确认；即使确认超时也只标记过期、保留凭证
                        boolean dead = SessionGuard.expiredAfterRetry(MainActivity.this);
                        AppLog.w(AppLog.LOGIN, dead
                                ? "静默补小区名时确认凭证超时 → 已标记过期（凭证保留），切回登录表单"
                                : "静默补小区名时的 401 判定为误判，登录态保留");
                        applyLoginState();
                        return;
                    }
                    AppLog.e(AppLog.ERR, "小区名补齐失败 [" + e.code + "] " + e.getMessage());
                    Prefs.setCommunityName(MainActivity.this, "未读取到（进「门列表」重试）");
                } catch (Exception e) {
                    AppLog.e(AppLog.ERR, "小区名补齐异常 " + AppLog.stack(e));
                    Prefs.setCommunityName(MainActivity.this, "未读取到（进「门列表」重试）");
                } finally {
                    AppLog.unbind();
                }
                applyLoginState();
            }
        }).start();
    }

    /** 退出：清凭证与小区名，切回登录表单并预填手机号；门与设备标识保留。 */
    private void doLogout() {
        String before = AppLog.fp(Prefs.session(this));
        Prefs.clearSession(this);
        AppLog.w(AppLog.LOGIN, "退出登录：已清除凭证 " + before
                + " 与小区名（保留手机号 / openid / 默认门）");
        applyLoginState();
        codeEt.setText("");
        phoneEt.setText(Prefs.phone(this));
        toast("已退出登录，本机凭证已清除。下次开门需重新短信登录。");
    }

    // ---------- 交互 ----------

    private interface Work { void run() throws Exception; }

    /** 状态框现在是日志流：所有提示都作为一条分类日志写入（同时落盘 + logcat）。 */
    private void status(String s) { AppLog.i(AppLog.UI, s); }
    private void statusError(String s) { AppLog.e(AppLog.ERR, s); }
    private void statusOk(String s) { AppLog.ok(AppLog.UI, s); }

    /** 校验类提示走双通道：Toast + 警告级日志，保证反馈可见且可回溯。 */
    private void notifyUser(final String s) {
        AppLog.w(AppLog.UI, s);
        toast(s);
    }

    /** 界面内提示统一走应用内提示条：贴底、可被读屏读到、连发不丢。 */
    private void toast(final String s) { Ui.snack(this, s); }

    /**
     * 每次后台操作生成 traceId 并绑定线程：网络层的请求 / 响应 / 业务码 / 异常
     * 会自动带上同一个 id，一次开门的完整链路可一次筛出来。
     */
    private void async(final String busy, final Work work) {
        async(busy, AppLog.newTrace(), work);
    }

    private void async(final String busy, final String trace, final Work work) {
        AppLog.i(AppLog.UI, trace, busy);
        toast(busy);
        new Thread(new Runnable() {
            @Override public void run() {
                AppLog.bind(trace);
                try {
                    work.run();
                } catch (final QinlinApi.ApiException e) {
                    AppLog.e(AppLog.ERR, trace, "操作失败 [" + e.code + "] "
                            + e.getMessage() + " | " + AppLog.stack(e));
                    runOnUiThread(new Runnable() {
                        @Override public void run() { handleError(e, trace); }
                    });
                } catch (final Exception e) {
                    AppLog.e(AppLog.ERR, trace, "未捕获异常 " + AppLog.stack(e));
                    statusError("失败：" + e.getClass().getSimpleName() + " " + e.getMessage());
                    // 网络层超时 / 断网抛的是原始 IOException，不是 ApiException，
                    // 原先这个分支只写日志：用户对着「正在登录…」干等，既不知道失败也不会重试。
                    // 用按异常类型映射的短提示（不直接用 e.getMessage()：里面可能带含 sessionId 的 URL）。
                    toast(friendlyFailure(e));
                } finally {
                    AppLog.unbind();
                }
            }
        }).start();
    }

    private void handleError(QinlinApi.ApiException e, String trace) {
        if ("SESSION_EXPIRED".equals(e.code)) {
            // 二次确认要联网，必须放后台线程；结果再回主线程决定是否切登录表单。
            // 无论结论如何都不删 sessionId，避免一次误判就变成「被登出」。
            AppLog.w(AppLog.LOGIN, trace, "收到 401 → 后台二次确认是否真的登录超时…");
            new Thread(new Runnable() {
                @Override public void run() {
                    final boolean dead = SessionGuard.expiredAfterRetry(MainActivity.this);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (!uiAlive()) return;
                            if (dead) {
                                applyLoginState();
                                AppLog.w(AppLog.LOGIN, trace,
                                        "已确认登录超时 → 只标记过期、保留本机凭证；可点「重试连接」或重新短信登录");
                                toast("登录已失效：凭证已保留，可点「重试连接」或重新登录");
                            } else {
                                AppLog.w(AppLog.LOGIN, trace, "401 二次确认为网关误判，登录态保留");
                                toast("刚才是网关临时异常，登录状态仍有效，请重试");
                            }
                        }
                    });
                }
            }, "session-confirm").start();
        } else {
            AppLog.e(AppLog.ERR, trace, "请求失败 [" + e.code + "] " + e.getMessage());
            // 只弹错误码用户看不懂（QINLIN_REJECTED / SIGN_REJECTED 尤其如此）；
            // 把上游原因压成一行短提示，完整原文仍留在日志里。
            String msg = e.getMessage() == null ? "" : e.getMessage().trim();
            if (msg.length() > 60) msg = msg.substring(0, 60) + "…";
            toast(msg.length() > 0 ? msg : ("请求失败：" + e.code));
        }
    }

    /**
     * 把网络层原始异常压成一句用户能懂的短提示。
     * 映射规则统一放在 {@link Errors}（与门列表界面共用），避免两处文案漂移。
     */
    private static String friendlyFailure(Exception e) {
        return Errors.fromException(e);
    }

    private void doSendSms() {
        if (sendingSms) {
            AppLog.i(AppLog.LOGIN, "短信请求仍在途，忽略重复点击");
            toast("验证码请求已发出，请稍候…");
            return;
        }
        final String phone = phoneEt.getText().toString().trim();
        if (!validPhone(phone)) {
            AppLog.w(AppLog.LOGIN, "短信前置校验失败：手机号格式不合法（"
                    + com.wb.qinlin.core.Verify.phoneIssue(phone) + "）");
            notifyUser(phoneHint(phone));
            return;
        }
        if (!Net.online(this)) {          // 断网立刻提示，不等连接超时
            AppLog.w(AppLog.LOGIN, "请求短信被拦下：当前无网络（" + Net.describe(this) + "）");
            notifyUser("当前没有网络，请连接网络后重新获取验证码");
            return;
        }
        // 刻意不在这里写 Prefs.phone：手机号代表「当前登录账号」，只有登录成功才落盘。
        // 旧实现在请求短信时就覆盖手机号，导致 doLogin 里的换账号判断永远为 false（N1），
        // 登录失败还会留下「手机号已换、凭证还是旧账号」的半状态。
        sendingSms = true;
        if (smsBtn != null) smsBtn.setEnabled(false);
        AppLog.i(AppLog.LOGIN, "请求短信验证码 | 手机号=" + AppLog.maskPhone(phone)
                + " | 网络=" + Net.describe(this));
        async("正在请求短信验证码…", new Work() {
            @Override public void run() throws Exception {
                try {
                    QinlinApi.sendSms(phone);
                    AppLog.ok(AppLog.LOGIN, "短信请求已被接受，请查看验证码后点击「登录」");
                } finally {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            sendingSms = false;
                            if (smsBtn != null) smsBtn.setEnabled(true);
                        }
                    });
                }
            }
        });
    }

    private void doLogin() {
        if (loggingIn) {
            AppLog.i(AppLog.LOGIN, "登录仍在途，忽略重复点击");
            toast("正在登录，请稍候…");
            return;
        }
        final String phone = phoneEt.getText().toString().trim();
        final String code = codeEt.getText().toString().trim();
        if (!validPhone(phone)) {
            AppLog.w(AppLog.LOGIN, "登录前置校验失败：手机号格式不合法（"
                    + com.wb.qinlin.core.Verify.phoneIssue(phone) + "）");
            notifyUser(phoneHint(phone));
            return;
        }
        if (!validSmsCode(code)) {
            AppLog.w(AppLog.LOGIN, "登录前置校验失败：验证码格式不合法（长度 " + code.length()
                    + "，含非数字=" + (code.length() != digitsOnly(code)) + "）");
            notifyUser(code.length() == 0 ? "请输入验证码" : "验证码应为 4~8 位数字");
            return;
        }
        // 现在 phone 只在登录成功时写入，这里拿到的就是上一个账号，换账号判断才有效
        final String prevPhone = Prefs.phone(this);
        if (!Net.online(this)) {
            AppLog.w(AppLog.LOGIN, "登录被拦下：当前无网络（" + Net.describe(this) + "）");
            notifyUser("当前没有网络，请连接网络后重新登录");
            return;
        }
        loggingIn = true;
        if (loginBtn != null) loginBtn.setEnabled(false);
        AppLog.i(AppLog.LOGIN, "开始登录 | 手机号=" + AppLog.maskPhone(phone)
                + " | 验证码长度=" + code.length() + "（内容不记录）"
                + " | 网络=" + Net.describe(this));
        async("正在登录…", new Work() {
            @Override public void run() throws Exception {
                try {
                    // 保留完整登录响应：除 sessionId 外可能还有长效凭证 / 续期票据，
                    // 字段名已由 QinlinApi 记进日志，原文只落本机、不上传。
                    org.json.JSONObject data = QinlinApi.loginDetailed(phone, code);
                    // 上游可能下发 "sessionId": null —— optString 会返回字符串 "null"，
                    // 必须按「缺字段」处理，否则会把 "null" 当成真凭证落盘。
                    final String token = QinlinApi.str(data, "sessionId", "").trim();
                    if (token.length() == 0) {
                        throw new QinlinApi.ApiException("BAD_FORMAT", "登录响应缺少 sessionId");
                    }
                    // 换手机号 = 换账号：必须在写入新凭证之前判断，旧门选择不能沿用，
                    // 否则会沿用上一账号的 cid/did 去开别人的门。
                    final boolean switched = prevPhone.length() > 0 && !prevPhone.equals(phone);
                    // 手机号 + 新凭证同一次提交：不再出现「手机号已换、凭证还是旧账号」的半状态
                    Prefs.setLogin(MainActivity.this, phone, token);
                    Prefs.setLoginData(MainActivity.this, data.toString());
                    AppLog.ok(AppLog.LOGIN, "登录成功 | session=" + AppLog.fp(token)
                            + " | 登录时openid=" + AppLog.fp(Prefs.openid(MainActivity.this))
                            + " | 写入时间=" + AppLog.time(Prefs.sessionSavedAt(MainActivity.this)));
                    Prefs.setCommunityName(MainActivity.this, ""); // 重登时先清掉旧小区名
                    DoorCache.clear(MainActivity.this);            // 门列表缓存属于旧账号，一并清掉
                    AppLog.i(AppLog.LOGIN, "已清除旧小区名与门列表缓存，避免串号");
                    if (switched) {
                        Prefs.clearDoor(MainActivity.this);
                        AppLog.w(AppLog.LOGIN, "手机号变化（" + AppLog.maskPhone(prevPhone)
                                + " → " + AppLog.maskPhone(phone) + "）：已清除旧账号的门选择，重新引导选门");
                    }
                    applyLoginState();  // 立刻把界面切成「已登录」：账号卡片 + 退出按钮（内部自带主线程切换）
                    refreshDoorLabel(); // 同步刷新门卡片的「会话保存于」为新凭证写入时间（同样线程安全）
                    toast("登录成功，凭证已更新");
                    statusOk("登录成功：凭证已更新并保存在本机。");
                    loadCommunityName(token);   // 只补小区名，门列表交给悬浮二级界面
                    // 首次登录（本机还没确认过要控制的门）→ 直接弹出选门浮层，选完再回主界面。
                    // onboardingShown 的复位放进主线程投递，避免后台写 / 主线程读的可见性缝隙。
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            onboardingShown = false;
                            maybeShowOnboarding();
                        }
                    });
                } finally {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            loggingIn = false;
                            if (loginBtn != null) loginBtn.setEnabled(true);
                        }
                    });
                }
            }
        });
    }

    /**
     * 把本机保存的选择显示在主界面的门卡片；门列表本身在悬浮二级界面里。
     * 可在后台线程安全调用：登录回调（doLogin 的 async 后台线程）会直接调这里
     * 刷新「会话保存于」，与 applyLoginState() 一样按需切回主线程再碰 View。
     */
    private void refreshDoorLabel() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            refreshDoorLabelUi();
        } else {
            runOnUiThread(new Runnable() {
                @Override public void run() { refreshDoorLabelUi(); }
            });
        }
    }

    private void refreshDoorLabelUi() {
        int cid = Prefs.communityId(this);
        int did = Prefs.doorId(this);
        String name = Prefs.doorName(this);
        int p = name.indexOf("  [在线:");
        if (p > 0) name = name.substring(0, p); // 兼容旧版本已保存的名称
        boolean on = cid > 0 && did > 0;
        if (on) {
            // 门名独占一行做视觉主体：去掉「楼栋门 · 」这类前缀，副标题里再说是什么门
            int sep = name.indexOf(" · ");
            selectedDoorTv.setText(sep > 0 ? name.substring(sep + 3) : name);
            String kind = Prefs.doorKind(this);
            String online = Prefs.doorOnline(this);
            StringBuilder state = new StringBuilder(kind.length() > 0 ? kind : "");
            if (online.length() > 0) {
                String s = "online".equalsIgnoreCase(online) ? "在线" : online;
                if (state.length() > 0) state.append("  ·  ");
                state.append(s);
            }
            doorStateTv.setText(state.length() > 0 ? state.toString() : "已设为默认开门");
            doorStateTv.setTextColor(C_SUB);

            StringBuilder meta = new StringBuilder("门 ID ").append(did);
            long savedAt = Prefs.sessionSavedAt(this);
            if (savedAt > 0) {
                meta.append(" · 会话保存于 ").append(OpenRecord.relative(savedAt));
            }
            doorMetaTv.setText(on ? meta.toString() : "");

            // 在线胶囊：Unknown 时不硬说「离线」，只显示「在线」或原始值
            boolean isOnline = "online".equalsIgnoreCase(online) || online.length() == 0;
            doorTagTv.setText(isOnline ? "在线" : online);
            doorTagTv.setTextColor(isOnline ? C_SEAM : C_FAIL);
            if (onlinePillBg != null) {
                onlinePillBg.setColor((isOnline ? C_PILL_ON : C_PILL_OFF));
            }
            doorTagTv.setVisibility(View.VISIBLE);
            setSeam(isOnline ? C_SEAM : C_SEAM_OFF);
        } else {
            selectedDoorTv.setText("尚未选择门");
            doorStateTv.setText("点下方「切换门」选一扇，选中的门会显示在这里");
            doorStateTv.setTextColor(C_STEEL);
            doorMetaTv.setText("登录后可选择要控制的门");
            doorTagTv.setVisibility(View.GONE);
            setSeam(C_SEAM_OFF);
        }
        // 门形图示随选中态换色（刷新/重启后依旧一致）
        doorCardBg.setColor(on ? C_DOOR_BG : C_DOOR_BG_OFF);
        doorCardBg.setStroke(dp(1), C_EDGE);
        doorPlateBg.setStroke(dp(1), (on ? C_SEAM : C_HANDLE_OFF));
        doorHandleBg.setColor((on ? C_SEAM_BUSY : C_HANDLE_OFF));
        // 读屏用户看不到颜色变化，用一句描述把「能不能开」这件事说清楚
        if (doorGlyph != null) {
            String desc;
            if (!on) {
                desc = "门形图示：还没有选择门";
            } else {
                String online = Prefs.doorOnline(this);
                boolean isOnline = "online".equalsIgnoreCase(online) || online.length() == 0;
                desc = "门形图示：" + (isOnline ? "当前门在线，可以开门" : "当前门离线");
            }
            doorGlyph.setContentDescription(desc);
        }
    }

    private void doOpen() {
        final long clickAt = System.currentTimeMillis();
        // 单手大按钮容易连点：请求未结束前直接忽略后续点击，避免重复下发开门指令。
        if (opening) {
            AppLog.w(AppLog.OPEN, "忽略重复点击：上一次开门请求尚未结束（单手防连点）");
            return;
        }
        final String token = Prefs.session(this);
        final int cid = Prefs.communityId(this);
        final int did = Prefs.doorId(this);
        final String oid = Prefs.openid(this);
        final String savedFp = Prefs.sessionOpenidFp(this);
        final String trace = AppLog.newTrace();

        // 一次开门的完整现场：凭证 / 设备标识 / 门参数 / 凭证写入时间，全部脱敏
        AppLog.i(AppLog.OPEN, trace, "点击开门 | 参数快照 session=" + AppLog.fp(token)
                + " | openid=" + AppLog.fp(oid)
                + " | 登录时openid=" + (savedFp.length() > 0 ? savedFp : "未记录(旧数据)")
                + " | cid=" + cid + " did=" + did
                + " | 门=" + Prefs.doorName(this)
                + " | 凭证写入=" + AppLog.time(Prefs.sessionSavedAt(this)));

        if (token.length() == 0) {
            AppLog.w(AppLog.OPEN, trace, "前置校验失败：session 为空（界面显示已登录但本机无凭证）");
            notifyUser("请先登录");
            return;
        }
        if (cid <= 0 || did <= 0) {
            AppLog.w(AppLog.OPEN, trace, "前置校验失败：未选择门 cid=" + cid + " did=" + did);
            notifyUser("请先点「切换门」选一扇门");
            return;
        }
        if (savedFp.length() == 0) {
            AppLog.w(AppLog.OPEN, trace, "本机凭证缺少「登录时 openid」记录（旧版本数据），若被拒请重新登录");
        } else if (!savedFp.equals(AppLog.fp(oid))) {
            AppLog.w(AppLog.OPEN, trace, "⚠ 当前 openid 与登录时不一致，服务端很可能判定会话无效，建议重新登录后再开门");
        }
        // 断网时立刻回话：不开门总比让用户对着按钮干等 15 秒好。
        if (!Net.online(this)) {
            AppLog.w(AppLog.OPEN, trace, "前置校验失败：当前无网络（" + Net.describe(this) + "）");
            notifyUser("当前没有网络，无法开门。请检查网络后重试");
            return;
        }
        AppLog.i(AppLog.OPEN, trace, "网络就绪 → " + Net.describe(this) + "，开始下发开门指令");

        // 凭证仍在但被服务端标记超时：先探活一次，恢复就直接继续开门（防御性路径）。
        // 正常界面上按钮此时已随登录态隐藏，用户走的是「重试连接」；这里只是保证
        // 万一从别的入口（无障碍、误触残留）调到 doOpen 时行为仍然正确。
        if (!Prefs.loggedIn(this)) {
            autoRecoverThenOpen(trace, clickAt);
            return;
        }
        startOpen(trace, clickAt);
    }

    /**
     * 开门前自动恢复登录态（后台探活一次）：成功则接着真正下发开门指令，
     * 失败则回到「登录已超时」的既有提示。按钮全程锁定为「恢复登录…」，防止连点。
     */
    private void autoRecoverThenOpen(final String trace, final long clickAt) {
        AppLog.i(AppLog.OPEN, trace, "凭证被标记超时但本机仍保留 → 开门前自动探活恢复（与小部件一致）");
        opening = true;
        if (resetOpenBtnTask != null) uiHandler.removeCallbacks(resetOpenBtnTask);
        applyOpenButtonState(true, "恢复登录…");
        new Thread(new Runnable() {
            @Override public void run() {
                // 三态：只有 EXPIRED 才是真失效，弱网/网关无结论不能提示「去重新登录」
                final int r = SessionGuard.probeNow(MainActivity.this);
                final boolean ok = r == SessionGuard.OK;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!uiAlive()) return;
                        applyLoginState();                  // 恢复与否都同步一次登录态界面
                        OpenWidget.refreshAll(MainActivity.this);
                    }
                });
                if (ok) {
                    AppLog.ok(AppLog.LOGIN, trace, "开门前探活成功 → 凭证恢复，继续开门");
                    startOpen(trace, clickAt);              // startOpen 自带主线程切换，后台调用安全
                } else {
                    AppLog.w(AppLog.OPEN, trace, "开门前探活未恢复 [" + r
                            + "] → 保持登录表单；可点「重试连接」或重新短信登录");
                    finishOpen(false);
                    notifyUser(r == SessionGuard.EXPIRED
                            ? "登录已失效：凭证已保留，请点「重试连接」或重新登录"
                            : r == SessionGuard.NET_FAIL
                                ? "网络异常，暂时无法确认登录状态，请稍后重试"
                                : "正在检查登录状态，请稍后重试");
                }
            }
        }, "session-auto-retry").start();
    }

    /** 真正下发开门指令的入口：任意线程可调（自动恢复路径在后台线程接着调它）。 */
    private void startOpen(final String trace, final long clickAt) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            startOpenUi(trace, clickAt);
        } else {
            runOnUiThread(new Runnable() {
                @Override public void run() { startOpenUi(trace, clickAt); }
            });
        }
    }

    private void startOpenUi(final String trace, final long clickAt) {
        if (!uiAlive()) {
            opening = false;
            return;
        }
        // 校验全部通过后才锁按钮：前置校验失败（未登录 / 未选门）不会让按钮卡在禁用态。
        opening = true;
        if (resetOpenBtnTask != null) uiHandler.removeCallbacks(resetOpenBtnTask);
        applyOpenButtonState(true, "开门中…");
        AppLog.i(AppLog.OPEN, trace, "主按钮已切换为「开门中…」并禁用，防止单手连点重复开门");

        async("正在发送开门指令…", trace, new Work() {
            @Override public void run() throws Exception {
                boolean succeeded = false;
                String failNote = "未成功";
                try {
                    final String raw = QinlinApi.openDoor(Prefs.session(MainActivity.this),
                            Prefs.communityId(MainActivity.this), Prefs.doorId(MainActivity.this));
                    succeeded = true;
                    showOpenedBanner();   // 顶部样式化提示，不再用会被手指挡住的底部 Toast
                    AppLog.ok(AppLog.OPEN, "服务端原文（已脱敏）：" + raw);
                    statusOk("已开门 · 服务端接受指令，但成功响应不等于物理门已开；"
                            + "请现场确认，若门未开请保留官方 App / 实体钥匙兜底。");
                    AppLog.i(AppLog.OPEN, "开门端到端耗时 "
                            + (System.currentTimeMillis() - clickAt) + "ms"
                            + "（点击 → 服务端接受 → 界面反馈）");
                } catch (QinlinApi.ApiException e) {
                    failNote = e.code != null && e.code.length() > 0 ? e.code : "请求失败";
                    throw e;
                } finally {
                    // 两个入口共用同一个写入点：先落一条本机开门记录并同步桌面卡片，
                    // 再投递刷新，保证主线程读到的已经是刚落盘的记录。
                    int cost = (int) (System.currentTimeMillis() - clickAt);
                    OpenWidget.noteResult(MainActivity.this, succeeded,
                            succeeded ? "已开门" : failNote,
                            cost, OpenWidget.FROM_APP);
                    finishOpen(succeeded);   // 成功 / 失败都复位按钮，不留「开门中…」死状态
                    runOnUiThread(new Runnable() {
                        @Override public void run() { refreshStats(); }
                    });
                }
            }
        });
    }
}
