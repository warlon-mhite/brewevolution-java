
package ch.brewevolution.client.gui;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;

import ch.brewevolution.world.inventory.BreewingGUIMenu;
import ch.brewevolution.procedures.BrewingProgressDisplay9Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay8Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay7Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay6Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay5Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay4Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay3Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay2Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay1Procedure;
import ch.brewevolution.procedures.BrewingProgressDisplay0Procedure;
import ch.brewevolution.procedures.BrewedConditionProcedure;
import ch.brewevolution.network.BreewingGUIButtonMessage;
import ch.brewevolution.BrewevolutionMod;

public class BreewingGUIScreen extends AbstractContainerScreen<BreewingGUIMenu> {
	private final Level world;
	private final int x, y, z;
	private final Player entity;

	public BreewingGUIScreen(BreewingGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 176;
		this.imageHeight = 166;
	}

	private static final ResourceLocation texture = new ResourceLocation("brewevolution:textures/breewing_gui.png");

	@Override
	public void render(PoseStack ms, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(ms);
		super.render(ms, mouseX, mouseY, partialTicks);
		this.renderTooltip(ms, mouseX, mouseY);
	}

	@Override
	protected void renderBg(PoseStack ms, float partialTicks, int gx, int gy) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderTexture(0, texture);
		this.blit(ms, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/0.png"));
		this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);

		if (BrewingProgressDisplay0Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/1.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay1Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/2.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay2Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/3.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay3Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/4.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay4Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/5.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay5Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/6.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay6Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/7.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay7Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/8.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay8Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/9.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}
		if (BrewingProgressDisplay9Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/10.png"));
			this.blit(ms, this.leftPos + 139, this.topPos + 16, 0, 0, 42, 63, 42, 63);
		}

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/brewing_barrel_gui_v2.png"));
		this.blit(ms, this.leftPos + 8, this.topPos + 22, 0, 0, 78, 46, 78, 46);

		RenderSystem.disableBlend();
	}

	@Override
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(key, b, c);
	}

	@Override
	public void containerTick() {
		super.containerTick();
	}

	@Override
	protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
		drawString(poseStack, this.font, "Brewing Barrel", 6, 7, -12829636);
		if (BrewedConditionProcedure.execute(world, x, y, z))
			drawString(poseStack, this.font, "" + (new Object() {
				public double getValue(BlockPos pos, String tag) {
					BlockEntity BlockEntity = world.getBlockEntity(pos);
					if (BlockEntity != null)
						return BlockEntity.getTileData().getDouble(tag);
					return 0;
				}
			}.getValue(new BlockPos((int) x, (int) y, (int) z), "numberofbeverages")) + "", 115, 56, -12829636);
		if (BrewedConditionProcedure.execute(world, x, y, z))
			drawString(poseStack, this.font, "" + (new Object() {
				public String getValue(BlockPos pos, String tag) {
					BlockEntity BlockEntity = world.getBlockEntity(pos);
					if (BlockEntity != null)
						return BlockEntity.getTileData().getString(tag);
					return "";
				}
			}.getValue(new BlockPos((int) x, (int) y, (int) z), "BeverageType")) + " :", 78, 56, -12829636);
	}

	@Override
	public void onClose() {
		super.onClose();
		Minecraft.getInstance().keyboardHandler.setSendRepeatsToGui(false);
	}

	@Override
	public void init() {
		super.init();
		this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
		this.addRenderableWidget(new Button(this.leftPos + 85, this.topPos + 23, 60, 20, new TextComponent("Brew"), e -> {
			if (true) {
				BrewevolutionMod.PACKET_HANDLER.sendToServer(new BreewingGUIButtonMessage(0, x, y, z));
				BreewingGUIButtonMessage.handleButtonAction(entity, 0, x, y, z);
			}
		}));
	}
}
