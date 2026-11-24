
package ch.brewevolution.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;

import ch.brewevolution.world.inventory.PressGUIMenu;
import ch.brewevolution.procedures.PressingProgressProcedure;
import ch.brewevolution.procedures.PressingProgress9Procedure;
import ch.brewevolution.procedures.PressingProgress8Procedure;
import ch.brewevolution.procedures.PressingProgress7Procedure;
import ch.brewevolution.procedures.PressingProgress6Procedure;
import ch.brewevolution.procedures.PressingProgress5Procedure;
import ch.brewevolution.procedures.PressingProgress4Procedure;
import ch.brewevolution.procedures.PressingProgress3Procedure;
import ch.brewevolution.procedures.PressingProgress2Procedure;
import ch.brewevolution.procedures.PressingProgress10Procedure;
import ch.brewevolution.network.PressGUIButtonMessage;
import ch.brewevolution.BrewevolutionMod;

public class PressGUIScreen extends AbstractContainerScreen<PressGUIMenu> {
	private final Level world;
	private final int x, y, z;
	private final Player entity;

	public PressGUIScreen(PressGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 176;
		this.imageHeight = 166;
	}

	private static final ResourceLocation texture = new ResourceLocation("brewevolution:textures/press_gui.png");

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

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/pressoir_gui_solo.png"));
		this.blit(ms, this.leftPos + 65, this.topPos + 16, 0, 0, 45, 57, 45, 57);

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p0.png"));
		this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);

		if (PressingProgressProcedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p1.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress2Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p2.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress3Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p3.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress4Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p4.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress5Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p5.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress6Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p6.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress7Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p7.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress8Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p8.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress9Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p9.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}
		if (PressingProgress10Procedure.execute(world, x, y, z)) {
			RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/p10.png"));
			this.blit(ms, this.leftPos + 43, this.topPos + 41, 0, 0, 15, 22, 15, 22);
		}

		RenderSystem.setShaderTexture(0, new ResourceLocation("brewevolution:textures/bucket.png"));
		this.blit(ms, this.leftPos + 115, this.topPos + 53, 0, 0, 16, 16, 16, 16);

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
		drawString(poseStack, this.font, "Press", 6, 8, -12829636);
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
		this.addRenderableWidget(new Button(this.leftPos + 114, this.topPos + 18, 50, 20, new TextComponent("Press"), e -> {
			if (true) {
				BrewevolutionMod.PACKET_HANDLER.sendToServer(new PressGUIButtonMessage(0, x, y, z));
				PressGUIButtonMessage.handleButtonAction(entity, 0, x, y, z);
			}
		}));
	}
}
