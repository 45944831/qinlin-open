---
version: 1
slug: "src-com-wb-qinlin-mainactivity-java"
primary_target: "src/com/wb/qinlin/MainActivity.java"
related_targets: ["src/com/wb/qinlin/DoorListActivity.java","src/com/wb/qinlin/LogActivity.java","src/com/wb/qinlin/WidgetConfigActivity.java"]
---

THESIS: 把开门 App 做成一块会报状态的阳极氧化铝门牌——门号蚀刻在牌面上，状态是一条固定的细缝，开门按钮是面板上唯一凸出的按压板。拒绝「一堆通用卡片 + 一个蓝色主按钮」的工具 App 默认脸，也拒绝把门牌做成复古道具。

OWN-WORLD: 深石墨底 #10161E、面板 #1B2430、发丝亮边 #3A4656、冷白蚀刻字 #F2F5F9、状态绿 #3ECF8E、动作朱红 #D94A38；浅色版本是拉丝银底与同一套语义色。只用系统字族的六档字号，门号 / 有效期 / 时间用等宽表格数字。形状语言：1px 发丝边、12dp 面板圆角、2px 状态细缝加右端刻口、按压板 14dp 圆角。导航与控件全部保持 Android 原生习惯。

STORY: 一瞄就知道是哪一扇门、在不在线、凭证还能撑多久；单手按唯一的大按钮，在途 / 成功 / 失败都在细缝与状态行就地反馈，不弹窗打断。

FIRST VIEWPORT: 顶栏 qinlin 与门列表入口；其下门牌卡（当前门标签、大号门号、状态细缝、在线与剩余天数）；中部两格指标（今日开门 / 上次时间）后留呼吸区；屏幕纵向约 57% 处整宽 96–116dp 朱红按压板；下方最近记录卡；底部日志入口与版本行。

FORM: 门牌 · 阳极氧化铝（我推导的 7 套候选中的第 5 套，随机分派选中）；seed: 05d4cb4de7092df3。签名交互：状态细缝在固定位置变位变色，按压板按下时做两帧 90ms 的淡入式回弹，系统关动画则直接到位。

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
