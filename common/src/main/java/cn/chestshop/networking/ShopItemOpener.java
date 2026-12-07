package cn.chestshop.networking;

import cn.chestshop.client.widget.ShopCompat;
import cn.chestshop.client.widget.ShopData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.BlockHitResult;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ShopItemOpener {
	private ShopItemOpener() {
	}

	public static InteractionResult onUseItem(Player player, InteractionHand hand) {
		return handle(player, hand);
	}

	public static InteractionResult onUseBlock(Player player, InteractionHand hand, BlockHitResult hit) {
		return handle(player, hand);
	}

	private static InteractionResult handle(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		CompoundTag mark = openMark(stack);
		if (mark == null) return InteractionResult.PASS;
		boolean allow = mark.getBoolean("use").orElse(false) && ShopCompat.canPlaceOrUse(stack);
		// 允许放置/使用且未潜行时，交给原版处理。
		if (allow && !player.isSecondaryUseActive()) return InteractionResult.PASS;
		if (!(player.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer sp)) {
			// 客户端只负责阻止原版动作，真正的菜单在服务端打开。
			return InteractionResult.SUCCESS;
		}
		String id = mark.getString("open").orElse("");
		if (!id.matches("[a-z0-9_]{1,24}")) return InteractionResult.PASS;
		ShopData shop = load(level, id);
		if (shop == null) {
			sp.sendSystemMessage(Component.translatable("screen.chestshop.shop_open_item_no_datapack"));
			return InteractionResult.FAIL;
		}
		Component title = ShopCompat.customTitleComponent(shop);
		if (title == null) title = Component.literal(shop.title);
		sp.openMenu(new SimpleMenuProvider(
			(containerId, inventory, p) -> new VirtualShopMenu(containerId, inventory, shop, sp),
			title));
		return InteractionResult.SUCCESS;
	}

	private static CompoundTag openMark(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) return null;
		return data.copyTag().getCompound("chestshop_open").orElse(null);
	}

	private static ShopData load(ServerLevel level, String id) {
		try {
			ResourceManager manager = level.getServer().getResourceManager();
			Optional<Resource> resource = manager.getResource(
				Identifier.fromNamespaceAndPath("chestshop_" + id, "shop.json"));
			if (resource.isEmpty()) return null;
			String json;
			try (InputStream in = resource.get().open()) {
				json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			}
			return ShopCompat.withRegistries(level.registryAccess(), () -> ShopData.fromJson(json));
		} catch (Exception e) {
			return null;
		}
	}
}
