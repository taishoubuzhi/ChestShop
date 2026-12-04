package cn.chestshop.client.widget;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class ItemModels {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

	public record Mapping(int cmd, String model) {}

	public record Texture(String id, Path file) {}

	private ItemModels() {}

	public static int cmdOf(ItemStack stack) {
		CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		return data == null || data.floats().isEmpty() ? 0 : Math.round(data.floats().get(0));
	}

	public static ItemStack withCmd(ItemStack stack, int cmd) {
		ItemStack copy = stack.copyWithCount(1);
		copy.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of((float) cmd), List.of(), List.of(), List.of()));
		return copy;
	}

	public static ItemStack withoutCmd(ItemStack stack) {
		ItemStack copy = stack.copyWithCount(1);
		copy.remove(DataComponents.CUSTOM_MODEL_DATA);
		return copy;
	}

	public static List<Texture> textures(Path pack) {
		List<Texture> out = new ArrayList<>();
		Path assets = pack.resolve("assets");
		if (!Files.isDirectory(assets)) return out;
		try (DirectoryStream<Path> spaces = Files.newDirectoryStream(assets)) {
			for (Path space : spaces) {
				Path dir = space.resolve("textures").resolve("item");
				if (!Files.isDirectory(dir)) continue;
				String ns = space.getFileName().toString();
				try (Stream<Path> files = Files.walk(dir, 6)) {
					for (Path file : files.filter(Files::isRegularFile).toList()) {
						String rel = dir.relativize(file).toString().replace('\\', '/');
						if (!rel.endsWith(".png")) continue;
						String id = ns + ":item/" + rel.substring(0, rel.length() - 4);
						if (Identifier.tryParse(id) != null) out.add(new Texture(id, file));
					}
				}
			}
		} catch (IOException ignored) {}
		out.sort(Comparator.comparing(Texture::id));
		return out;
	}

	public static Path flatTexture(Path pack, String modelId) {
		Identifier id = Identifier.tryParse(modelId);
		if (id == null) return null;
		JsonObject model = readJson(pack.resolve("assets").resolve(id.getNamespace()).resolve("models").resolve(id.getPath() + ".json"));
		if (model == null || model.has("elements")) return null;
		JsonElement parentJson = model.get("parent");
		String parent = parentJson != null && parentJson.isJsonPrimitive() ? parentJson.getAsString() : "";
		if (parent.startsWith("minecraft:")) parent = parent.substring("minecraft:".length());
		if (!parent.equals("item/generated") && !parent.startsWith("item/handheld")) return null;
		JsonElement textures = model.get("textures");
		if (textures == null || !textures.isJsonObject() || textures.getAsJsonObject().size() != 1) return null;
		JsonElement layer = textures.getAsJsonObject().get("layer0");
		if (layer == null || !layer.isJsonPrimitive()) return null;
		Identifier texture = Identifier.tryParse(layer.getAsString());
		if (texture == null) return null;
		Path file = pack.resolve("assets").resolve(texture.getNamespace()).resolve("textures").resolve(texture.getPath() + ".png");
		return Files.isRegularFile(file) ? file : null;
	}

	public static String itemId(Item item) {
		return BuiltInRegistries.ITEM.getKey(item).toString();
	}

	public static String resourceId(String ns, String name) {
		return ns + ":item/" + name;
	}

	public static Path modelFile(Path pack, String ns, String name) {
		return pack.resolve("assets").resolve(ns).resolve("models").resolve("item").resolve(name + ".json");
	}

	public static boolean taken(Path pack, String ns, String name) {
		return Files.exists(modelFile(pack, ns, name)) || Files.exists(textureFile(pack, ns, name));
	}

	private static Path textureFile(Path pack, String ns, String name) {
		return pack.resolve("assets").resolve(ns).resolve("textures").resolve("item").resolve(name + ".png");
	}

	private static Path definitionFile(Path pack, Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		return pack.resolve("assets").resolve(id.getNamespace()).resolve("items").resolve(id.getPath() + ".json");
	}

	private static String baseModelId(Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		return id.getNamespace() + ":item/" + id.getPath();
	}

	public static List<Mapping> read(Path pack, Item item) {
		List<Mapping> out = new ArrayList<>();
		JsonObject root = readJson(definitionFile(pack, item));
		if (root == null) return out;
		JsonObject model = object(root, "model");
		if (model == null || !isRangeDispatch(model)) return out;
		JsonArray entries = array(model, "entries");
		if (entries == null) return out;
		for (JsonElement e : entries) {
			if (!e.isJsonObject()) continue;
			JsonObject entry = e.getAsJsonObject();
			int cmd = (int) Math.round(number(entry, "threshold", 0));
			out.add(new Mapping(cmd, modelId(object(entry, "model"))));
		}
		out.sort(Comparator.comparingInt(Mapping::cmd));
		return out;
	}

	public static void put(Path pack, Item item, int cmd, String model) throws IOException {
		Path file = definitionFile(pack, item);
		JsonObject root = readJson(file);
		if (root == null) root = baseDefinition(item);
		JsonObject modelRoot = object(root, "model");
		if (modelRoot == null || !isRangeDispatch(modelRoot)) {
			JsonObject fallback = modelRoot != null ? modelRoot : modelRef(baseModelId(item));
			modelRoot = rangeDispatch(fallback);
			root.add("model", modelRoot);
		}
		JsonArray entries = array(modelRoot, "entries");
		if (entries == null) {
			entries = new JsonArray();
			modelRoot.add("entries", entries);
		}
		for (int i = entries.size() - 1; i >= 0; i--) {
			JsonElement e = entries.get(i);
			if (e.isJsonObject() && Math.round(number(e.getAsJsonObject(), "threshold", -1)) == cmd) {
				entries.remove(i);
			}
		}
		JsonObject entry = new JsonObject();
		entry.addProperty("threshold", cmd);
		entry.add("model", modelRef(model));
		entries.add(entry);
		sortEntries(entries);
		writeJson(file, root);
	}

	public static void remove(Path pack, Item item, int cmd) throws IOException {
		Path file = definitionFile(pack, item);
		JsonObject root = readJson(file);
		if (root == null) return;
		JsonObject model = object(root, "model");
		if (model == null || !isRangeDispatch(model)) return;
		JsonArray entries = array(model, "entries");
		if (entries == null) return;
		for (int i = entries.size() - 1; i >= 0; i--) {
			JsonElement e = entries.get(i);
			if (e.isJsonObject() && Math.round(number(e.getAsJsonObject(), "threshold", -1)) == cmd) {
				entries.remove(i);
			}
		}
		writeJson(file, root);
	}

	private static JsonObject baseDefinition(Item item) {
		JsonObject root = new JsonObject();
		root.add("model", modelRef(baseModelId(item)));
		return root;
	}

	private static JsonObject rangeDispatch(JsonObject fallback) {
		JsonObject model = new JsonObject();
		model.addProperty("type", "minecraft:range_dispatch");
		model.addProperty("property", "minecraft:custom_model_data");
		model.addProperty("index", 0);
		model.add("entries", new JsonArray());
		model.add("fallback", fallback);
		return model;
	}

	private static JsonObject modelRef(String id) {
		JsonObject model = new JsonObject();
		model.addProperty("type", "minecraft:model");
		model.addProperty("model", id);
		return model;
	}

	private static boolean isRangeDispatch(JsonObject model) {
		String type = string(model, "type", "");
		return type.equals("minecraft:range_dispatch") || type.equals("range_dispatch");
	}

	private static String modelId(JsonObject model) {
		return model == null ? "" : string(model, "model", "");
	}

	private static void sortEntries(JsonArray entries) {
		List<JsonElement> sorted = new ArrayList<>();
		entries.forEach(sorted::add);
		sorted.sort(Comparator.comparingDouble(e -> e.isJsonObject() ? number(e.getAsJsonObject(), "threshold", 0) : 0));
		while (entries.size() > 0) entries.remove(0);
		sorted.forEach(entries::add);
	}

	private static JsonObject object(JsonObject root, String key) {
		JsonElement e = root.get(key);
		return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
	}

	private static JsonArray array(JsonObject root, String key) {
		JsonElement e = root.get(key);
		return e != null && e.isJsonArray() ? e.getAsJsonArray() : null;
	}

	private static double number(JsonObject root, String key, double fallback) {
		JsonElement e = root.get(key);
		if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return fallback;
		return e.getAsDouble();
	}

	private static String string(JsonObject root, String key, String fallback) {
		JsonElement e = root.get(key);
		return e == null || !e.isJsonPrimitive() ? fallback : e.getAsString();
	}

	public static String baseParent(Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		JsonObject model = original(Identifier.fromNamespaceAndPath(id.getNamespace(), "models/item/" + id.getPath() + ".json"));
		String parent = model != null && model.has("parent") ? model.get("parent").getAsString() : "";
		if (parent.startsWith("minecraft:")) parent = parent.substring("minecraft:".length());
		return parent.startsWith("item/handheld") ? "minecraft:" + parent : "minecraft:item/generated";
	}

	public static void writeGenerated(Path pack, String ns, String name, String parent, String texture) throws IOException {
		JsonObject model = new JsonObject();
		model.addProperty("parent", parent);
		JsonObject textures = new JsonObject();
		textures.addProperty("layer0", texture);
		model.add("textures", textures);
		writeJson(modelFile(pack, ns, name), model);
	}

	public static int ensureBlankModel(Path pack, String ns) throws IOException {
		String name = "chestshop_blank";
		String modelId = resourceId(ns, name);
		JsonObject model = new JsonObject();
		JsonObject textures = new JsonObject();
		textures.addProperty("particle", "minecraft:block/stone");
		model.add("textures", textures);
		model.add("elements", new JsonArray());
		writeJson(modelFile(pack, ns, name), model);
		Item pane = Items.STAINED_GLASS_PANE.lightGray();
		int max = 790000;
		for (Mapping m : read(pack, pane)) {
			if (modelId.equals(m.model())) return m.cmd();
			max = Math.max(max, m.cmd());
		}
		int cmd = max < Integer.MAX_VALUE ? max + 1 : 790001;
		put(pack, pane, cmd, modelId);
		return cmd;
	}

	public static void writeGuiQuadModel(Path pack, String ns, String name, String texture, float fromXY, float toXY, float uvMax) throws IOException {
		JsonObject model = new JsonObject();
		model.addProperty("gui_light", "front");
		JsonObject textures = new JsonObject();
		textures.addProperty("layer0", texture);
		textures.addProperty("particle", texture);
		model.add("textures", textures);
		JsonArray elements = new JsonArray();
		JsonObject el = new JsonObject();
		JsonArray from = new JsonArray();
		from.add(fromXY);
		from.add(fromXY);
		from.add(8);
		JsonArray to = new JsonArray();
		to.add(toXY);
		to.add(toXY);
		to.add(8);
		el.add("from", from);
		el.add("to", to);
		JsonObject faces = new JsonObject();
		JsonObject south = new JsonObject();
		JsonArray sUv = new JsonArray();
		sUv.add(0);
		sUv.add(0);
		sUv.add(uvMax);
		sUv.add(uvMax);
		south.add("uv", sUv);
		south.addProperty("texture", "#layer0");
		JsonObject north = new JsonObject();
		JsonArray nUv = new JsonArray();
		nUv.add(uvMax);
		nUv.add(0);
		nUv.add(0);
		nUv.add(uvMax);
		north.add("uv", nUv);
		north.addProperty("texture", "#layer0");
		faces.add("south", south);
		faces.add("north", north);
		el.add("faces", faces);
		elements.add(el);
		model.add("elements", elements);
		writeJson(modelFile(pack, ns, name), model);
	}

	public static void checkModel(Path source) throws IOException {
		try {
			if (JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8)).isJsonObject()) return;
		} catch (RuntimeException ignored) {}
		throw new IOException(source.getFileName() + " is not a model");
	}

	public static void copyTexture(Path source, Path pack, String ns, String name) throws IOException {
		checkPng(source);
		Path dest = textureFile(pack, ns, name);
		Files.createDirectories(dest.getParent());
		Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
		Path meta = source.resolveSibling(source.getFileName() + ".mcmeta");
		if (Files.isRegularFile(meta)) {
			Files.copy(meta, dest.resolveSibling(dest.getFileName() + ".mcmeta"), StandardCopyOption.REPLACE_EXISTING);
		}
	}

	public static void checkPng(Path source) throws IOException {
		byte[] head = new byte[PNG.length];
		try (InputStream in = Files.newInputStream(source)) {
			if (in.readNBytes(head, 0, head.length) != head.length) throw new IOException(source.getFileName() + " is not a PNG");
		}
		for (int i = 0; i < PNG.length; i++) {
			if (head[i] != PNG[i]) throw new IOException(source.getFileName() + " is not a PNG");
		}
	}

	public static void importModel(Path pack, String ns, String name, Path source, Path texture) throws IOException {
		JsonElement parsed = JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8));
		if (!parsed.isJsonObject()) throw new IOException(source.getFileName() + " is not a model");
		JsonObject model = parsed.getAsJsonObject();
		JsonElement tex = model.get("textures");
		if (tex != null && tex.isJsonObject()) {
			JsonObject fixed = new JsonObject();
			Map<String, String> done = new HashMap<>();
			for (Map.Entry<String, JsonElement> e : tex.getAsJsonObject().entrySet()) {
				String ref = e.getValue().isJsonPrimitive() ? e.getValue().getAsString() : "";
				if (ref.isEmpty() || ref.startsWith("#")) {
					fixed.add(e.getKey(), e.getValue());
					continue;
				}
				String mapped = done.get(ref);
				if (mapped == null) {
					mapped = resolveTexture(pack, ns, name, source, ref, texture);
					done.put(ref, mapped);
				}
				fixed.addProperty(e.getKey(), mapped);
			}
			model.add("textures", fixed);
		} else if (texture != null) {
			copyTexture(texture, pack, ns, name);
		}
		writeJson(modelFile(pack, ns, name), model);
	}

	private static String resolveTexture(Path pack, String ns, String name, Path source, String ref, Path texture) throws IOException {
		String seg = ref.substring(ref.lastIndexOf('/') + 1);
		int colon = seg.indexOf(':');
		if (colon >= 0) seg = seg.substring(colon + 1);
		Path dir = source.getParent();
		Path local = dir == null || seg.isEmpty() ? null : dir.resolve(seg + ".png");
		if (local != null && Files.isRegularFile(local)) {
			String sub = name + "_" + ResourcePacks.resourceName(seg).replace('/', '_');
			copyTexture(local, pack, ns, sub);
			return resourceId(ns, sub);
		}
		if (textureExists(ref)) return ref;
		if (texture != null) {
			copyTexture(texture, pack, ns, name);
			return resourceId(ns, name);
		}
		return ref;
	}

	private static boolean textureExists(String ref) {
		Identifier id = Identifier.tryParse(ref);
		if (id == null) return false;
		Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/" + id.getPath() + ".png");
		return Minecraft.getInstance().getResourceManager().getResource(file).isPresent();
	}

	private static JsonObject original(Identifier file) {
		try {
			List<Resource> stack = Minecraft.getInstance().getResourceManager().getResourceStack(file);
			if (stack.isEmpty()) return null;
			try (BufferedReader reader = stack.get(stack.size() - 1).openAsReader()) {
				JsonElement e = JsonParser.parseReader(reader);
				return e.isJsonObject() ? e.getAsJsonObject() : null;
			}
		} catch (Exception e) {
			return null;
		}
	}

	private static JsonObject readJson(Path file) {
		if (!Files.isRegularFile(file)) return null;
		try {
			JsonElement e = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
			return e.isJsonObject() ? e.getAsJsonObject() : null;
		} catch (Exception e) {
			return null;
		}
	}

	private static void writeJson(Path file, JsonObject json) throws IOException {
		Files.createDirectories(file.getParent());
		Files.writeString(file, GSON.toJson(json) + "\n", StandardCharsets.UTF_8);
	}
}
