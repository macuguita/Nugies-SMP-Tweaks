package com.macuguita.poppy_smp_tweaks.client.echo

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks
import com.macuguita.poppy_smp_tweaks.client.mixin.LevelRendererAccessor
import com.macuguita.poppy_smp_tweaks.client.mixin.PostChainAccessor
import com.macuguita.poppy_smp_tweaks.networking.packet.s2c.EchoPulseS2CPacket
import com.macuguita.poppy_smp_tweaks.networking.packet.s2c.SniffS2CPacket
import com.macuguita.poppy_smp_tweaks.power.type.EcholocationPowerType
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.systems.RenderSystem
import io.github.apace100.apoli.component.PowerHolderComponent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.entity.Entity
import org.joml.Matrix4f

/**
 * Visuals for "sight through sound":
 * darkness beyond a short radius, with expanding rings at every vibration the player hears,
 * plus a heat-cam silhouette overlay for heard and sniffed entities.
 */
object EcholocationRenderer {
	private const val MAX_RINGS = 8
	private const val RING_LIFE_MS = 1800f
	private const val HEAT_MS = 5000f
	private const val SNIFF_FADE_MS = 3000f
	private const val DIST_SCALE = 16.0

	private val CHAIN_ID = PoppySMPTweaks.id("shaders/post/echolocation.json")

	private class Ring(
		val x: Double,
		val y: Double,
		val z: Double,
		val strength: Float,
		val frequency: Int,
		val born: Long
	)

	private val rings = ArrayDeque<Ring>()

	/** entity id -> time (ms) it last made a sound we heard */
	private val heard = HashMap<Int, Long>()

	/** entity id -> expiry time (ms) for entities the player sniffed out */
	private val sniffed = HashMap<Int, Long>()

	/** Cached active echolocation power on the local player, refreshed each client tick. */
	private var activePower: EcholocationPowerType? = null

	/** True while the heat-cam is in use: echolocating, or showing sniffed entities. Updated every client tick. */
	@JvmStatic
	var active: Boolean = false
		private set

	/** True while the world is being darkened, so anything that must stay visible has to draw after the shader. */
	val hidesWorld: Boolean
		get() = activePower != null && !failed

	private var chain: PostChain? = null
	private var depthCopy: TextureTarget? = null
	private var chainWidth = 0
	private var chainHeight = 0
	private var failed = false

