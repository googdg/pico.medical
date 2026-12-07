package com.picospace.zhenqian5min.content

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MaterialTextureParameter
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Quat
import com.pico.spatial.core.math.Vector3

/**
 * 天空球：加载 PICO 官方 Sky Sphere 模型，并把全景环境贴图贴到球体内壁。
 * 配合 StageEnvironmentLightingComponent 提供沉浸式环境背景与 IBL 光照。
 */
class SkySphereEntity : Entity() {

    init {
        addChild(load("asset://Skybox/SkySphere.usdz"))
        components[TransformComponent::class.java]?.apply {
            setQuaternion(Quat(Vector3(0f, 1f, 0f), Math.PI.toFloat()))
        }
    }

    fun setSkySphere(skySphereTexture: TextureResource) {
        val material =
            UnlitMaterial.create().apply {
                setBaseColorTextureParameter(MaterialTextureParameter(skySphereTexture))
            }
        setSkySphereMaterial(material)
    }

    fun clearSkySphere() {
        setSkySphereMaterial(UnlitMaterial.create())
    }

    private fun setSkySphereMaterial(material: Material) {
        getChildren()[0]
            .getChildren()[0]
            .getChildren()[0]
            .getChildren()[0]
            .components[ModelComponent::class.java]
            ?.apply { materials[0] = material }
    }
}
