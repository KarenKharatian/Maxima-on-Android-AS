<div align="center">

# 📐 Maxima on Android 5.50.0

### A fork of MoA by Yasuaki Honda, maintained and developed by Karen Kharatian.

<small>
Copyright (C) 2012-2019 <a href="https://github.com/YasuakiHonda">Yasuaki Honda</a><br>
Copyright (C) 2026 <a href="https://github.com/karen-kharatian">Karen Kharatian</a><br>
This fork is licensed under GPLv3 or later.
</small>


### A full-featured computer algebra system in your pocket.

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/target%20SDK-37-blue)
![Maxima](https://img.shields.io/badge/Maxima-5.50.0-orange)
![ECL](https://img.shields.io/badge/ECL-26.5.5-lightgrey)
![Gnuplot](https://img.shields.io/badge/Gnuplot-6.0.5-red)
![MathJax](https://img.shields.io/badge/MathJax-2.7.9-green)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

</div>

---

## ✨ Overview

**Maxima on Android** (MoA) brings the [Maxima](https://maxima.sourceforge.io/) computer algebra system to Android devices. The app runs Maxima, Gnuplot and QEPCAD B as native programs for `arm64-v8a` and `x86_64`, and displays the Maxima manual and MathJax-rendered output in web views.

The project was originally created by **Yasuaki Honda** and is now continued by a community of contributors.

## 📋 System Requirements

### Android Device (Runtime)
* **Operating System:** Android 6.0 (API level 23) or higher *(targets API level 37)*
* **CPU Architecture (ABI):** 64-bit devices only — `arm64-v8a` or `x86_64` *(32-bit `armeabi-v7a` and `x86` architectures are not supported)*
* **Memory Page Size:** Compatible with both **4 KB** and **16 KB** memory page sizes

### Development Environment (Build & Testing)
* **Build System:** Android Studio / Gradle **9.9.3** *(wrapper included)*, Android Gradle Plugin **9.5.3**
* **Android SDK:** Compile & Target SDK **37** *(Min SDK **23**)*
* **JDK:** Java **25** for the Gradle daemon *(configured in `gradle/gradle-daemon-jvm.properties`)*; Java **17** source/target compatibility
* **Native Binaries:** Prebuilt native bundle is downloaded automatically on first build from the GitHub Release configured in `native/prebuilt.properties`; **Docker** is only required if building native components locally (`native/docker-build.sh`)

#### Testing
```text
./gradlew testDebugUnitTest          JVM unit tests (app/src/test)
./gradlew lintDebug                  Android Lint; any error fails the build
./gradlew check                      both of the above
```

---

## 👥 Contributors

### 🛠️ [Karen Kharatian](https://github.com/karen-kharatian/Maxima-on-Android) — maintainer and developer of the fork

Modernization of the project's build system and code base:

**Responsive calculations**
- **Non-blocking UI:** Maxima and QEPCAD commands now run on a dedicated background worker (`ExecutorService`) instead of the main UI thread. This prevents UI freezes and ANR dialogs on long computations, while scrolling, zooming, Manual, About, Preferences and Graph stay accessible.
- **Background computation:** Calculations keep running even when the app is minimized, so you can switch to another app and come back to the finished result.
- **Progress & input state:** Added an indeterminate horizontal progress bar above the input field during active computations. While computing, the `Send button`, keyboard `Enter/Send actions`, output formula reuse (`%oN`) and the Maxima-dependent `Session` menu items (`Save`, `Restore`, `Playback`) are disabled. The input field stays editable, so you can prepare the next command or insert manual examples in advance.
- **Responsive Quit:** `Quit` now terminates active Maxima/QEPCAD child processes immediately, off the UI thread, so the app can be closed cleanly at any time, even mid-calculation. It now actually closes the app rather than just hiding it.

**Interface & theming**
- Added **Dark Mode** 🌙🌃: follow the system preference or choose a light or dark theme.
- A more modern look across the app: many interface improvements, missing menu bars added, unnecessary buttons removed.
- Fixed **pinch-to-zoom (two-finger zoom)** 🔍, which had two problems in the original app: once zoomed in, the page could not be zoomed back out; and after zooming, the app had to be restarted for text wrapping to work correctly. Now the zoom can be freely increased and decreased, and the page layout is reflowed immediately after zooming, so no restart is needed.
- Replaced the text `Enter` button with a circular messenger-style send icon button with theme-aware enabled/disabled states.
- Improved font size controls in Preferences with intuitive sliders, dedicated units (sp for input, px for MathJax output), and a live text preview.
- The `About` page has been completely rewritten. The outdated **jQuery Mobile** framework, previously used solely for styling it, has been removed.

**Maxima core**
- `MaximaCompletionList.xml` now includes 281 new elements, so autocompletion is consistent with the new core (**Maxima 5.50.0**).
- Changed the versioning scheme to `<Maxima version>-<app revision>` (e.g., 5.50.0-1) to clearly reflect the underlying Maxima core version alongside Android app updates.

**Privacy & security**
- Removed the **INTERNET** permission from the Android manifest. The app no longer requires any permissions. Previously it was needed to open web pages from links inside the app; now all links open in the device's default browser.

**Build system & code base**
- Added, updated and fixed numerous **Java**, **HTML** and **XML** files, tests, etc.
- Migrated the build scripts from **Groovy DSL to Kotlin DSL**, making further development more efficient: adding new modules, modern build logic and dependencies is now much easier.
- Dependency updates, including the move to **target SDK 37**.
- Release builds are now minified and resource-shrunk, with ProGuard rules.
- Removed unnecessary and obsolete files.

### 🔬 [Szabolcs Rozgonyi](https://github.com/rszabolcs/Maxima-on-Android-AS) — Native Build Instructions &amp; Toolchain Updates

Authored the comprehensive, reproducible native build instructions and Docker cross-compilation pipeline and scripts, documenting step by step how to compile all 64-bit native binaries with 16 KB page-size support from pinned upstream sources, and updated the components of MoA.

| Component | Old version | New version |
|-----------|:-----------:|:-----------:|
| Maxima    | 5.41.0      | **5.50.0**  |
| Lisp ECL  | 16.1.3      | **26.5.5**  |
| Gnuplot   | 5.2.4       | **6.0.5**   |
| MathJax   | 2.7.5       | **2.7.9**   |

#### Building

- The app runs Maxima 5.50.0 (ECL 26.5.5), gnuplot and QEPCAD B as native
  programs for arm64-v8a and x86_64, and shows the Maxima 5.50.0 manual and
  MathJax-rendered output in web views. None of these are committed: they are
  built from pinned upstream sources by the scripts in `native/` (see
  `native/README.md`) and published as a GitHub Release; the Gradle build
  downloads the release named in `native/prebuilt.properties`. To use a local
  build instead, run `native/docker-build.sh all` and build with
  `-Pmoa.nativeDir=native/out`.

### 🏛️ [Yasuaki Honda](https://github.com/YasuakiHonda/Maxima-on-Android-AS) — original author

Yasuaki Honda is the original author of Maxima on Android and developed it up to version **3.2.1**. He released the code under the **GNU GPL, version 2**.

---

#### 📜 Original Author's Notice

Source code distribution of Maxima on Android
written by Yasuaki Honda (yasuaki.honda@gmail.com)

Copyright 2012,2013,2014,2015,2016,2017,2018,2019 Yasuaki Honda, Chiba, Japan

#### License

Maxima on Android
Copyright 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019 Yasuaki Honda (yasuaki.honda@gmail.com)

    MaximaOnAndroid is a combination of many open source software.
    All such open source software are governed by their own license terms.
    They appear in other sections of this document.
    The following license is applicable to the Java and HTML source codes
    solely written by the author of MaximaOnAndroid.
    This file is part of MaximaOnAndroid.

    MaximaOnAndroid is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 2 of the License, or
    (at your option) any later version.

    MaximaOnAndroid is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with MaximaOnAndroid.  If not, see http://www.gnu.org/licenses/.
