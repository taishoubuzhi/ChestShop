package cn.chestshop;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PlatformNetwork {
	private static Impl impl;

	private PlatformNetwork() {
	}

	public static void setImpl(Impl implementation) {
		impl = implementation;
	}

	public static boolean canSendToServer(CustomPacketPayload.Type<?> type) {
		return impl != null && impl.canSendToServer(type);
	}

	public static void sendToServer(CustomPacketPayload payload) {
		if (impl != null) impl.sendToServer(payload);
	}

	public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		if (impl != null) impl.sendToPlayer(player, payload);
	}

	public interface Impl {
		boolean canSendToServer(CustomPacketPayload.Type<?> type);

		void sendToServer(CustomPacketPayload payload);

		void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
	}
}
