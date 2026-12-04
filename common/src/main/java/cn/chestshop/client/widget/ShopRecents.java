package cn.chestshop.client.widget;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ShopRecents {

	private static final int MAX = 20;
	private static List<String> cache;

	private ShopRecents() {}

	private static Path file() {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("chestshop_recent.txt");
	}

	public static List<String> list() {
		if (cache != null) return cache;
		List<String> ids = new ArrayList<>();
		try {
			Path path = file();
			if (Files.isRegularFile(path)) {
				for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
					String id = line.trim();
					if (!id.isEmpty() && !ids.contains(id)) ids.add(id);
				}
			}
		} catch (IOException ignored) {
		}
		if (ids.size() > MAX) ids = new ArrayList<>(ids.subList(0, MAX));
		cache = ids;
		return cache;
	}

	public static void touch(String id) {
		if (id == null || id.isBlank()) return;
		List<String> ids = new ArrayList<>(list());
		ids.remove(id);
		ids.add(0, id);
		if (ids.size() > MAX) ids = new ArrayList<>(ids.subList(0, MAX));
		cache = ids;
		try {
			Path path = file();
			Files.createDirectories(path.getParent());
			Files.write(path, ids, StandardCharsets.UTF_8);
		} catch (IOException ignored) {
		}
	}

	public static List<String> ordered(List<String> all) {
		List<String> out = new ArrayList<>();
		for (String id : list()) {
			if (all.contains(id) && !out.contains(id)) out.add(id);
		}
		for (String id : all) {
			if (!out.contains(id)) out.add(id);
		}
		return out;
	}
}
