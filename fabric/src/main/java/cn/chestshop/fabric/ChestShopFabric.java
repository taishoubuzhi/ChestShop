package cn.chestshop.fabric;

import cn.chestshop.PlatformNetwork;
import cn.chestshop.networking.ModMessages;
import cn.chestshop.networking.ShopItemOpener;
import cn.chestshop.networking.payload.DatapackOpPayload;
import cn.chestshop.networking.payload.DatapackOpResultPayload;
import cn.chestshop.networking.payload.ExecuteCommandsPayload;
import cn.chestshop.networking.payload.GiveItemPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ChestShopFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		PlatformNetwork.setImpl(new PlatformNetworkImpl());
		UseItemCallback.EVENT.register((player, world, hand) -> ShopItemOpener.onUseItem(player, hand));
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> ShopItemOpener.onUseBlock(player, hand, hit));
		PayloadTypeRegistry.serverboundPlay().register(GiveItemPayload.TYPE, GiveItemPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ExecuteCommandsPayload.TYPE, ExecuteCommandsPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(DatapackOpPayload.TYPE, DatapackOpPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DatapackOpResultPayload.TYPE, DatapackOpResultPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GiveItemPayload.TYPE, (payload, context) ->
			ModMessages.giveItem(context.player(), payload));
		ServerPlayNetworking.registerGlobalReceiver(ExecuteCommandsPayload.TYPE, (payload, context) ->
			ModMessages.executeCommands(context.player(), payload));
		ServerPlayNetworking.registerGlobalReceiver(DatapackOpPayload.TYPE, (payload, context) ->
			ModMessages.datapackOp(context.player(), payload));
	}
}
