package ch.brewevolution.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Draws the moving surface of a drink set down on a table ({@link DrinkSurfaceModel}), on the
 * block's own texture, turned the way the block model is. It reads the world's clock and nothing
 * else: no tick, no packet, no state kept on the block entity.
 *
 * <p>Each drink starts the loop at a point of its own, taken from its position, so a row of mugs
 * does not bob in step. Past vanilla's block entity view distance (64 blocks) the moving parts are
 * not drawn; at that range they are smaller than a pixel.
 */
public final class DrinkSurfaceRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, DrinkSurfaceRenderer.State> {
	private final DrinkSurfaceModel model;
	/** The texture is the block's own: {@code <namespace>:textures/block/<path>.png}. */
	private final Map<Block, RenderType> renderTypes = new IdentityHashMap<>();

	public DrinkSurfaceRenderer(DrinkSurfaceModel model) {
		this.model = model;
	}

	public static final class State extends BlockEntityRenderState {
		float seconds;
		float yRot;
		@Nullable RenderType renderType;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T blockEntity, State state, float partialTick, Vec3 cameraPos,
			ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumbling);
		Level level = blockEntity.getLevel();
		long time = level == null ? 0L : level.getGameTime();
		state.seconds = DrinkSurfaceAnimation.seconds(time + phase(state.blockPos.asLong()), partialTick);
		// As the blockstate turns the block model: north as modelled, then a quarter turn clockwise per step.
		Direction facing = state.blockState.getOptionalValue(HorizontalDirectionalBlock.FACING).orElse(Direction.NORTH);
		state.yRot = facing.toYRot() + 180f;
		state.renderType = renderTypes.computeIfAbsent(state.blockState.getBlock(), block ->
				model.renderType(BuiltInRegistries.BLOCK.getKey(block).withPath(path -> "textures/block/" + path + ".png")));
	}

	/** Where in the loop this position starts, in ticks: spread evenly over five loops. */
	private static long phase(long pos) {
		return (pos * 0x9E3779B97F4A7C15L >>> 32) % DrinkSurfaceAnimation.TICKS_PER_FIVE_LOOPS;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.renderType == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5f, 0f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(-state.yRot));
		poseStack.translate(-0.5f, 0f, -0.5f);
		// The model parts are built upside down and mirrored on x, as entity models are.
		poseStack.scale(-1f, -1f, 1f);
		collector.submitModel(model, new DrinkSurfaceModel.Pose(state.seconds), poseStack, state.renderType,
				state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}
}
