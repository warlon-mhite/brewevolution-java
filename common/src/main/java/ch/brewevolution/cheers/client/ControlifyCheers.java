package ch.brewevolution.cheers.client;

import ch.brewevolution.Brewevolution;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint;
import dev.isxander.controlify.api.entrypoint.InitContext;
import dev.isxander.controlify.api.entrypoint.PreInitContext;
import dev.isxander.controlify.bindings.BindContext;
import net.minecraft.network.chat.Component;

/**
 * The cheers key on a controller, for players with Controlify. Controlify would make a plain binding
 * of the key on its own; this one is named, filed under Brewevolution, and offered in its radial
 * menu with the beer mug as its icon. It has no default button: the player picks one, or uses the
 * radial menu.
 *
 * <p>Controlify finds this class itself (Fabric: the {@code controlify} entry point; NeoForge: the
 * service file), and only when it is installed; nothing else in the mod refers to it, so without
 * Controlify none of its classes are ever loaded.
 */
public final class ControlifyCheers implements ControlifyEntrypoint {
	@Override
	public void onControlifyPreInit(PreInitContext context) {
		context.bindings().registerBinding(binding -> binding
				// Named by the lang keys controlify.binding.brewevolution.cheers and its ".desc".
				.id(Brewevolution.id("cheers"))
				.category(Component.translatable("key.category.brewevolution.main"))
				.allowedContexts(BindContext.IN_GAME)
				// Controlify names each item's icon "<namespace>:item/<path>".
				.radialCandidate(Brewevolution.id("item/beer_mug"))
				// Pressing the button presses the key, so the gesture runs the key's own checks.
				.keyEmulation(CheersKey.KEY));
	}

	@Override
	public void onControlifyInit(InitContext context) {
	}

	@Override
	public void onControllersDiscovered(ControlifyApi controlify) {
	}
}
