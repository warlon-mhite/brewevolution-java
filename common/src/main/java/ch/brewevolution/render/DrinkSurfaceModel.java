package ch.brewevolution.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.jetbrains.annotations.Nullable;

/**
 * The parts of a placed drink that move: the surface, the foam and the drop. Everything else stays
 * in the block model, baked with the chunk, so a table of drinks draws a few small boxes each frame.
 *
 * <p>The boxes are given in the block model's pixels (0–16, y up) and laid out on the block's own
 * texture as the Blockbench model lays them out (box UV). Model parts are built the way entity
 * models are, upside down and mirrored on x; {@link DrinkSurfaceRenderer} turns them back.
 */
public final class DrinkSurfaceModel {
	private static final String SURFACE = "surface";
	private static final String LUMP = "lump";
	private static final String HEAD = "head";
	private static final String DRIP = "drip";

	private final ModelPart root;
	private final ModelPart surface;
	private final @Nullable ModelPart lump;
	private final @Nullable ModelPart head;
	private final ModelPart drip;

	private DrinkSurfaceModel(ModelPart root) {
		this.root = root;
		surface = root.getChild(SURFACE);
		lump = root.hasChild(LUMP) ? root.getChild(LUMP) : null;
		head = root.hasChild(HEAD) ? root.getChild(HEAD) : null;
		drip = root.getChild(DRIP);
	}

	/** Beer or kvass in a mug (64×64 texture): the drink, two lumps of foam and a drop of foam. */
	public static DrinkSurfaceModel mug() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		box(root, SURFACE, 0, 44, 0, 0, 0, 7, 6, 8, 10, 7, 11);
		box(root, LUMP, 0, 0, 6, 5, 6, 7, 7, 8, 9, 9, 10);
		box(root, HEAD, 0, 0, 6, 9, 6, 8, 6, 9, 10, 8, 11);
		// The drop sits in the rim on the handle's right and runs down the outside of the mug; it
		// shrinks towards the middle of the mug, as it does in the Blockbench model.
		box(root, DRIP, 2, 2, 6, 9, 6, 11, 6, 10, 12, 7, 11);
		return new DrinkSurfaceModel(LayerDefinition.create(mesh, 64, 64).bakeRoot());
	}

	/**
	 * Mead in a goat horn (32×32 texture): still, so no foam; its surface breathes as the beer's does
	 * and a drop of it runs down the outside of the cup.
	 */
	public static DrinkSurfaceModel horn() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		box(root, SURFACE, 14, 14, 0, 0, 0, 9.5f, 7, 7, 12.5f, 8, 10);
		box(root, DRIP, 17, 14, 11, 9, 8.5f, 13.5f, 8, 8, 14.5f, 9, 9);
		return new DrinkSurfaceModel(LayerDefinition.create(mesh, 32, 32).bakeRoot());
	}

	/**
	 * A box from ({@code x0}, {@code y0}, {@code z0}) to ({@code x1}, {@code y1}, {@code z1}) in block
	 * pixels, on a part that turns and scales about ({@code px}, {@code py}, {@code pz}).
	 */
	private static void box(PartDefinition root, String name, int u, int v, float px, float py, float pz,
			float x0, float y0, float z0, float x1, float y1, float z1) {
		root.addOrReplaceChild(name,
				CubeListBuilder.create().texOffs(u, v).addBox(px - x1, py - y1, z0 - pz, x1 - x0, y1 - y0, z1 - z0),
				PartPose.offset(-px, -py, pz));
	}

	/** Poses the parts for {@code t} seconds into the loop. The renderer draws right after, on the same thread. */
	public void setupAnim(float t) {
		surface.resetPose();
		drip.resetPose();
		// Upside down and mirrored: a rise in the block is a fall here, a step east a step west.
		surface.y -= DrinkSurfaceAnimation.surfaceRise(t);
		if (lump != null) {
			lump.resetPose();
			lump.x -= DrinkSurfaceAnimation.lumpSway(t);
			lump.y -= DrinkSurfaceAnimation.LUMP_DROP;
			float scale = DrinkSurfaceAnimation.lumpScale(t);
			lump.xScale = scale;
			lump.yScale = scale;
			lump.zScale = scale;
		}
		if (head != null) {
			head.resetPose();
			head.y -= DrinkSurfaceAnimation.headRise(t);
		}
		drip.visible = DrinkSurfaceAnimation.dripShows(t);
		if (drip.visible) {
			drip.y -= DrinkSurfaceAnimation.dripFall(t);
			float scale = DrinkSurfaceAnimation.dripScale(t);
			drip.xScale = scale;
			drip.yScale = scale;
			drip.zScale = scale;
		}
	}

	public void render(PoseStack poseStack, VertexConsumer buffer, int light, int overlay) {
		root.render(poseStack, buffer, light, overlay);
	}
}
