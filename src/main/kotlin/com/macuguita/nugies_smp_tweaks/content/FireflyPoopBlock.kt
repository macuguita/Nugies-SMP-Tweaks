package com.macuguita.nugies_smp_tweaks.content

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.registry.ModItems
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

/** An invisible light source. Unlike vanilla's light block, survival players can break it (while holding another) and get it back. */
class FireflyPoopBlock(properties: Properties) : Block(properties) {

	override fun getRenderShape(state: BlockState): RenderShape = RenderShape.INVISIBLE

	/**
	 * Like vanilla's light block, it can only be targeted (and so punched) while holding one in the main hand.
	 * The shape is small so it doesn't get in the way much even then.
	 */
	override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
		if (context.isHoldingItem(ModItems.FIREFLY_POOP)) SHAPE else Shapes.empty()

	/** Only runs on the client: sparkle while the viewer holds the item, so placed ones can be found. */
	override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
		if (NugiesSMPTweaks.isClientHoldingItem(ModItems.FIREFLY_POOP)) {
			level.addParticle(ParticleTypes.END_ROD, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5, 0.0, 0.0, 0.0)
		}
	}

	private companion object {
		val SHAPE: VoxelShape = box(5.0, 5.0, 5.0, 11.0, 11.0, 11.0)
	}
}
