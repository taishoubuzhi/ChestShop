package cn.chestshop.fabric;

import cn.chestshop.PlatformNetwork;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * 服务端安全实现：不引用任何客户端专用类。
 */
public final class PlatformNetworkImpl implements PlatformNetwork.Impl {
	@Override
	public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
		return false;
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}
}
