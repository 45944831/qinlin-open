#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
APK 产物验证：把 build-apk.py 结尾靠人工看的几行变成可断言的检查。

检查项：
1. 产物存在且大小在合理区间（过小 = 构建残缺；过大 = 混入了不该有的资源）
2. ZIP 结构完整，含 classes.dex / AndroidManifest.xml / resources.arsc
3. aapt2 读出的包名 / versionCode / versionName / minSdk / targetSdk 符合预期
4. versionCode 与 git 提交数一致、versionName 含当前短 commit
   （可用 QINLIN_VERSION_CODE / QINLIN_VERSION_NAME 覆盖，与 build-apk.py 同规则）
5. apksigner verify 通过，且 v2 / v3 签名为 true

零第三方依赖；JDK / build-tools 解析规则与 build-apk.py 一致。
退出码：0 = 全部通过；1 = 有检查失败；2 = 环境不完整。

用法：
    python tools/verify-apk.py
    python tools/verify-apk.py --apk path/to/app.apk
"""

import argparse
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_APK = ROOT / "qinlin-open.apk"

# 合理体积区间（字节）：本项目源码约 22 个类 + 少量资源，历史产物 9 万~24 万字节。
# 下限防「构建中途失败留下空壳」，上限防误把带 so / 大资源的包当成产物。
MIN_SIZE = 50 * 1024
MAX_SIZE = 2 * 1024 * 1024

EXPECTED_PACKAGE = "com.wb.qinlin"
EXPECTED_MIN_SDK = 26
EXPECTED_TARGET_SDK = 33

FALLBACK_VERSION_CODE = 2


def resolve_jdk():
    home = os.environ.get("JAVA_HOME")
    if home and Path(home).is_dir():
        return Path(home)
    which = shutil.which("java")
    if which:
        return Path(which).resolve().parent.parent
    legacy = Path(r"E:\Java\jdk-17")
    if legacy.is_dir():
        return legacy
    return None


def resolve_build_tools():
    env = os.environ.get("ANDROID_BUILD_TOOLS")
    if env:
        return Path(env)
    for key in ("ANDROID_SDK_ROOT", "ANDROID_HOME"):
        v = os.environ.get(key)
        if v and Path(v).is_dir():
            sdk = Path(v)
            pref = sdk / "build-tools" / "29.0.3"
            if pref.is_dir():
                return pref
            parent = sdk / "build-tools"
            if parent.is_dir():
                cands = sorted([d for d in parent.iterdir() if d.is_dir()], key=lambda d: d.name)
                if cands:
                    return cands[-1]
    legacy = Path(r"C:\Program Files (x86)\Android\android-sdk\build-tools\29.0.3")
    if legacy.is_dir():
        return legacy
    return None


def _bin(root, name):
    exe = root / "bin" / (name + ".exe")
    if exe.exists():
        return exe
    plain = root / "bin" / name
    return plain if plain.exists() else exe


def _tool(d, name):
    exe = d / (name + ".exe")
    if exe.exists():
        return exe
    plain = d / name
    return plain if plain.exists() else exe


def _decode(b):
    for enc in ("utf-8", "gbk", "cp936"):
        try:
            return b.decode(enc)
        except UnicodeDecodeError:
            continue
    return b.decode("utf-8", "replace")


def run(cmd):
    return subprocess.run([str(x) for x in cmd], cwd=str(ROOT), capture_output=True)


def git(*args):
    try:
        r = subprocess.run(["git"] + list(args), cwd=str(ROOT), capture_output=True)
        if r.returncode == 0:
            return _decode(r.stdout).strip()
    except Exception:
        pass
    return ""


def main():
    ap = argparse.ArgumentParser(description="APK 产物验证")
    ap.add_argument("--apk", default=str(DEFAULT_APK), help="APK 路径")
    args = ap.parse_args()
    apk = Path(args.apk)
    if not apk.is_absolute():
        apk = (ROOT / apk).resolve()

    failures = []

    # 1. 存在与大小
    if not apk.exists():
        print("FAIL 产物不存在：" + str(apk))
        return 1
    size = apk.stat().st_size
    if not (MIN_SIZE <= size <= MAX_SIZE):
        failures.append("产物大小 %d 字节不在合理区间 [%d, %d]"
                        % (size, MIN_SIZE, MAX_SIZE))
    print("大小：%d 字节" % size)

    # 2. ZIP 结构
    try:
        with zipfile.ZipFile(str(apk)) as z:
            bad = z.testzip()
            if bad is not None:
                failures.append("ZIP 损坏，首个坏条目：" + bad)
            names = set(z.namelist())
            for required in ("AndroidManifest.xml", "classes.dex", "resources.arsc"):
                if required not in names:
                    failures.append("APK 缺少条目：" + required)
            print("ZIP 结构：%d 条目，classes.dex 在" % len(names))
    except zipfile.BadZipFile as e:
        print("FAIL 不是合法 ZIP：" + str(e))
        return 1

    # 环境工具
    jdk = resolve_jdk()
    bt = resolve_build_tools()
    if jdk is None or bt is None:
        print("环境不完整：JDK 或 build-tools 未找到（JAVA_HOME / ANDROID_SDK_ROOT）")
        return 2
    java = _bin(jdk, "java")
    aapt2 = _tool(bt, "aapt2")
    apksigner = bt / "lib" / "apksigner.jar"
    if not aapt2.exists() or not apksigner.exists():
        print("环境不完整：aapt2 或 apksigner.jar 未找到：" + str(bt))
        return 2

    # 3. aapt2 badging
    r = run([aapt2, "dump", "badging", str(apk)])
    badging = _decode(r.stdout) + _decode(r.stderr)
    if r.returncode != 0:
        failures.append("aapt2 dump badging 失败：" + badging[:200].replace("\n", " "))
    else:
        first = badging.splitlines()[0] if badging else ""
        print("badging：" + first[:160])
        m = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'", first)
        if not m:
            failures.append("badging 未解析出包名/版本：" + first[:200])
        else:
            pkg, code, name = m.group(1), m.group(2), m.group(3)
            if pkg != EXPECTED_PACKAGE:
                failures.append("包名不符：%s（期望 %s）" % (pkg, EXPECTED_PACKAGE))
            # sdk 版本
            msdk = re.search(r"sdkVersion:'(\d+)'", badging)
            mtgt = re.search(r"targetSdkVersion:'(\d+)'", badging)
            if msdk and int(msdk.group(1)) != EXPECTED_MIN_SDK:
                failures.append("minSdk %s ≠ %d" % (msdk.group(1), EXPECTED_MIN_SDK))
            if mtgt and int(mtgt.group(1)) != EXPECTED_TARGET_SDK:
                failures.append("targetSdk %s ≠ %d" % (mtgt.group(1), EXPECTED_TARGET_SDK))

            # 4. 版本与 git 一致（允许环境变量覆盖）
            env_code = os.environ.get("QINLIN_VERSION_CODE", "").strip()
            env_name = os.environ.get("QINLIN_VERSION_NAME", "").strip()
            count = git("rev-list", "--count", "HEAD")
            sha = git("rev-parse", "--short", "HEAD")
            expect_code = int(env_code) if env_code.isdigit() else (int(count) if count else FALLBACK_VERSION_CODE)
            if int(code) != expect_code:
                failures.append("versionCode %s ≠ 期望 %d（git 提交数/环境变量）" % (code, expect_code))
            if not env_name and sha and sha not in name:
                failures.append("versionName '%s' 不含当前短 commit '%s'" % (name, sha))
            print("版本：versionCode=%s（期望 %d） versionName=%s" % (code, expect_code, name))

    # 5. 签名
    r = run([java, "-jar", str(apksigner), "verify", "--verbose", str(apk)])
    sig = _decode(r.stdout) + _decode(r.stderr)
    if r.returncode != 0:
        failures.append("apksigner verify 失败：" + sig[:300].replace("\n", " "))
    else:
        for scheme in ("v1", "v2", "v3"):
            m = re.search(r"Verified using %s scheme[^\n]*?: (true|false)" % scheme, sig)
            if scheme == "v2" and (not m or m.group(1) != "true"):
                failures.append("v2 签名未通过")
            if scheme == "v3" and (not m or m.group(1) != "true"):
                failures.append("v3 签名未通过")
        print("签名：v2/v3 通过")

    print()
    if failures:
        for f in failures:
            print("  FAIL " + f)
        print("APK 验证 FAIL %d 项" % len(failures))
        return 1
    print("APK 验证 PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
