package com.macuguita.poppy_smp_tweaks.client.echo

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.FogRenderer
import net.minecraft.client.renderer.MultiBufferSource

/**
 * The Show the Lyrics mod draws its lyrics into the world, where the echolocation darkness covers them.
 * While that darkness is on, its normal draw is skipped and repeated here, after the shader.
 */
object ShowTheLyricsCompat {
	private val renderMethod by lazy {
		if (!FabricLoader.getInstance().isModLoaded("showthelyrics")) return@lazy null
		try {
			Class.forName("com.showthelyrics.render.Lyrics3DRenderer")
				.getMethod("render", WorldRenderContext::class.java)
		} catch (e: ReflectiveOperationException) {
			PoppySMPTweaks.LOGGER.warn("Unsupported Show the Lyrics version, wardens won't see lyrics", e)
			null
		}
	}

	private var drawingLate = false

	@JvmStatic
	fun shouldDefer(): Boolean = !drawingLate && EcholocationRenderer.hidesWorld && renderMethod != null

	fun renderLate(context: WorldRenderContext) {
		val method = renderMethod ?: return
		val buffers = Minecraft.getInstance().renderBuffers().bufferSource()
		val lateContext = object : WorldRenderContext by context {
			private val pose = PoseStack()
			override fun matrixStack() = pose
			override fun consumers(): MultiBufferSource = buffers
		}

		// The level's camera transform and fog are gone by now, so restore the former and drop the latter.
		val modelView = RenderSystem.getModelViewStack()
		modelView.pushMatrix()
		modelView.mul(context.positionMatrix())
		RenderSystem.applyModelViewMatrix()
		FogRenderer.setupNoFog()
		drawingLate = true
		try {
			method.invoke(null, lateContext)
			buffers.endBatch()
		} finally {
			drawingLate = false
			modelView.popMatrix()
			RenderSystem.applyModelViewMatrix()
		}
	}
}
