#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
资源静态一致性检查（零依赖，只需 Python）。

检查三类容易在改 UI 时静默坏掉的问题：
1. Java / XML 里引用的资源（R.drawable.xxx / @string/xxx）是否真的定义了；
2. values/ 与 values-night/ 的 color/style 键是否一一对应（深色模式漏定义）；
3. 四种小组件预览图是否齐全。

退出码：0 = 全部一致；1 = 有缺失。可单独跑，也被 run-tests.py 调用。
"""

import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "res"
SRC = ROOT / "src"

# 资源类型目录：系统内建资源（android.R）不需要本地定义
LOCAL_TYPES = {"drawable", "layout", "string", "color", "style", "xml", "dimen", "id"}


def collect_defined():
    """收集 res 下定义的所有资源 (type, name)。"""
    defined = set()
    for d in RES.iterdir():
        if not d.is_dir():
            continue
        folder = d.name.split("-")[0]   # values-night → values, drawable-xxhdpi → drawable
        for f in d.iterdir():
            if f.suffix == ".xml":
                # drawable/layout/xml 目录：文件名即资源名
                if folder in ("drawable", "layout", "xml"):
                    defined.add((folder, f.stem))
                # values* 目录：解析 <color name=> 等
                if folder == "values":
                    text = f.read_text(encoding="utf-8", errors="replace")
                    for m in re.finditer(r'<(color|string|style|dimen|bool|integer)\s+name="([^"]+)"', text):
                        kind = m.group(1)
                        if kind == "bool":
                            kind = "bool"
                        defined.add((kind, m.group(2)))
            elif folder == "drawable" and f.suffix.lower() in (".png", ".jpg", ".webp", ".9.png"):
                defined.add((folder, f.stem))
    return defined


def collect_references():
    """收集 Java / XML 中的资源引用。"""
    refs = []   # (type, name, source)
    for f in list(SRC.rglob("*.java")) + list(RES.rglob("*.xml")):
        text = f.read_text(encoding="utf-8", errors="replace")
        rel = f.relative_to(ROOT)
        # Java: R.drawable.xxx（排除 android.R / R.id 自动生成的 id）
        for m in re.finditer(r'(?<![\w.])R\.(\w+)\.(\w+)', text):
            t, n = m.group(1), m.group(2)
            if t in LOCAL_TYPES and t != "id":
                refs.append((t, n, str(rel)))
        # XML: @drawable/xxx / @string/xxx（排除 @android:drawable/xxx）
        for m in re.finditer(r'@(?!android:)(?:\+?)([a-z]+)/([A-Za-z_][\w]*)', text):
            t, n = m.group(1), m.group(2)
            if t in LOCAL_TYPES and t != "id":
                refs.append((t, n, str(rel)))
    return refs


def values_keys(subdir, tag):
    """读 values[-night]/ 下某类标签的 name 集合。"""
    out = set()
    d = RES / subdir
    if not d.exists():
        return out
    for f in d.glob("*.xml"):
        text = f.read_text(encoding="utf-8", errors="replace")
        for m in re.finditer(r'<%s\s+name="([^"]+)"' % tag, text):
            out.add(m.group(1))
    return out


def main():
    problems = []
    defined = collect_defined()
    refs = collect_references()

    # 1. 引用是否都有定义（R.id 由 @+id 生成，跳过）
    for t, n, src in refs:
        if (t, n) not in defined:
            problems.append("资源引用缺失: %s/%s （引用于 %s）" % (t, n, src))

    # 2. 浅色 / 深色键配对
    for tag in ("color", "style"):
        light = values_keys("values", tag)
        night = values_keys("values-night", tag)
        if not night:
            continue   # 该类型没有夜间定义则跳过（如 strings 不需要夜间）
        missing_in_night = light - night
        extra_in_night = night - light
        for name in sorted(missing_in_night):
            problems.append("深色模式缺 %s: %s（浅色有定义）" % (tag, name))
        for name in sorted(extra_in_night):
            problems.append("深色模式多 %s: %s（浅色无定义）" % (tag, name))

    # 3. 四种小组件预览图
    for name in ("widget_preview", "widget_preview_bar", "widget_preview_mini", "widget_preview_square"):
        if not any((RES / "drawable-xxhdpi").glob(name + ".png")):
            problems.append("缺小组件预览图: %s.png" % name)

    print("资源检查：定义 %d 项，引用 %d 处" % (len(defined), len(refs)))
    if problems:
        for p in problems:
            print("  FAIL " + p)
        print("资源一致性 FAIL %d 项" % len(problems))
        return 1
    print("资源一致性 PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
