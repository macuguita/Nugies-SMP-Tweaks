package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.data.ApoliDataTypes
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.HudRenderedVariableIntPowerType
import io.github.apace100.apoli.util.HudRender
import io.github.apace100.apoli.util.keybinding.KeyBindingReference
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.FluidTags
import net.minecraft.tags.TagKey
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockCollisions
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.Vec3

/**
 * Splatoon-inspired ground dive/swim power.
 * Tracks hold state, surface detection, an airborne ledge grace window, stamina, emerge lockout,
 * damage interrupt cooldown, emerge hops, and transient attribute modifiers in one place.
 */
class BurrowPowerType(
	override val key: KeyBindingReference,
	private val burrowableBlocks: TagKey<Block>,
	private val sculkBlocks: TagKey<Block>,
	private val maxStamina: Int,
	private val damageCooldown: Int,
	private val exhaustCooldown: Int,
	private val emergeLockoutDuration: Int,
	private val airGraceTicksMax: Int,
	private val scaleMultiplier: Double,
	private val groundSpeedBonus: Double,
	private val sculkSpeedBonus: Double,
	private val stepHeightBonus: Double,
	private val emergeHopMultiplier: Double,
	private val exhaustionPerTick: Float,
	hudRender: HudRender
) : HudRenderedVariableIntPowerType(hudRender, 0, maxStamina, maxStamina), HoldKeyPower {

	override var held: Boolean = false

	var burrowed: Boolean = false
		private set

	var onSculk: Boolean = false
		private set

	private var airGraceTicks: Int = 0
	private var jumpedOut: Boolean = false
	private var reenterDelay: Int = 0
	private var diveCooldown: Int = 0
	private var emergeLockout: Int = 0

	init {
		setTicking(true)
	}

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.BURROW

	override fun isActive(): Boolean = burrowed

	override fun shouldRender(): Boolean = burrowed || value < max

	fun isCombatLocked(): Boolean = burrowed || emergeLockout > 0

	override fun serverTick() {
		val entity = holder
		val prevBurrowed = burrowed
		val prevOnSculk = onSculk
		val prevCombatLocked = isCombatLocked()
		val prevValue = value

		if (reenterDelay > 0) reenterDelay--
		if (diveCooldown > 0) diveCooldown--
		if (emergeLockout > 0) emergeLockout--

		val nearSculk = isTouchingSculk(entity)
		val onBurrowable = isOnBurrowableGround(entity)

		if (jumpedOut && reenterDelay == 0 && (entity.onGround() || nearSculk)) {
			jumpedOut = false
		}

		val blocked = !entity.isAlive ||
			entity.isSpectator ||
			entity.isPassenger ||
			entity.isEyeInFluid(FluidTags.WATER) ||
			diveCooldown > 0 ||
			value <= 0

		if (burrowed) {
			when {
				!held || blocked -> exitBurrow(entity, playEffects = true)
				onBurrowable || nearSculk -> {
					airGraceTicks = 0
					onSculk = nearSculk
				}
				entity.onGround() -> {
					// Stepped onto a non-burrowable surface (e.g. wood planks or stone bricks).
					exitBurrow(entity, playEffects = true)
				}
				else -> {
					// Airborne after walking off a ledge without jumping: keep submerged briefly for 1-2 block drops.
					airGraceTicks++
					if (airGraceTicks > airGraceTicksMax) {
						exitBurrow(entity, playEffects = false)
					}
				}
			}
		} else if (held && !blocked && !jumpedOut && reenterDelay == 0 && (onBurrowable || nearSculk)) {
			enterBurrow(entity, nearSculk)
		}

		if (burrowed) {
			if (onSculk) {
				if (entity.tickCount % 2 == 0 && value < max) {
					increment()
				}
			} else {
				decrement()
				(entity as? Player)?.causeFoodExhaustion(exhaustionPerTick)
				if (value <= 0) {
					diveCooldown = maxOf(diveCooldown, exhaustCooldown)
					exitBurrow(entity, playEffects = true)
				}
			}
		} else if (value < max) {
			increment()
		}

		val stateChanged = prevBurrowed != burrowed || prevOnSculk != onSculk || prevCombatLocked != isCombatLocked()
		if (stateChanged) {
			syncAttributes(entity)
		}

		val valueChanged = prevValue != value
		val shouldSyncValue = valueChanged && (entity.tickCount % 2 == 0 || value == min || value == max)
		if (stateChanged || shouldSyncValue) {
			PowerHolderComponent.syncPower(entity, power)
		}
	}

	fun handleEmergeHop() {
		if (!burrowed) return
		val entity = holder
		jumpedOut = true
		reenterDelay = REENTER_DELAY_AFTER_JUMP
		exitBurrow(entity, playEffects = true, pitch = 1.4f)
		syncAttributes(entity)
		PowerHolderComponent.syncPower(entity, power)
	}

	fun onDisconnect() {
		clearState(resetStamina = false)
	}

	override fun onLost() {
		clearState(resetStamina = false)
	}

	override fun onRemoved() {
		clearState(resetStamina = false)
	}

	override fun onRespawn() {
		clearState(resetStamina = true)
	}

	override fun toTag(): Tag = CompoundTag().apply {
		putInt("stamina", value)
		putBoolean("burrowed", burrowed)
		putBoolean("on_sculk", onSculk)
		putInt("dive_cooldown", diveCooldown)
		putInt("emerge_lockout", emergeLockout)
	}

	override fun fromTag(tag: Tag) {
		if (tag !is CompoundTag) return
		if (tag.contains("stamina")) setValue(tag.getInt("stamina"))
		burrowed = tag.getBoolean("burrowed")
		onSculk = tag.getBoolean("on_sculk")
		diveCooldown = tag.getInt("dive_cooldown").coerceAtLeast(0)
		emergeLockout = tag.getInt("emerge_lockout").coerceAtLeast(0)
	}

	private fun clearState(resetStamina: Boolean) {
		held = false
		burrowed = false
		onSculk = false
		airGraceTicks = 0
		jumpedOut = false
		reenterDelay = 0
		diveCooldown = 0
		emergeLockout = 0
		if (resetStamina) setValue(max)
		if (isInitialized) {
			removeAttributes(holder)
		}
	}

	private fun enterBurrow(entity: LivingEntity, sculk: Boolean) {
		burrowed = true
		onSculk = sculk
		airGraceTicks = 0
		playSound(entity, SoundEvents.WARDEN_DIG, 0.6f, 1.6f)
		spawnPopParticles(entity, 12, 0.2)
	}

	private fun exitBurrow(entity: LivingEntity, playEffects: Boolean, pitch: Float = 1.3f) {
		burrowed = false
		onSculk = false
		airGraceTicks = 0
		emergeLockout = maxOf(emergeLockout, emergeLockoutDuration)
		if (playEffects) {
			playSound(entity, SoundEvents.WARDEN_EMERGE, 0.55f, pitch)
			spawnPopParticles(entity, 10, 0.3)
		}
	}

	private fun isTouchingSculk(entity: Entity): Boolean {
		val box = entity.boundingBox.inflate(0.2, 0.3, 0.2)
		val level = entity.level()
		for (pos in BlockPos.betweenClosed(
			Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
			Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ)
		)) {
			if (level.getBlockState(pos).`is`(sculkBlocks)) return true
		}
		return false
	}

	private fun isOnBurrowableGround(entity: Entity): Boolean {
		if (!entity.onGround()) return false
		val level = entity.level()
		if (level.getBlockState(entity.onPos).`is`(burrowableBlocks)) return true
		val checkBox = entity.boundingBox.move(0.0, -0.15, 0.0)
		val collisions = BlockCollisions(level, entity, checkBox, false) { pos, _ -> pos }
		while (collisions.hasNext()) {
			if (level.getBlockState(collisions.next()).`is`(burrowableBlocks)) return true
		}
		return false
	}

	private fun syncAttributes(entity: LivingEntity) {
		setModifier(entity, Attributes.SCALE, SCALE_MODIFIER_ID, scaleMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, burrowed)
		setModifier(entity, Attributes.MOVEMENT_SPEED, GROUND_SPEED_MODIFIER_ID, groundSpeedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, burrowed)
		setModifier(entity, Attributes.MOVEMENT_SPEED, SCULK_SPEED_MODIFIER_ID, sculkSpeedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, burrowed && onSculk)
		setModifier(entity, Attributes.STEP_HEIGHT, STEP_HEIGHT_MODIFIER_ID, stepHeightBonus, AttributeModifier.Operation.ADD_VALUE, burrowed)
		setModifier(entity, Attributes.BLOCK_INTERACTION_RANGE, NO_BLOCK_INTERACT_MODIFIER_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, burrowed)
		setModifier(entity, Attributes.ENTITY_INTERACTION_RANGE, NO_MELEE_MODIFIER_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, isCombatLocked())
	}

	private fun removeAttributes(entity: LivingEntity) {
		entity.getAttribute(Attributes.SCALE)?.removeModifier(SCALE_MODIFIER_ID)
		entity.getAttribute(Attributes.MOVEMENT_SPEED)?.let {
			it.removeModifier(GROUND_SPEED_MODIFIER_ID)
			it.removeModifier(SCULK_SPEED_MODIFIER_ID)
		}
		entity.getAttribute(Attributes.STEP_HEIGHT)?.removeModifier(STEP_HEIGHT_MODIFIER_ID)
		entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE)?.removeModifier(NO_BLOCK_INTERACT_MODIFIER_ID)
		entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE)?.removeModifier(NO_MELEE_MODIFIER_ID)
	}

	private fun setModifier(
		entity: LivingEntity,
		attribute: Holder<Attribute>,
		id: ResourceLocation,
		amount: Double,
		operation: AttributeModifier.Operation,
		active: Boolean
	) {
		entity.getAttribute(attribute)?.let { instance ->
			if (active) {
				instance.addOrUpdateTransientModifier(AttributeModifier(id, amount, operation))
			} else {
				instance.removeModifier(id)
			}
		}
	}

	private fun playSound(entity: LivingEntity, sound: SoundEvent, volume: Float, pitch: Float) {
		entity.level().playSound(null, entity.x, entity.y, entity.z, sound, SoundSource.PLAYERS, volume, pitch)
	}

	private fun spawnPopParticles(entity: LivingEntity, count: Int, spreadY: Double) {
		val level = entity.level() as? ServerLevel ?: return
		level.sendParticles(ParticleTypes.SCULK_CHARGE_POP, entity.x, entity.y + 0.15, entity.z, count, 0.4, spreadY, 0.4, 0.04)
	}

	companion object {
		private const val DEFAULT_MAX_STAMINA = 160
		private const val DEFAULT_DAMAGE_COOLDOWN = 100
		private const val DEFAULT_EXHAUST_COOLDOWN = 40
		private const val DEFAULT_EMERGE_LOCKOUT = 10
		private const val DEFAULT_AIR_GRACE_TICKS = 8
		private const val DEFAULT_SCALE_MULTIPLIER = -0.72
		private const val DEFAULT_GROUND_SPEED_BONUS = 0.45
		private const val DEFAULT_SCULK_SPEED_BONUS = 0.35
		private const val DEFAULT_STEP_HEIGHT_BONUS = 0.5
		private const val DEFAULT_EMERGE_HOP_MULTIPLIER = 0.35
		private const val DEFAULT_EXHAUSTION_PER_TICK = 0.01f
		private const val REENTER_DELAY_AFTER_JUMP = 6

		private val SCALE_MODIFIER_ID = NugiesSMPTweaks.id("burrow_scale")
		private val GROUND_SPEED_MODIFIER_ID = NugiesSMPTweaks.id("burrow_ground_speed")
		private val SCULK_SPEED_MODIFIER_ID = NugiesSMPTweaks.id("burrow_sculk_speed")
		private val STEP_HEIGHT_MODIFIER_ID = NugiesSMPTweaks.id("burrow_step_height")
		private val NO_BLOCK_INTERACT_MODIFIER_ID = NugiesSMPTweaks.id("burrow_no_block_interact")
		private val NO_MELEE_MODIFIER_ID = NugiesSMPTweaks.id("burrow_no_melee")

		val DATA_FACTORY: TypedDataObjectFactory<BurrowPowerType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("key", ApoliDataTypes.BACKWARDS_COMPATIBLE_KEY, KeyBindingReference.NONE)
				.add("burrowable_blocks", SerializableDataTypes.BLOCK_TAG)
				.add("sculk_blocks", SerializableDataTypes.BLOCK_TAG)
				.add("max_stamina", SerializableDataTypes.POSITIVE_INT, DEFAULT_MAX_STAMINA)
				.add("damage_cooldown", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_DAMAGE_COOLDOWN)
				.add("exhaust_cooldown", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_EXHAUST_COOLDOWN)
				.add("emerge_lockout", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_EMERGE_LOCKOUT)
				.add("air_grace_ticks", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_AIR_GRACE_TICKS)
				.add("scale_multiplier", SerializableDataTypes.DOUBLE, DEFAULT_SCALE_MULTIPLIER)
				.add("ground_speed_bonus", SerializableDataTypes.DOUBLE, DEFAULT_GROUND_SPEED_BONUS)
				.add("sculk_speed_bonus", SerializableDataTypes.DOUBLE, DEFAULT_SCULK_SPEED_BONUS)
				.add("step_height_bonus", SerializableDataTypes.DOUBLE, DEFAULT_STEP_HEIGHT_BONUS)
				.add("emerge_hop_multiplier", SerializableDataTypes.DOUBLE, DEFAULT_EMERGE_HOP_MULTIPLIER)
				.add("exhaustion_per_tick", SerializableDataTypes.NON_NEGATIVE_FLOAT, DEFAULT_EXHAUSTION_PER_TICK)
				.add("hud_render", HudRender.DATA_TYPE, HudRender.DONT_RENDER),
			{ data ->
				BurrowPowerType(
					key = data.get("key"),
					burrowableBlocks = data.get("burrowable_blocks"),
					sculkBlocks = data.get("sculk_blocks"),
					maxStamina = data.get("max_stamina"),
					damageCooldown = data.get("damage_cooldown"),
					exhaustCooldown = data.get("exhaust_cooldown"),
					emergeLockoutDuration = data.get("emerge_lockout"),
					airGraceTicksMax = data.get("air_grace_ticks"),
					scaleMultiplier = data.get("scale_multiplier"),
					groundSpeedBonus = data.get("ground_speed_bonus"),
					sculkSpeedBonus = data.get("sculk_speed_bonus"),
					stepHeightBonus = data.get("step_height_bonus"),
					emergeHopMultiplier = data.get("emerge_hop_multiplier"),
					exhaustionPerTick = data.get("exhaustion_per_tick"),
					hudRender = data.get("hud_render")
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("key", powerType.key)
					.set("burrowable_blocks", powerType.burrowableBlocks)
					.set("sculk_blocks", powerType.sculkBlocks)
					.set("max_stamina", powerType.maxStamina)
					.set("damage_cooldown", powerType.damageCooldown)
					.set("exhaust_cooldown", powerType.exhaustCooldown)
					.set("emerge_lockout", powerType.emergeLockoutDuration)
					.set("air_grace_ticks", powerType.airGraceTicksMax)
					.set("scale_multiplier", powerType.scaleMultiplier)
					.set("ground_speed_bonus", powerType.groundSpeedBonus)
					.set("sculk_speed_bonus", powerType.sculkSpeedBonus)
					.set("step_height_bonus", powerType.stepHeightBonus)
					.set("emerge_hop_multiplier", powerType.emergeHopMultiplier)
					.set("exhaustion_per_tick", powerType.exhaustionPerTick)
					.set("hud_render", powerType.renderSettings)
			}
		)

		@JvmStatic
		fun onJump(entity: LivingEntity) {
			if (!entity.level().isClientSide) return
			val power = PowerHolderComponent.getPowerTypes(entity, BurrowPowerType::class.java)
				.firstOrNull { it.burrowed } ?: return
			val velocity = entity.deltaMovement
			entity.deltaMovement = Vec3(velocity.x, velocity.y * (1.0 + power.emergeHopMultiplier), velocity.z)
			power.burrowed = false
			power.onSculk = false
			power.airGraceTicks = 0
			power.jumpedOut = true
			power.reenterDelay = REENTER_DELAY_AFTER_JUMP
			NugiesSMPTweaks.onClientBurrowJump(power.power.id)
		}

		@JvmStatic
		fun onDamageTaken(entity: LivingEntity) {
			if (entity.level().isClientSide) return
			PowerHolderComponent.getPowerTypes(entity, BurrowPowerType::class.java).forEach { power ->
				if (!power.burrowed) return@forEach
				power.diveCooldown = maxOf(power.diveCooldown, power.damageCooldown)
				power.exitBurrow(entity, playEffects = true)
				power.syncAttributes(entity)
				PowerHolderComponent.syncPower(entity, power.power)
			}
		}

		@JvmStatic
		fun isBurrowedOnSculk(entity: Entity): Boolean =
			PowerHolderComponent.hasPowerType(entity, BurrowPowerType::class.java) { it.burrowed && it.onSculk }

		@JvmStatic
		fun isCombatLocked(entity: Entity): Boolean =
			PowerHolderComponent.getPowerTypes(entity, BurrowPowerType::class.java, true).any { it.isCombatLocked() }
	}
}
