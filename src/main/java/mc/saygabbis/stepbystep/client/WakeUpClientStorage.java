package mc.saygabbis.stepbystep.client;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class WakeUpClientStorage {
	private static final Path STORAGE_FILE = FMLPaths.CONFIGDIR.get().resolve("stepbystep_wake.properties");
	private static final Properties PROPERTIES = new Properties();

	static {
		load();
	}

	private WakeUpClientStorage() {
	}

	public static boolean hasSeenFullWake(String worldKey) {
		return Boolean.parseBoolean(PROPERTIES.getProperty(worldKey, "false"));
	}

	public static void markFullWakeSeen(String worldKey) {
		PROPERTIES.setProperty(worldKey, "true");
		save();
	}

	private static void load() {
		if (!Files.exists(STORAGE_FILE))
			return;
		try (Reader reader = Files.newBufferedReader(STORAGE_FILE)) {
			PROPERTIES.load(reader);
		} catch (IOException ignored) {
		}
	}

	private static void save() {
		try {
			Files.createDirectories(STORAGE_FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(STORAGE_FILE)) {
				PROPERTIES.store(writer, "StepByStep wake cinematic state");
			}
		} catch (IOException ignored) {
		}
	}
}
