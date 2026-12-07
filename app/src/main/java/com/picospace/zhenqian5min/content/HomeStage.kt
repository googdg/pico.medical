package com.picospace.zhenqian5min.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.GroundShadowComponent
import com.pico.spatial.core.ecs.ImageBasedLightSource
import com.pico.spatial.core.ecs.LoadType
import com.pico.spatial.core.ecs.ObjectAudioComponent
import com.pico.spatial.core.ecs.StageEnvironmentLightingComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.audio.AudioInterpolatorType
import com.pico.spatial.core.ecs.audio.AudioPlayerController
import com.pico.spatial.core.ecs.resource.AudioResource
import com.pico.spatial.core.ecs.resource.TextureCreateOption
import com.pico.spatial.core.ecs.resource.TextureEncoding
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Quat
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.hmd.HMDPose
import com.pico.spatial.tracking.hmd.HMDTrackingData
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.pico.spatial.tracking.hand.HandJoint
import com.pico.spatial.tracking.hand.HandTrackingData
import com.pico.spatial.tracking.hand.HandTrackingProvider
import com.pico.spatial.ui.foundation.content.SpatialView
import com.picospace.zhenqian5min.feature.comfort.ComfortPanelContent
import com.picospace.zhenqian5min.feature.health.HealthPanelContent
import com.picospace.zhenqian5min.feature.questions.QuestionsPanelContent
import com.picospace.zhenqian5min.model.AudioState
import com.picospace.zhenqian5min.model.PanelFocus
import com.picospace.zhenqian5min.state.AppStateHolder
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// 面板附件 id
private const val FRONT_ID = "panel_front"
private const val LEFT_ID = "panel_left"
private const val RIGHT_ID = "panel_right"

// v0.3 空间感：正前 1.2m，左右 ±45°、0.9m（明显距离差，环绕而非并排）
private val FRONT_POS = Vector3(0f, 1.5f, -1.2f)
private val LEFT_POS = Vector3(-0.636f, 1.35f, -0.636f)
private val RIGHT_POS = Vector3(0.636f, 1.35f, -0.636f)

// 左右面板略微朝向中心（侧转，制造「环绕你」而非「贴墙」）
private const val SIDE_YAW_DEG = 30f

// PRD §8.1 头部朝向滞回：25° 进入 / 35° 退出
private const val FOCUS_ENTER_DEG = 25f
private const val FOCUS_EXIT_DEG = 35f

// v0.3 激活 1.05× / 非激活 0.95×；激活向前浮出 15cm（体积感）
private const val FOCUSED_SCALE = 1.05f
private const val UNFOCUSED_SCALE = 0.95f
private const val FOCUS_FLOAT_FORWARD = 0.15f

// Tripo 3D 安抚模型（GLB，位于右侧安抚面板右下方，悬浮并轻微浮动）
private val COMFORT_MODEL_POS = Vector3(1.3f, 1.22f, -0.72f)
private const val COMFORT_MODEL_SCALE = 0.32f
private const val COMFORT_MODEL_ASSET = "asset://model/comfort_glb.glb"

// 3D 模型逐帧动画状态（非 Compose 状态，避免 update 中写入触发重组）
private class ComfortModelAnimator {
    var entity: Entity? = null
    var added = false
    var bobTime = 0f
}

// 面板焦点位姿逐帧插值（非 Compose 状态，避免 update 中写入触发重组）
private class PanelPoseAnimator {
    var scale = UNFOCUSED_SCALE
    var floatForward = 0f
}

