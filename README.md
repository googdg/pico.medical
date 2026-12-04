# 诊前 5 分钟 · 5 Minutes Before Consultation

> PICO Space Program 2026 · 空间化儿童就诊陪伴台
>
> **把翻页面，变成转个头。**

带孩子看病，最难的往往不是「看病」本身，而是候诊那几分钟：一手抱娃、一手刷手机，信息碎片满天飞，越看越焦虑。

《诊前 5 分钟》把手机里的就诊信息「搬」进真实空间——三块面板常驻在你周围，转头即切换，把该问医生的三句话先想好、把用药和生长记录随手归档、给孩子一个会呼吸的安抚角落。**解放双手，从容走进诊室。**

---

## ✨ 核心功能

### 三块空间面板（按方位常驻）

| 方位 | 面板 | 内容 |
| --- | --- | --- |
| 正前（0°） | 今日三问 | 就诊前要问医生的三个问题 |
| 左侧（-45°） | 生长与用药 | 身高体重生长曲线 + 用药记录 + 疫苗提醒 |
| 右侧（+45°） | 儿童安抚 | 空间音频 + Tripo 3D 安抚模型 |

### 两个核心交互

1. **头部朝向焦点（I1）**
   - 转头 25° 进入聚焦、35° 退出（滞回避免抖动）；
   - 激活面板放大到 1.05×，非激活缩至 0.95×，聚焦描边高亮。

2. **拖拽归档（I2）**
   - 「今日三问」的问题卡可向右拖拽到「已问」归档区；
   - 顶部「已问 0/3」实时计数。

### 一段空间音频

- 右侧「儿童安抚」面板激活时，轻柔安抚环境音 **1s 淡入**；转离后 **2s 淡出**；
- 基于 `ObjectAudioComponent` 的空间声源，声音从右前方向传来。

### 一个 Tripo 3D 安抚模型

- 由 Tripo AI 生成的 Q 版坐姿熊猫（GLB，PBR 材质），悬浮于右侧面板前，带轻微上下浮动动画，橙色围巾呼应主强调色。

---

## 🛠 技术栈

- **赛道**：PICO Spatial 空间应用创作 · Android Kotlin Compose
- **PICO Spatial SDK**：`com.pico.spatial:bom:6.3.4`
- **语言 / 构建**：Kotlin 2.1.20 · AGP 8.13.2 · Gradle 8.13
- **SDK**：compileSdk / minSdk / targetSdk = 35 · jvmTarget 11
- **UI**：PICO Spatial Compose（`SpatialView` / `AttachmentPanel` / `TransformComponent`）

## 📁 目录结构

```
app/
├── build.gradle.kts
├── src/main/
│   ├── assets/
│   │   ├── audio/comfort_ambient.wav   # 轻柔安抚环境音（程序化合成，15s 循环）
│   │   └── model/comfort_glb.glb       # Tripo 生成的 3D 熊猫（PBR）
│   ├── java/com/picospace/zhenqian5min/
│   │   ├── Main.kt                      # 入口：DefaultStage + PicoTheme
│   │   ├── content/HomeStage.kt         # 三面板布局 + 头部焦点 + 音频状态机 + 3D 模型
│   │   ├── model/Models.kt              # 数据模型
│   │   ├── data/SampleData.kt           # 本地虚构示例数据
│   │   ├── state/AppStateHolder.kt      # 状态管理（问题/音频/焦点）
│   │   ├── ui/theme/Theme.kt            # 配色与主题
│   │   ├── feature/questions/           # 今日三问（拖拽归档）
│   │   ├── feature/health/              # 生长与用药
│   │   ├── feature/comfort/             # 儿童安抚（光球 + 文案）
│   │   └── platform/                    # Activity + Application
│   └── res/
└── ...
```

## 🚀 构建与运行

```bash
# 环境变量
export JAVA_HOME=<JDK 21>
export ANDROID_HOME=<Android SDK>
export PICO_HOME=<PICO SDK 6.3>

# 构建
./gradlew assembleDebug

# 安装到 PICO 模拟器 / 真机
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.picospace.zhenqian5min/.platform.LaunchActivity
```

也可用 PICO CLI：`pico-cli doctor` 自检环境、`pico-cli project create` 创建骨架、`pico-cli emulator start` 启动模拟器。

## 🎨 设计规范（节选）

- 背景 `#F7F4EE` · 面板 `#FFFFFF` · 主文字 `#123C46`
- 强调 `#EE8A4D` · 焦点描边 `#6FA9AD` · 已问 `#8A999B` · 警示 `#B84A3A`
- 空间方位：正前 `(0°, 1.2m, 1.5m 高, 0.9×0.6m)`；左右 `(±45°, 0.9m, 1.35m 高, 0.7×0.5m)`

## 📸 界面

**应用主界面（今日三问）**

![应用主界面](./docs/screenshot-home.png)

**Tripo 3D 安抚熊猫**

![Tripo 3D 安抚熊猫](./docs/panda-preview.png)

## 📄 数据说明

全部为本地虚构示例数据，无后端、无登录、无真实诊断。仅用于产品演示。

## 📜 License

[MIT](./LICENSE)

---

*PICO Space Program 2026 · 参赛作品*
