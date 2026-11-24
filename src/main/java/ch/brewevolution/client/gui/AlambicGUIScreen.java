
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

import ch.brewevolution.world.inventory.AlambicGUIMenu;
import ch.brewevolution.procedures.DistillingProgress9Procedure;
import ch.brewevolution.procedures.DistillingProgress8Procedure;
import ch.brewevolution.procedures.DistillingProgress7Procedure;
import ch.brewevolution.procedures.DistillingProgress6Procedure;
import ch.brewevolution.procedures.DistillingProgress5Procedure;
import ch.brewevolution.procedures.DistillingProgress4Procedure;
import ch.brewevolution.procedures.DistillingProgress3Procedure;
import ch.brewevolution.procedures.DistillingProgress2Procedure;
import ch.brewevolution.procedures.DistillingProgress1Procedure;
import ch.brewevolution.procedures.DistillingProgress0Procedure;
import ch.brewevolution.procedures.DistilFuelState4Procedure;
import ch.brewevolution.procedures.DistilFuel3Procedure;
import ch.brewevolution.procedures.DistilFuel2Procedure;
import ch.brewevolution.procedures.DistilFuel1Procedure;
import ch.brewevolution.procedures.DistilConditionProcedure;
import ch.brewevolution.network.AlambicGUIButtonMessage;
import ch.brewevolution.BrewevolutionMod;

public class AlambicGUIScreen extends AbstractContainerScreen<AlambicGUIMenu> {
	private final Level world;
	private final int x, y, z;
	private final Player entity;

	public AlambicGUIScreen(AlambicGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 176;
		this.imageHeight = 166;
	}

	private static final ResourceLocation texture = new ResourceLocation("brewevolution:textures/alambic_gui.png");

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

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/water_bucket-gray.png"));
		this.blit(ms, this.leftPos + 79, this.topPos + 55, 0, 0, -1, -1, -1, -1);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/gauche.png"));
		this.blit(ms, this.leftPos + 16, this.topPos + 10, 0, 0, 49, 88, 49, 88);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/milieu.png"));
		this.blit(ms, this.leftPos + 49, this.topPos + 37, 0, 0, 48, 26, 48, 26);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/droite.png"));
		this.blit(ms, this.leftPos + 73, this.topPos + 31, 0, 0, 34, 51, 34, 51);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/0.png"));
		this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);

		if (DistillingProgress0Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/1.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress1Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/2.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress2Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/3.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress3Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/4.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress4Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/5.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress5Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/6.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress6Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/7.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress7Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/8.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress8Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/9.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistillingProgress9Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/10.png"));
			this.blit(ms, this.leftPos + 6, this.topPos + 36, 0, 0, 21, 31, 21, 31);
		}
		if (DistilFuel1Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/blaze1.png"));
			this.blit(ms, this.leftPos + 38, this.topPos + 43, 0, 0, 6, 17, 6, 17);
		}
		if (DistilFuel2Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/blaze2.png"));
			this.blit(ms, this.leftPos + 38, this.topPos + 43, 0, 0, 6, 17, 6, 17);
		}

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/bnwblazepowder.png"));
		this.blit(ms, this.leftPos + 33, this.topPos + 60, 0, 0, 16, 16, 16, 16);

		if (DistilFuel3Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/blaze3.png"));
			this.blit(ms, this.leftPos + 38, this.topPos + 43, 0, 0, 6, 17, 6, 17);
		}
		if (DistilFuelState4Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/blaze4.png"));
			this.blit(ms, this.leftPos + 38, this.topPos + 43, 0, 0, 6, 17, 6, 17);
		}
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
		drawString(poseStack, this.font, "Distiller", 5, 8, -12829636);
		if (DistilConditionProcedure.execute(world, x, y, z))
			drawString(poseStack, this.font, "" + (new Object() {
				public String getValue(BlockPos pos, String tag) {
					BlockEntity BlockEntity = world.getBlockEntity(pos);
					if (BlockEntity != null)
						return BlockEntity.getTileData().getString(tag);
					return "";
				}
			}.getValue(new BlockPos((int) x, (int) y, (int) z), "BeverageType")) + " :", 57, 24, -12829636);
		if (DistilConditionProcedure.execute(world, x, y, z))
			drawString(poseStack, this.font, "" + (new Object() {
				public double getValue(BlockPos pos, String tag) {
					BlockEntity BlockEntity = world.getBlockEntity(pos);
					if (BlockEntity != null)
						return BlockEntity.getTileData().getDouble(tag);
					return 0;
				}
			}.getValue(new BlockPos((int) x, (int) y, (int) z), "numberofbeverages")) + "", 101, 24, -12829636);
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
		this.addRenderableWidget(new Button(this.leftPos + 113, this.topPos + 56, 55, 20, new TextComponent("Distill"), e -> {
			if (true) {
				BrewevolutionMod.PACKET_HANDLER.sendToServer(new AlambicGUIButtonMessage(0, x, y, z));
				AlambicGUIButtonMessage.handleButtonAction(entity, 0, x, y, z);
			}
		}));
	}
}