@Composable
fun HomeStage() {
    val state = remember { AppStateHolder() }
    val questions by state.questions.collectAsState()
    val audioState by state.audioState.collectAsState()
    val focus by state.panelFocus.collectAsState()

    // 空间音频声源实体：挂在右侧安抚面板位置（不可见，只作声源）
    val audioEntity = remember {
        Entity().apply {
            components.set(ObjectAudioComponent(volume = 0f))
        }
    }
    var audioController by remember { mutableStateOf<AudioPlayerController?>(null) }

    // Tripo 3D 安抚模型加载（GLB；不存在时回退到面板内 SoftOrb 光球）
    val comfortAnimator = remember { ComfortModelAnimator() }
    val frontPose = remember { PanelPoseAnimator() }
    val leftPose = remember { PanelPoseAnimator() }
    val rightPose = remember { PanelPoseAnimator() }
    LaunchedEffect(Unit) {
        val entity =
            try {
                withContext(Dispatchers.IO) { Entity.load(COMFORT_MODEL_ASSET) }
            } catch (_: Exception) {
                null
            }
        comfortAnimator.entity = entity
    }

    // 加载音频资源并 prepareAudio（仅一次）
    LaunchedEffect(Unit) {
        val resource =
            withContext(Dispatchers.IO) {
                AudioResource.load(
                    "comfort_ambient",
                    "asset://audio/comfort_ambient.wav",
                    LoadType.FROM_ASSETS,
                )
            }
        if (resource.valid) {
            val controller = audioEntity.prepareAudio(resource)
            controller.setLoop(true)
            controller.setVolume(0f)
            audioController = controller
        }
    }

    // PRD §8.2 空间音频：右侧安抚激活 1s 淡入 / 转离 2s 淡出
    LaunchedEffect(focus) {
        when (focus) {
            PanelFocus.RIGHT -> {
                if (state.audioState.value != AudioState.PLAYING) {
                    state.setAudioState(AudioState.FADING_IN)
                    audioController?.let { ctrl ->
                        if (!ctrl.isPlaying()) {
                            ctrl.setVolume(0f)
                            ctrl.play()
                        }
                        ctrl.fade(1.0f, 1000, AudioInterpolatorType.CUBIC)
                    }
                    delay(1000)
                    state.setAudioState(AudioState.PLAYING)
                }
            }
            else -> {
                val current = state.audioState.value
                if (current == AudioState.PLAYING || current == AudioState.FADING_IN) {
                    state.setAudioState(AudioState.FADING_OUT)
                    audioController?.fade(0f, 2000, AudioInterpolatorType.CUBIC)
                    delay(2000)
                    audioController?.stop()
                    state.setAudioState(AudioState.STOPPED)
                }
            }
        }
    }

    val hmdProvider = remember { HMDTrackingProvider() }
    val hmdData by hmdProvider.dataFlow.collectAsState(
        initial = HMDTrackingData(HMDPose(Vector3.ZERO, Quat.identity()), 0L)
    )
    DisposableEffect(hmdProvider) {
        hmdProvider.start()
        onDispose { hmdProvider.stop() }
    }

    // 手部追踪：手靠近安抚光球 → 触发回应态（第二记忆点）
    var comfortResponding by remember { mutableStateOf(false) }
    val handProvider = remember { HandTrackingProvider() }
    val handData by handProvider.dataFlow.collectAsState(
        initial = HandTrackingData(null, null, 0L)
    )
    DisposableEffect(handProvider) {
        handProvider.start()
        onDispose { handProvider.stop() }
    }

    // 儿科候诊室暖色环境：天空球背景 + IBL 环境光照
    val skySphereEntity = remember { SkySphereEntity() }
    val skyTexture =
        remember {
            TextureResource.load(
                "Skybox/clinic_panorama.png",
                option = TextureCreateOption().apply { textureEncoding = TextureEncoding.LINEAR },
            )
        }
    val iblTexture =
        remember {
            TextureResource.load(
                "IBL/museum_day_ibl.exr",
                option = TextureCreateOption().apply { textureEncoding = TextureEncoding.LINEAR },
            )
        }
    DisposableEffect(skySphereEntity, skyTexture, iblTexture) {
        onDispose {
            skySphereEntity.destroy()
            skyTexture.close()
            iblTexture.close()
        }
    }

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        initial = { content, attachments ->
            // 天空球 + 环境光照（儿科候诊室暖色）
            skySphereEntity.setSkySphere(skyTexture)
            skySphereEntity.components.set(
                StageEnvironmentLightingComponent(
                    ImageBasedLightSource.Single(iblTexture),
                    0f,
                )
            )
            content.addEntity(skySphereEntity)

            setupPanel(attachments.entity(FRONT_ID), FRONT_POS, 0f)?.let(content::addEntity)
            setupPanel(attachments.entity(LEFT_ID), LEFT_POS, SIDE_YAW_DEG)?.let(content::addEntity)
            setupPanel(attachments.entity(RIGHT_ID), RIGHT_POS, -SIDE_YAW_DEG)?.let(content::addEntity)
            // 空间音频声源实体（右侧，无视觉）
            audioEntity.components[TransformComponent::class.java]?.setPosition(RIGHT_POS)
            content.addEntity(audioEntity)
        },
        update = { content, attachments ->
            val newFocus = computeFocus(hmdData.hmdPose, state.panelFocus.value)
            if (newFocus != state.panelFocus.value) {
                state.setPanelFocus(newFocus)
            }
            applyFocusPose(attachments.entity(FRONT_ID), newFocus == PanelFocus.FRONT, FRONT_POS, frontPose)
            applyFocusPose(attachments.entity(LEFT_ID), newFocus == PanelFocus.LEFT, LEFT_POS, leftPose)
            applyFocusPose(attachments.entity(RIGHT_ID), newFocus == PanelFocus.RIGHT, RIGHT_POS, rightPose)

            // 手部接近安抚光球/模型 → 回应态
            val near = isHandNear(handData, COMFORT_MODEL_POS, 0.35f)
            if (near != comfortResponding) {
                comfortResponding = near
            }

            // Tripo 3D 安抚模型：加载完成后加入场景，之后做轻微上下浮动
            val model = comfortAnimator.entity
            if (model != null && !comfortAnimator.added) {
                model.components[TransformComponent::class.java]?.apply {
                    setPosition(COMFORT_MODEL_POS)
                    setScaleVector(
                        Vector3(COMFORT_MODEL_SCALE, COMFORT_MODEL_SCALE, COMFORT_MODEL_SCALE),
                    )
                    setQuaternion(Quat(Vector3(0f, 1f, 0f), faceOriginYaw(COMFORT_MODEL_POS)))
                }
                content.addEntity(model)
                comfortAnimator.added = true
            } else if (comfortAnimator.added) {
                comfortAnimator.bobTime += 0.016f
                val bob = sin(comfortAnimator.bobTime * 1.2f) * 0.02f
                model?.components?.get(TransformComponent::class.java)?.setPosition(
                    Vector3(COMFORT_MODEL_POS.x, COMFORT_MODEL_POS.y + bob, COMFORT_MODEL_POS.z),
                )
            }
        },
        attachments = {
            AttachmentPanel(FRONT_ID, size = IntSize(960, 640)) {
                QuestionsPanelContent(
                    questions = questions,
                    focused = focus == PanelFocus.FRONT,
                    onArchive = state::archiveQuestion,
                )
            }
            AttachmentPanel(LEFT_ID, size = IntSize(800, 570)) {
                HealthPanelContent(
                    growth = state.growth,
                    medications = state.medications,
                    vaccine = state.vaccine,
                    focused = focus == PanelFocus.LEFT,
                )
            }
            AttachmentPanel(RIGHT_ID, size = IntSize(800, 570)) {
                ComfortPanelContent(
                    audioState = audioState,
                    focused = focus == PanelFocus.RIGHT,
                    responding = comfortResponding,
                )
            }
        },
    )
}

