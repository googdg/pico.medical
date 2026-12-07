# 诊前 5 分钟 · 5 Minutes Before Consultation

> PICO Space Program 2026 · 空间化儿童就诊陪伴台
>
> **把翻页面，变成转个头。**

带孩子看病，最难的往往不是「看病」本身，而是候诊那几分钟：一手抱娃、一手刷手机，信息碎片满天飞，越看越焦虑。

《诊前 5 分钟》把手机里的就诊信息「搬」进真实空间——三块磨砂玻璃面板常驻在你周围，转头即切换，把该问医生的三句话先想好、把用药和生长记录随手归档、给孩子一个会呼吸的安抚角落。**解放双手，从容走进诊室。**

---

## 🎬 演示视频（30 秒）

▶ [观看 30 秒完整演示](https://aka.doubaocdn.com/s/ulfUg3zqFK)

- 片段 1 · 候诊室三面板环绕推近：https://aka.doubaocdn.com/s/YAGhXHJi1u
- 片段 2 · 安抚光球呼吸回应：https://aka.doubaocdn.com/s/imNpb97VU4

---

## ✨ 核心体验

### 一个儿科候诊室空间

进入应用即置身于一间暖色的儿科候诊室：暖米色墙、木护墙板、卡通壁画与儿童座椅环绕四周，由天空球全景 + IBL 环境光 + Full 沉浸模式共同营造。告别冷灰的默认展厅，让产品气质从第一眼就「属于儿童」。

### 三块磨砂玻璃面板（按方位常驻）

| 方位 | 面板 | 内容 |
| --- | --- | --- |
| 正前（0°） | 今日三问 | 就诊前要问医生的三个问题 |
| 左侧（-45°） | 生长与用药 | 身高体重生长曲线 + 用药记录 + 疫苗提醒 |
| 右侧（+45°） | 儿童安抚 | 空间音频 + Tripo 3D 安抚模型 |

面板采用半透明磨砂玻璃外壳（暖白渐变 + 顶部高光 + 厚度边 + 外发光），左右面板各侧转 30° 环绕布列，并投射地面软阴影，与真实空间的悬浮感一致。

### 三个核心交互

1. **头部朝向焦点（I1）**
   - 转头 25° 进入聚焦、35° 退出（滞回避免抖动）；
   - 激活面板放大至 1.05× 并向前浮出 0.15m，非激活缩至 0.95×，聚焦描边高亮。

2. **拖拽归档（I2）**
   - 「今日三问」的问题卡可向右拖拽到「已问」归档区；
   - 顶部「已问 0/3」实时计数。

3. **可触碰的安抚光球（I3）**
   - 手靠近「儿童安抚」光球 35cm 内，光球放大至 1.2×、颜色转暖，并扩散出声波环回应；
   - 基于 `HandTrackingProvider` 手部追踪，无手部追踪时自动降级为呼吸态，不中断体验。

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
- **UI**：PICO Spatial Compose（`SpatialView` / `AttachmentPanel` / `TransformComponent` / `GroundShadowComponent`）
- **环境光照**：天空球全景 + IBL（`StageEnvironmentLightingComponent`）+ `pico.spatial.stage.style=3`（Full 沉浸）
- **手部追踪**：`com.pico.spatial.tracking.hand.HandTrackingProvider`

## 📁 目录结构

```
app/
├── build.gradle.kts
├── src/main/
│   ├── assets/
│   │   ├── audio/comfort_ambient.wav        # 轻柔安抚环境音（程序化合成，15s 循环）
│   │   ├── model/comfort_glb.glb            # Tripo 生成的 3D 熊猫（PBR）
│   │   ├── Skybox/SkySphere.usdz            # 官方天空球模型
│   │   ├── Skybox/clinic_panorama.png       # 儿科候诊室全景贴图
│   │   └── IBL/museum_day_ibl.exr           # 环境光 HDR
│   ├── java/com/picospace/zhenqian5min/
│   │   ├── Main.kt                          # 入口：DefaultStage + PicoTheme
│   │   ├── content/HomeStage.kt             # 三面板布局 + 焦点 + 音频状态机 + 光照 + 3D 模型
│   │   ├── content/SkySphereEntity.kt       # 天空球 + 全景贴图渲染
│   │   ├── model/Models.kt                  # 数据模型
│   │   ├── data/SampleData.kt               # 本地虚构示例数据
│   │   ├── state/AppStateHolder.kt          # 状态管理（问题/音频/焦点）
│   │   ├── ui/theme/Theme.kt                # 配色与主题（含面板厚度色）
│   │   ├── ui/components/PanelSurface.kt    # 磨砂玻璃面板外壳
│   │   ├── feature/questions/               # 今日三问（拖拽归档）
│   │   ├── feature/health/                  # 生长与用药
│   │   ├── feature/comfort/                 # 儿童安抚（光球回应态 + 文案）
│   │   └── platform/                        # Activity + Application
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

**📦 直接获取 APK**：构建产物位于 `app/build/outputs/apk/debug/app-debug.apk`（约 45MB）；也可从 [GitHub Releases](https://github.com/googdg/pico.medical/releases) 下载预编译包，无需本地构建即可安装体验。

## 🎨 设计规范（节选）

- 场景：儿科候诊室暖色环境（暖米色墙 `#EAD9C2` · 木护墙板 · 卡通壁画）
- 面板：半透明磨砂玻璃（暖白渐变 + 顶部高光 + 右下厚度边 + 外发光）
- 主文字 `#123C46` · 强调 `#EE8A4D` · 焦点描边 `#6FA9AD` · 已问 `#8A999B` · 警示 `#B84A3A`
- 功能域语义色：生长青绿 `#3E9B8E` · 用药暖橙 `#F08A4B` · 疫苗蓝 `#4A82B8` · 安抚柔粉 `#E8798F`
- 空间方位：正前 `(0°, 1.2m, 1.5m 高, 0.9×0.6m)`；左右 `(±45°, 0.9m, 1.35m 高, 0.7×0.5m)`，侧转 30°

## 📸 界面

**儿科候诊室空间 · 三块面板（正前「今日三问」）**

![儿科候诊室空间 · 三块面板](./docs/screenshot-home.png)

**生长与用药面板（生长曲线 / 用药 / 疫苗）**

![生长与用药面板](./docs/screenshot-growth.png)

**儿童安抚面板 · 可触碰光球 + Tripo 熊猫**

![儿童安抚面板](./docs/screenshot-comfort.png)

**Tripo 3D 安抚熊猫**

![Tripo 3D 安抚熊猫](./docs/panda-preview.png)

## 📄 数据说明

全部为本地虚构示例数据，无后端、无登录、无真实诊断。仅用于产品演示。

## 📜 License

[MIT](./LICENSE)

---

*PICO Space Program 2026 · 参赛作品*
