---
name: qinlin · 阳极氧化铝门牌
description: 夜间单手开门的极简 Android 工具：状态是一条固定的细缝，动作是唯一凸出的按压板。
colors:
  graphite: "#10161E"
  aluminium: "#1B2430"
  brushed-silver: "#E9EDF1"
  frost: "#F8FAFC"
  etch-light: "#F2F5F9"
  etch-dark: "#14202E"
  seam-ready: "#3ECF8E"
  seam-ready-light: "#126B3A"
  seam-idle: "#8494AA"
  seam-busy: "#D94A38"
  press-red: "#C8402F"
  press-red-light: "#C0392B"
  hairline-dark: "#3A4656"
  hairline-light: "#C7D0DA"
  link-dark: "#8FB8F0"
  link-light: "#1F5FBF"
typography:
  display:
    fontFamily: "Roboto, Noto Sans CJK SC, sans-serif"
    fontSize: "26sp"
    fontWeight: 700
  headline:
    fontFamily: "Roboto, Noto Sans CJK SC, sans-serif"
    fontSize: "22sp"
    fontWeight: 700
  title:
    fontFamily: "Roboto, Noto Sans CJK SC, sans-serif"
    fontSize: "17sp"
    fontWeight: 700
  body:
    fontFamily: "Roboto, Noto Sans CJK SC, sans-serif"
    fontSize: "14sp"
  caption:
    fontFamily: "Roboto, Noto Sans CJK SC, sans-serif"
    fontSize: "11sp"
  tabular:
    fontFamily: "monospace"
    fontSize: "17sp"
rounded:
  sm: "8dp"
  md: "12dp"
  press: "14dp"
  pill: "99dp"
spacing:
  xs: "2dp"
  sm: "6dp"
  md: "12dp"
  lg: "20dp"
components:
  press-button:
    backgroundColor: "{colors.press-red}"
    textColor: "{colors.etch-light}"
    rounded: "{rounded.press}"
    height: "96dp"
  panel:
    backgroundColor: "{colors.aluminium}"
    rounded: "{rounded.md}"
  status-seam:
    backgroundColor: "{colors.seam-ready}"
    height: "2dp"
---

# Design System: qinlin · 釉面铝门牌

## Overview

**Creative North Star: "会报状态的门牌"**

这是夜里在门口、单手、暗光下使用的一块私人门牌。石墨或拉丝银面板**带一层釉面光泽**——上下微渐变、顶部高光边、柔和投影，不再平贴成一张纸；门号蚀刻在面板上；状态不是徽章、不是胶囊、也不是飘在角落的提示，而是门号正下方一条发光的细缝——它永远在同一个位置，只换颜色。唯一的强立体感来自朱红按压板：比面板略圆、更亮、更高，伸手就知道按哪里。

> v2 修订：首版把「简约」执行成「平色 + elevation 0」，真机观感简陋。本次保留门牌内核与克制圆角，恢复层次机制并加入青绿强调色。下方「Flat-By-Default Rule」等首版纪律以本节为准。

系统拒绝两种默认：一是通用工具 App 的「白卡片 + 蓝主按钮」，二是把门牌做成复古道具。它借用门牌的材料感与编号纪律，但导航、控件、对话框全部保持 Android 原生习惯。深色不是浅色的反色：夜间是这个世界的主场，有独立的石墨底、发丝高光和提亮的绿缝。

**Key Characteristics:**
- 一处状态细缝，三态换色不移位
- 面板带釉面光泽：微渐变 + 发丝描边 + 柔和投影；不堆第二层卡片
- 一个朱红按压板，96–116dp，留在拇指弧内
- 系统字族六档；门号、有效期、时间用等宽表格数字
- 图形一律自绘，界面内不出现 Unicode 字形图标

## Colors

**The Three-State Seam Rule.** 状态色只有三个语义：就绪绿、未就绪灰、在途/失败朱红；它们只出现在细缝和同语义的文字上，绝不拿去做装饰。

### Primary
- **朱红按压板**（`#C8402F` 深色 / `#C0392B` 浅色）：唯一主操作的填充色，白字对比度分别 4.96:1 / 5.44:1。小面积、不扩散到卡片或标签。
- **就绪绿缝**（`#3ECF8E` 深色 / `#126B3A` 浅色）：在线、可开、成功；也用于成功横幅与状态点。

### Secondary
- **链接蓝**（`#8FB8F0` 深色 / `#1F5FBF` 浅色）：只用于「切换门」「组件设置」「日志」等进入下一级的文字，不做按钮底色。

