package cn.chestshop.client;

import cn.chestshop.client.screen.ShopEditorScreen;
import cn.chestshop.client.screen.ShopHomeScreen;
import cn.chestshop.networking.DatapackOps;
import cn.chestshop.networking.payload.DatapackOpPayload;
import cn.chestshop.networking.payload.DatapackOpResultPayload;
import cn.chestshop.PlatformNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;

public final class DatapackNet {

	public static Path virtualRoot() {
		return Path.of("chestshop-remote", "datapacks");
	}

	private DatapackNet() {}

	public static void send(int op, String path, String extra) {
		if (!EditorAccess.canSendDatapack()) {
			EditorAccess.needMod();
			return;
		}
		DatapackOpPayload payload = new DatapackOpPayload(op, path == null ? "" : path, extra == null ? "" : extra);
		if (!EditorAccess.fits(DatapackOpPayload.CODEC, payload)) {
			EditorAccess.tooLarge();
			return;
		}
		PlatformNetwork.sendToServer(payload);
	}

	public static boolean fits(String text) {
		return text == null || text.length() <= DatapackOps.MAX_TEXT;
	}

	public static String rel(Path root, Path path) {
		if (root == null || path == null) return "";
		try {
			return root.toAbsolutePath().normalize().relativize(path.toAbsolutePath().normalize()).toString().replace('\\', '/');
		} catch (Exception e) {
			return "";
		}
	}

	public static Path join(Path root, String rel) {
		Path p = root;
		if (rel == null || rel.isBlank()) return p;
		for (String part : rel.replace('\\', '/').split("/")) {
			if (!part.isEmpty()) p = p.resolve(part);
		}
		return p;
	}

	public static void dispatch(DatapackOpResultPayload payload) {
		Screen screen = Minecraft.getInstance().gui.screen();
		if (screen instanceof ShopHomeScreen home) {
			home.handleNet(payload);
		} else if (screen instanceof ShopEditorScreen shop) {
			shop.handleNet(payload);
		} else {
			notifyUnhandled(payload);
		}
	}

	private static void notifyUnhandled(DatapackOpResultPayload payload) {
		var player = Minecraft.getInstance().player;
		if (player == null || payload == null) return;
		if (payload.kind() != DatapackOps.KIND_OK && payload.kind() != DatapackOps.KIND_ERR) return;
		String extra = payload.extra();
		if (extra == null || extra.isEmpty()) return;
		player.sendOverlayMessage(Component.translatable(extra));
	}
}