/** 设置面板初始位姿：位置 + 侧转 + 地面阴影 */
private fun setupPanel(entity: Entity?, pos: Vector3, yawDeg: Float): Entity? {
    entity ?: return null
    val tc = entity.components[TransformComponent::class.java]
    tc?.setPosition(pos)
    if (yawDeg != 0f) {
        tc?.setQuaternion(Quat(Vector3(0f, 1f, 0f), Math.toRadians(yawDeg.toDouble()).toFloat()))
    }
    entity.components.set(GroundShadowComponent(true, false))
    return entity
}

/** 焦点位姿逐帧插值：缩放 + 向前浮出（平滑，避免跳变） */
private fun applyFocusPose(entity: Entity?, focused: Boolean, basePos: Vector3, anim: PanelPoseAnimator) {
    val tc = entity?.components?.get(TransformComponent::class.java) ?: return
    val targetScale = if (focused) FOCUSED_SCALE else UNFOCUSED_SCALE
    val targetFloat = if (focused) FOCUS_FLOAT_FORWARD else 0f
    anim.scale += (targetScale - anim.scale) * 0.12f
    anim.floatForward += (targetFloat - anim.floatForward) * 0.12f
    tc.setScaleVector(Vector3(anim.scale, anim.scale, anim.scale))
    tc.setPosition(Vector3(basePos.x, basePos.y, basePos.z + anim.floatForward))
}

private fun computeFocus(pose: HMDPose, current: PanelFocus): PanelFocus {
    val forward = pose.rotation.rotateVector(Vector3(0f, 0f, -1f)).normalize()
    val angles = mapOf(
        PanelFocus.FRONT to angleBetween(forward, pose.position, FRONT_POS),
        PanelFocus.LEFT to angleBetween(forward, pose.position, LEFT_POS),
        PanelFocus.RIGHT to angleBetween(forward, pose.position, RIGHT_POS),
    )
    val best = angles.minByOrNull { it.value } ?: return PanelFocus.NONE
    val threshold = if (best.key == current) FOCUS_EXIT_DEG else FOCUS_ENTER_DEG
    return if (best.value <= threshold) best.key else PanelFocus.NONE
}

private fun angleBetween(forward: Vector3, origin: Vector3, target: Vector3): Float {
    val dx = target.x - origin.x
    val dy = target.y - origin.y
    val dz = target.z - origin.z
    val len = sqrt(dx * dx + dy * dy + dz * dz)
    if (len < 1e-4f) return 180f
    val dot = (forward.x * dx + forward.y * dy + forward.z * dz) / len
    return Math.toDegrees(acos(dot.coerceIn(-1f, 1f)).toDouble()).toFloat()
}

// 计算使模型（默认前向 -Z）绕 Y 轴旋转、面向原点（相机）的偏航角（弧度）
private fun faceOriginYaw(pos: Vector3): Float {
    val dx = -pos.x
    val dz = -pos.z
    val len = sqrt(dx * dx + dz * dz)
    if (len < 1e-4f) return 0f
    val nx = dx / len
    val nz = dz / len
    // Tripo 导出模型默认「脸」朝 +Z，绕 Y 轴使正面朝向原点（相机）
    return atan2(nx, nz)
}

/** 任一手腕是否进入目标点的阈值半径（手部接近检测） */
private fun isHandNear(data: HandTrackingData, target: Vector3, threshold: Float): Boolean {
    val left = data.left?.joint(HandJoint.Index.WRIST)?.position
    val right = data.right?.joint(HandJoint.Index.WRIST)?.position
    return wristWithin(left, target, threshold) || wristWithin(right, target, threshold)
}

private fun wristWithin(pos: Vector3?, target: Vector3, threshold: Float): Boolean {
    pos ?: return false
    val dx = pos.x - target.x
    val dy = pos.y - target.y
    val dz = pos.z - target.z
    return dx * dx + dy * dy + dz * dz < threshold * threshold
}