### Neutral
- **石墨底 / 铝面板**（`#10161E` / `#1B2430`）：夜间双层表面，靠 1px 发丝边 `#3A4656` 分层，不靠阴影。
- **拉丝银底 / 冷白面板**（`#E9EDF1` / `#F8FAFC`）：日间同构表面，发丝边 `#C7D0DA`。
- **蚀刻字**（`#F2F5F9` / `#14202E`）：主文字；次级 `#A9B8CC` / `#44566E`，三级 `#96A6BC` / `#55677E`，均 ≥ 4.5:1。

## Typography

**Display / Body Font:** Roboto + Noto Sans CJK SC（系统字体，零三方依赖）
**Tabular Font:** 等宽系统字体，仅用于数字列

**The Six-Step Rule.** 只允许 11 / 12 / 14 / 17 / 22 / 26sp 六档，字号不从屏幕局部另起炉灶；中文字形跟随系统字体缩放，不做固定 px。

### Hierarchy
- **Display**（700, 26sp）：当前门号，面板内唯一最大字。
- **Headline**（700, 22sp）：小区名、登录页标题。
- **Title**（700, 17sp）：指标数值、横幅标题、区域标题。
- **Body**（400/700, 14sp）：按钮、输入、说明卡标题。
- **Caption**（400/700, 11sp）：时间戳、标签、链接、免责文字。
- **Tabular**（monospace, 17sp）：今日次数、上次响应、门 ID、有效期。

## Layout

页面左右 14dp、底部 20dp（手势条）；门卡内边距 20/18/20/16dp。面板内部顺序固定：门号 → 状态细缝 → 状态文字 → 发丝线 → 上次开门 → 三格指标 → 注意文案 → 操作链接。按钮由顶部弹性空间推到屏幕纵向约 57%，高度 96–116dp，下方是最近记录与日志入口。没有平板专用导航；系统 back 与键盘 insets 保持原生。

**The No-Nested-Card Rule.** 一层面板解决一组信息；面板内部用发丝线和留白分层，不再套第二张卡片。

## Elevation & Depth

**The Two-Layer Rule.** 深度由两层表达：面板（6dp 柔和投影 + 上下微渐变）与内嵌 chip（渐变底 + 描边）。页面底有极轻的径向环境光。成功横幅 4dp；按钮常态 10dp、按下收到 3dp。自绘阴影层一律不用（会让文字发虚），只用系统 elevation。

## Shapes

面板 12dp、按压板 14dp、小控件 8dp、胶囊 99dp——四档够用。所有卡片保留 1px 发丝描边。状态细缝是 2dp 横线 + 右端 2×8dp 刻口，像门缝里透出的光；横条小组件因空间不足改为同语义的竖刻线。

## Components

### Buttons
- **Shape:** 主按钮 14dp，次级按钮 12dp，均带系统涟漪。
- **Primary:** 朱红上下渐变（亮端 → 暗端）+ 白字 + 1px 高光边；两端白字均 ≥ 4.5:1；按下换深红、阴影收回，禁用转钢灰。
- **Secondary:** 冷灰 / 浅蓝底 + 深蓝字，1px 发丝边；不抢主按钮的红色。
- **Motion:** 按下 90ms 缩到 97%、抬起 120ms 回弹；系统「移除动画」开启时直接到位。

### Cards / Containers
- **Corner Style:** 12dp，1px 发丝边，elevation 0。
- **Background:** 深色 `#1B2430` / 浅色 `#F8FAFC`，与页面底差一个色阶。
- **Internal Padding:** 20dp 横向、18dp 顶部、16dp 底部。

### Status Seam（签名组件）
- 固定在门号正下方，3dp 横线 + 右端刻口，线下垫 9dp 同色光晕（28% 强度）；就绪青绿 / 未就绪灰 / 在途或失败朱红。
- 颜色变化必须伴随旁边的文字状态，读屏只读文字，不依赖颜色。

### Chips / Marks
- 在线胶囊用低饱和底 + 同语义字色；选中门用色块 + 自绘对勾；不用 Unicode 勾、点、箭头。

### Inputs
- 白 / 深灰输入框，系统焦点态；标签与输入框用 `labelFor` 关联，输入框带 `contentDescription`。

## Do's and Don'ts

### Do:
- **Do** 把状态变化先落在细缝上，再补文字说明；位置永远不变。
- **Do** 让朱红只出现在开门按压板和在途/失败状态；一屏只一个视觉重心。
- **Do** 用等宽字体排数字，刷新时列宽不跳。
- **Do** 让深色模式拥有独立色值，而不是把浅色值反相。

### Don't:
- **Don't** 在面板里再套卡片、加渐变、加装饰性阴影。
- **Don't** 用 `●` / `✓` / `▸` 等 Unicode 字符充当图标；一律自绘。
- **Don't** 用颜色单独表达「能不能开门」；读屏必须有对应文字。
- **Don't** 为新控件另造字号或圆角；从既有阶梯里选。
