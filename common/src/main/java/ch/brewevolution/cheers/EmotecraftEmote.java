package ch.brewevolution.cheers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The cheers gesture as an Emotecraft emote. Emotecraft takes emotes only from a folder in the game
 * directory, never from another mod's jar, so the first time the game starts with Emotecraft the
 * emote and its picture are copied there, and a marker in the mod's config folder records it. From
 * then on the emote is the player's: renamed, changed or deleted, it is never copied again, until
 * the marker is deleted.
 *
 * <p>Each loader calls {@link #install} on the client before Emotecraft reads its folder: Fabric
 * from its pre-launch entry point, NeoForge from the client entry's constructor, which Emotecraft is
 * ordered after. It runs that early on purpose, so it touches no Minecraft class (they are not yet
 * ready to be loaded), and it never stops the game: anything that goes wrong is logged and tried
 * again at the next start.
 */
public final class EmotecraftEmote {
	private static final Logger LOGGER = LoggerFactory.getLogger("brewevolution");

	/** The two files, as they ship in the jar and as they are named in Emotecraft's folder. */
	private static final String SOURCE = "assets/brewevolution/emotecraft/";
	private static final String[] FILES = {"brewevolution_cheers.json", "brewevolution_cheers.png"};
	/** Emotecraft's own setting for its folder, and its default. */
	private static final String DIRECTORY_SETTING = "emotesDirectory", DEFAULT_DIRECTORY = "emotes";

	private EmotecraftEmote() {
	}

	/**
	 * Copies the emote into Emotecraft's folder once. Call only when Emotecraft is loaded, on the
	 * client.
	 *
	 * @param gameDirectory the game directory, which Emotecraft's folder is relative to
	 * @param configDirectory the game's config folder, where both Emotecraft's settings and our marker live
	 */
	public static void install(Path gameDirectory, Path configDirectory) {
		Path marker = configDirectory.resolve("brewevolution").resolve("emotecraft-cheers-added.txt");
		if (Files.exists(marker)) {
			return;
		}
		try {
			Path folder = gameDirectory.resolve(emotesDirectory(configDirectory));
			Files.createDirectories(folder);
			for (String name : FILES) {
				Path target = folder.resolve(name);
				// A file of that name the player already has is theirs: never overwritten.
				if (Files.exists(target)) {
					continue;
				}
				try (InputStream in = EmotecraftEmote.class.getClassLoader().getResourceAsStream(SOURCE + name)) {
					if (in == null) {
						throw new IOException("missing from the jar: " + SOURCE + name);
					}
					Files.copy(in, target);
				}
			}
			Files.createDirectories(marker.getParent());
			Files.writeString(marker, "The cheers emote was added to Emotecraft's emotes folder on " + LocalDate.now()
					+ ".\nIt is not added again while this file exists: delete this file to have it added at the next start.\n",
					StandardCharsets.UTF_8);
			LOGGER.info("Added the cheers emote to Emotecraft's folder {}", folder);
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not add the cheers emote to Emotecraft's folder; trying again at the next start", e);
		}
	}

	/**
	 * Emotecraft's folder as its settings name it ({@code emotesDirectory} in {@code config/emotecraft.json}),
	 * or its default when there are none yet or they cannot be read.
	 */
	private static String emotesDirectory(Path configDirectory) {
		Path settings = configDirectory.resolve("emotecraft.json");
		if (!Files.isRegularFile(settings)) {
			return DEFAULT_DIRECTORY;
		}
		try (Reader reader = Files.newBufferedReader(settings, StandardCharsets.UTF_8)) {
			JsonElement json = JsonParser.parseReader(reader);
			if (json instanceof JsonObject object && object.get(DIRECTORY_SETTING) instanceof JsonElement value
					&& value.isJsonPrimitive() && !value.getAsString().isBlank()) {
				return value.getAsString();
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not read Emotecraft's settings {}; using its default folder", settings, e);
		}
		return DEFAULT_DIRECTORY;
	}
}
