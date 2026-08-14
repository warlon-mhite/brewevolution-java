package ch.brewevolution.screen;

import ch.brewevolution.Brewevolution;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * The machine screen. Which background it draws comes from the screen title's block, so one class
 * covers all three — and the progress bar is driven by the synced property delegate rather than by
 * the thirty-one procedures the legacy version needed to pick a sprite.
 */
public class MachineScreen extends HandledScreen<MachineScreenHandler> {
	private static final Identifier ARROW = Brewevolution.id("textures/gui/arrow_progress.png");
	private static final Identifier FLAME = Brewevolution.id("textures/gui/flame_progress.png");

	private static final int ARROW_X = 86;
	private static final int ARROW_Y = 31;
	private static final int FLAME_X = 66;
	private static final int FLAME_Y = 38;

	private final Identifier background;

	public MachineScreen(MachineScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.background = backgroundFor(title);
	}

	/** The title is the machine's own translation key, which tells us which panel to draw. */
	private static Identifier backgroundFor(Text title) {
		String key = title.getContent().toString();
		if (key.contains("alambic")) {
			return Brewevolution.id("textures/gui/alambic.png");
		}
		if (key.contains("press")) {
			return Brewevolution.id("textures/gui/press.png");
		}
		return Brewevolution.id("textures/gui/beer_barrel.png");
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;

		context.drawTexture(RenderPipelines.GUI_TEXTURED, background, x, y, 0, 0,
				backgroundWidth, backgroundHeight, backgroundWidth, backgroundHeight);

		int progress = handler.getScaledArrowProgress();
		if (progress > 0) {
			context.drawTexture(RenderPipelines.GUI_TEXTURED, ARROW, x + ARROW_X, y + ARROW_Y, 0, 0,
					progress, 17, MachineScreenHandler.ARROW_WIDTH, 17);
		}

		if (handler.burnsFuel()) {
			int fuel = handler.getScaledFuel();
			if (fuel > 0) {
				int height = MachineScreenHandler.FLAME_HEIGHT;
				context.drawTexture(RenderPipelines.GUI_TEXTURED, FLAME, x + FLAME_X, y + FLAME_Y + (height - fuel),
						0, height - fuel, 14, fuel, 14, height);
			}
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}
}