	fun register() {
		ClientTickEvents.END_CLIENT_TICK.register { mc ->
			val player = mc.player
			if (player == null) {
				clearState()
				return@register
			}
			activePower = PowerHolderComponent.getPowerTypes(player, EcholocationPowerType::class.java).firstOrNull()
			val now = Util.getMillis()
			if (activePower == null) heard.clear()
			heard.values.removeAll { now - it > HEAT_MS }
			sniffed.values.removeAll { it < now }
			// Sonar without echolocation (the whale) only needs the heat-cam while something is sniffed.
			active = activePower != null || sniffed.isNotEmpty()
		}
		ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> clearState() }
		WorldRenderEvents.END.register(::render)
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = PoppySMPTweaks.id("echolocation_shader")
			override fun onResourceManagerReload(resourceManager: ResourceManager) = reset()
		})
	}

	fun onEchoPulse(payload: EchoPulseS2CPacket, context: ClientPlayNetworking.Context) {
		context.client().execute {
			val now = Util.getMillis()
			rings.addLast(Ring(payload.x, payload.y, payload.z, payload.strength, payload.frequency, now))
			if (payload.entityId >= 0) heard[payload.entityId] = now
			while (rings.size > MAX_RINGS) rings.removeFirst()
		}
	}

	fun onSniff(payload: SniffS2CPacket, context: ClientPlayNetworking.Context) {
		context.client().execute {
			val expiry = Util.getMillis() + payload.duration * 50L
			for (id in payload.entityIds) sniffed[id] = expiry
		}
	}

	@JvmStatic
	fun isDetected(entity: Entity): Boolean =
		active && entity !== Minecraft.getInstance().player && (heard.containsKey(entity.id) || sniffed.containsKey(entity.id))

	/**
	 * ARGB used as the entity's outline colour. Red = heat (0..1), green = 255 if sniffed (different palette),
	 * blue = distance to the camera in 1/255ths of [DIST_SCALE] blocks (used to hide it inside normal sight).
	 * 0 if the entity isn't shown.
	 */
	@JvmStatic
	fun getHeatColor(entity: Entity): Int {
		if (!active) return 0
		val now = Util.getMillis()
		var heat = 0f
		var sniff = false

		heard[entity.id]?.let { heat = (1f - (now - it) / HEAT_MS).coerceIn(0f, 1f) }
		sniffed[entity.id]?.let { expiry ->
			val left = ((expiry - now) / SNIFF_FADE_MS).coerceIn(0f, 1f)
			if (left > 0f) {
				sniff = true
				heat = left
			}
		}
		// Must never return 0 for an entity that isDetected() flagged as glowing: vanilla would then fall back to
		// its white team colour, which the shader reads as "fully hot + sniffed" -> a one-frame flash.
		// Heat 0 renders as nothing, so fade out to that instead.
		if (!heard.containsKey(entity.id) && !sniffed.containsKey(entity.id)) return 0
		if (heat < 0f) heat = 0f
		// Vanilla's outline buffer doesn't write depth, so the distance is baked into the colour instead.
		val cam = Minecraft.getInstance().gameRenderer.mainCamera.position
		val dist = entity.boundingBox.center.distanceTo(cam)
		val r = (heat * 255).toInt().coerceIn(0, 255)
		val b = (dist / DIST_SCALE * 255).toInt().coerceIn(0, 255)
		return (0xFF shl 24) or (r shl 16) or ((if (sniff) 255 else 0) shl 8) or b
	}

	/** Called on resource reload so the shader gets recompiled. */
	fun reset() {
		chain?.close()
		chain = null
		depthCopy?.destroyBuffers()
		depthCopy = null
		failed = false
	}

	private fun clearState() {
		rings.clear()
		heard.clear()
		sniffed.clear()
		activePower = null
		active = false
	}

	private fun render(context: WorldRenderContext) {
		val mc = Minecraft.getInstance()
		val power = activePower
		if (power == null) rings.clear()
		if (failed || !active) return

		val now = Util.getMillis()
		rings.removeAll { now - it.born > RING_LIFE_MS }

		val target = mc.mainRenderTarget
		var chain = this.chain
		if (chain == null) {
			try {
				chain = PostChain(mc.textureManager, mc.resourceManager, target, CHAIN_ID)
			} catch (e: Exception) {
				failed = true
				PoppySMPTweaks.LOGGER.error("Failed to load echolocation shader", e)
				return
			}
			this.chain = chain
			chainWidth = 0
		}
		if (chainWidth != target.width || chainHeight != target.height) {
			chain.resize(target.width, target.height)
			chainWidth = target.width
			chainHeight = target.height
		}

		val nearStart = power?.nearStart ?: EcholocationPowerType.DEFAULT_NEAR_START
		val nearEnd = power?.nearEnd ?: EcholocationPowerType.DEFAULT_NEAR_END
		val ambient = power?.ambient ?: EcholocationPowerType.DEFAULT_AMBIENT
		val ringWidth = power?.ringWidth ?: EcholocationPowerType.DEFAULT_RING_WIDTH
		val ringMaxRadius = power?.ringMaxRadius ?: EcholocationPowerType.DEFAULT_RING_MAX_RADIUS
		val blurRadius = power?.blurRadius ?: EcholocationPowerType.DEFAULT_BLUR_RADIUS

		val camPos = context.camera().position
		val invProj = Matrix4f(context.projectionMatrix()).invert()
		val invView = Matrix4f(context.positionMatrix()).invert()

		for (pass in (chain as PostChainAccessor).`poppy$getPasses`()) {
			val fx = pass.effect
			if (pass.name != "poppy_echolocation") continue
			fx.setSampler("DepthSampler") { target.depthTextureId }
			val entityTarget = (mc.levelRenderer as LevelRendererAccessor).`poppy$getEntityTarget`()
			if (entityTarget != null) {
				fx.setSampler("EntitySampler") { entityTarget.colorTextureId }
			}
			fx.safeGetUniform("InvProjMat").set(invProj)
			fx.safeGetUniform("InvViewMat").set(invView)
			fx.safeGetUniform("Params").set(nearStart, nearEnd, ambient, ringWidth)
			// hide-silhouette start and end distance, darkness on/off
			if (power != null) fx.safeGetUniform("Params3").set(nearStart, nearEnd, 1f, 0f)
			else fx.safeGetUniform("Params3").set(0f, 0.01f, 0f, 0f)
			fx.safeGetUniform("Params2").set(ringMaxRadius, if (heard.isEmpty() && sniffed.isEmpty()) 0f else 1f, blurRadius, 0f)
			for (i in 0 until MAX_RINGS) {
				val ring = rings.getOrNull(i)
				if (ring == null) {
					fx.safeGetUniform("Ring$i").set(0f, 0f, 0f, 2f)
					fx.safeGetUniform("RingInfo$i").set(0f, 1f, 0f, 0f)
				} else {
					val age = (now - ring.born) / RING_LIFE_MS
					fx.safeGetUniform("Ring$i").set(
						(ring.x - camPos.x).toFloat(),
						(ring.y - camPos.y).toFloat(),
						(ring.z - camPos.z).toFloat(),
						age
					)
					fx.safeGetUniform("RingInfo$i").set(ring.strength, ring.frequency.toFloat(), 0f, 0f)
				}
			}
		}

		// The chain's final blit clears the main depth buffer; keep it so late draws are still hidden by blocks.
		val depth = depthCopy ?: TextureTarget(target.width, target.height, true, Minecraft.ON_OSX).also { depthCopy = it }
		if (depth.width != target.width || depth.height != target.height) {
			depth.resize(target.width, target.height, Minecraft.ON_OSX)
		}
		depth.copyDepthFrom(target)

		RenderSystem.disableBlend()
		RenderSystem.disableDepthTest()
		RenderSystem.resetTextureMatrix()
		chain.process(context.tickCounter().getGameTimeDeltaPartialTick(false))
		target.copyDepthFrom(depth)
		target.bindWrite(true)
		RenderSystem.enableDepthTest()
		if (power != null) ShowTheLyricsCompat.renderLate(context)
	}
}
