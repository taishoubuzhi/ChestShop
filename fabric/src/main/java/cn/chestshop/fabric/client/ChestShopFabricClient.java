package cn.chestshop.fabric.client;

import cn.chestshop.PlatformNetwork;
import cn.chestshop.client.ChestShopClient;
import cn.chestshop.client.DatapackNet;
import cn.chestshop.networking.payload.DatapackOpResultPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ChestShopFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PlatformNetwork.setImpl(new ClientPlatformNetworkImpl());
		ChestShopClient.KEY_MAPPINGS.forEach(KeyMappingHelper::registerKeyMapping);
		ClientPlayNetworking.registerGlobalReceiver(DatapackOpResultPayload.TYPE, (payload, context) ->
			context.client().execute(() -> DatapackNet.dispatch(payload)));
		ClientTickEvents.END_CLIENT_TICK.register(client -> ChestShopClient.tick());
	}
}
