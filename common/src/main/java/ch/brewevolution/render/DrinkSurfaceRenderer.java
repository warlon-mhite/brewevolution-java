package ch.brewevolution.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the moving surface of a drink set down on a table ({@link DrinkSurfaceModel}), on the
 * block's own texture, turned the way the block model is. It reads the world's clock and nothing
 * else: no tick, no packet, no state kept on the block entity.
 *
 * <p>Each drink starts the loop at a point of its own, taken from its position, so a row of mugs
 * does not bob in step. Past vanilla's block entity view distance (64 blocks) the moving parts are
 * not drawn; at that range they are smaller than a pixel.
 */
public final class DrinkSurfaceRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
	private final DrinkSurfaceModel model;
	/** The texture is the block's own: {@code <namespace>:textures/block/<path>.png}. */
	private final Map<Block, RenderType> renderTypes = new IdentityHashMap<>();

	public DrinkSurfaceRenderer(DrinkSurfaceModel model) {
		this.model = model;
	}

	@Override
	public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
			int light, int overlay) {
		Level level = blockEntity.getLevel();
		long time = level == null ? 0L : level.getGameTime();
		model.setupAnim(DrinkSurfaceAnimation.seconds(time + phase(blockEntity.getBlockPos().asLong()), partialTick));
		BlockState state = blockEntity.getBlockState();
		RenderType renderType = renderTypes.computeIfAbsent(state.getBlock(), block -> RenderType.entityCutout(
				BuiltInRegistries.BLOCK.getKey(block).withPath(path -> "textures/block/" + path + ".png")));
		// As the blockstate turns the block model: north as modelled, then a quarter turn clockwise per step.
		Direction facing = state.getOptionalValue(HorizontalDirectionalBlock.FACING).orElse(Direction.NORTH);

		poseStack.pushPose();
		poseStack.translate(0.5f, 0f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(-(facing.toYRot() + 180f)));
		poseStack.translate(-0.5f, 0f, -0.5f);
		// The model parts are built upside down and mirrored on x, as entity models are.
		poseStack.scale(-1f, -1f, 1f);
		model.render(poseStack, buffers.getBuffer(renderType), light, overlay);
		poseStack.popPose();
	}

	/** Where in the loop this position starts, in ticks: spread evenly over five loops. */
	private static long phase(long pos) {
		return (pos * 0x9E3779B97F4A7C15L >>> 32) % DrinkSurfaceAnimation.TICKS_PER_FIVE_LOOPS;
	}
}
