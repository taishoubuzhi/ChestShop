package cn.chestshop.client;

import cn.chestshop.client.screen.ShopHomeScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ChestShopClient {

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("chestshop", "general"));

	public static final KeyMapping OPEN_HOME = key("key.chestshop.open_home", GLFW.GLFW_KEY_KP_ADD);

	public static final List<KeyMapping> KEY_MAPPINGS = List.of(OPEN_HOME);

	private ChestShopClient() {
	}

	private static KeyMapping key(String name, int keyCode) {
		return new KeyMapping(name, keyCode, CATEGORY);
	}

	public static void tick() {
		while (OPEN_HOME.consumeClick()) {
			openScreen(new ShopHomeScreen());
		}
	}

	private static void openScreen(Screen screen) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		if (!EditorAccess.canOpen()) {
			EditorAccess.denyOpen();
			return;
		}
		mc.gui.setScreen(screen);
	}
}
