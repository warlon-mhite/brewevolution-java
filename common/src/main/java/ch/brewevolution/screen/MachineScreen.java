package ch.brewevolution.screen;

import ch.brewevolution.Brewevolution;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * The machine screen. One class covers all three: the background comes from the machine type the
 * server sent when the screen opened — it used to be picked by searching the window title's
 * {@code toString()} for the word "alambic", which worked only for as long as
 * {@code TranslatableTextContent} kept embedding its key there. The progress bar is driven by the
 * synced property delegate rather than by the thirty-one procedures the legacy version needed to
 * pick a sprite.
 */
public class MachineScreen extends AbstractContainerScreen<MachineScreenHandler> {
	private static final Identifier BARREL_BACKGROUND = Brewevolution.id("textures/gui/beer_barrel.png");
	private static final Identifier ALAMBIC_BACKGROUND = Brewevolution.id("textures/gui/alambic.png");
	private static final Identifier PRESS_BACKGROUND = Brewevolution.id("textures/gui/press.png");

	private static final Identifier ARROW = Brewevolution.id("textures/gui/arrow_progress.png");
	private static final Identifier FLAME = Brewevolution.id("textures/gui/flame_progress.png");

	private static final int ARROW_X = 86;
	private static final int ARROW_Y = 31;
	private static final int FLAME_X = 66;
	private static final int FLAME_Y = 38;

	private final Identifier background;

	public MachineScreen(MachineScreenHandler handler, Inventory inventory, Component title) {
		super(handler, inventory, title);
		this.background = switch (handler.getMachine()) {
			case ALAMBIC -> ALAMBIC_BACKGROUND;
			case PRESS -> PRESS_BACKGROUND;
			case BEER_BARREL -> BARREL_BACKGROUND;
		};
	}

	@Override
	protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
		int x = (width - imageWidth) / 2;
		int y = (height - imageHeight) / 2;

		context.blit(RenderPipelines.GUI_TEXTURED, background, x, y, 0, 0,
				imageWidth, imageHeight, imageWidth, imageHeight);

		int progress = menu.getScaledArrowProgress();
		if (progress > 0) {
			context.blit(RenderPipelines.GUI_TEXTURED, ARROW, x + ARROW_X, y + ARROW_Y, 0, 0,
					progress, 17, MachineScreenHandler.ARROW_WIDTH, 17);
		}

		if (menu.burnsFuel()) {
			int fuel = menu.getScaledFuel();
			if (fuel > 0) {
				int height = MachineScreenHandler.FLAME_HEIGHT;
				context.blit(RenderPipelines.GUI_TEXTURED, FLAME, x + FLAME_X, y + FLAME_Y + (height - fuel),
						0, height - fuel, 14, fuel, 14, height);
			}
		}
	}

	/** {@code AbstractContainerScreen.render} does not draw slot tooltips; every vanilla screen adds this. */
	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		renderTooltip(context, mouseX, mouseY);
	}
}
