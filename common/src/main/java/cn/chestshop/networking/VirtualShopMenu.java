package cn.chestshop.networking;

import cn.chestshop.client.widget.ShopData;
import cn.chestshop.client.widget.SectionText;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 纯虚拟商店菜单：不放置任何真实方块/方块实体。
 * 槽位内容由 shop.json 生成，点击逻辑在服务端处理。
 */
public final class VirtualShopMenu extends ChestMenu {
	private final ShopData shop;
	private final SimpleContainer container;
	private final ServerPlayer player;
	private final int rows;
	private int page;
	private final Map<Integer, Integer> cycles = new HashMap<>();
	private final Map<Integer, Integer> selects = new HashMap<>();

	public VirtualShopMenu(int id, Inventory inventory, ShopData shop, ServerPlayer player) {
		super(shop.large() ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3,
			id, inventory, new SimpleContainer((shop.large() ? 6 : 3) * 9), shop.large() ? 6 : 3);
		this.container = (SimpleContainer) getContainer();
		this.shop = shop;
		this.player = player;
		this.rows = shop.large() ? 6 : 3;
		rebuild();
	}

	private int key(int index) {
		return page * 100 + index;
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player clicked) {
		if (slotId >= 0 && slotId < rows * 9) {
			if (clicked instanceof ServerPlayer sp) handle(slotId, sp);
			return;
		}
		super.clicked(slotId, button, input, clicked);
	}

	private void handle(int index, ServerPlayer sp) {
		if (page < 0 || page >= shop.pages.size()) return;
		ShopData.Slot[] slots = shop.pages.get(page);
		if (index < 0 || index >= shop.size() || index >= slots.length) return;
		ShopData.Slot slot = slots[index];
		if (!slot.shown() || (shop.lockHidden && shop.isHidden(index))) return;
		switch (slot.type) {
			case ShopData.SELL, ShopData.BUY -> trade(slot, index, sp);
			case ShopData.NAV -> {
				page = Math.max(0, Math.min(shop.pages.size() - 1, shop.target(page, slot)));
				rebuild();
			}
			case ShopData.CYCLE -> {
				List<ShopData.Option> options = options(slot);
				int current = cycles.getOrDefault(key(index), 0);
				cycles.put(key(index), options.isEmpty() ? 0 : (current + 1) % options.size());
				rebuild();
			}
			case ShopData.SELECT -> {
				boolean selected = selected(index, slot);
				int value = selected ? 0 : 1;
				if (slot.group > 0) {
					for (int i = 0; i < shop.size(); i++) {
						ShopData.Slot other = slots[i];
						if (other.type == ShopData.SELECT && other.group == slot.group) selects.put(key(i), 0);
					}
				}
				selects.put(key(index), value);
				rebuild();
			}
			case ShopData.RESET -> {
				cycles.clear();
				selects.clear();
				rebuild();
			}
			case ShopData.ACTION -> run(slot.command);
			default -> {
			}
		}
		if (shop.sound) sp.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.8F, 1.2F);
	}

	private void rebuild() {
		container.clearContent();
		if (page < 0 || page >= shop.pages.size()) return;
		ShopData.Slot[] slots = shop.pages.get(page);
		for (int i = 0; i < shop.size() && i < rows * 9; i++) {
			container.setItem(i, display(i, slots[i]));
		}
	}

	private ItemStack display(int index, ShopData.Slot slot) {
		if (!slot.shown() || (shop.lockHidden && shop.isHidden(index))) return ItemStack.EMPTY;
		ItemStack base = baseItem(index, slot);
		if (base.isEmpty()) return ItemStack.EMPTY;
		ItemStack stack = base.copyWithCount(ShopData.clampCount(base, baseCount(index, slot)));
		List<Component> lore = new ArrayList<>();
		switch (slot.type) {
			case ShopData.SELL -> {
				lore.add(priceLine(true, slot));
				lore.add(Component.translatable("screen.chestshop.shop_lore_buy")
					.withStyle(plain(ChatFormatting.GREEN).withUnderlined(true)));
			}
			case ShopData.BUY -> {
				lore.add(priceLine(false, slot));
				lore.add(Component.translatable("screen.chestshop.shop_lore_sell")
					.withStyle(plain(ChatFormatting.GREEN).withUnderlined(true)));
			}
			case ShopData.CYCLE -> {
				List<ShopData.Option> options = options(slot);
				int current = cycles.getOrDefault(key(index), 0);
				for (int k = 0; k < options.size(); k++) {
					String label = optionName(options.get(k));
					lore.add(Component.literal((k == current ? "\u25b6 " : "  ") + label)
						.withStyle(k == current ? plain(ChatFormatting.GREEN) : plain(ChatFormatting.GRAY)));
				}
				lore.add(Component.translatable("screen.chestshop.shop_lore_cycle")
					.withStyle(plain(ChatFormatting.YELLOW)));
			}
			case ShopData.SELECT -> {
				boolean on = selected(index, slot);
				String key = slot.group > 0
					? (on ? "screen.chestshop.shop_lore_select_on" : "screen.chestshop.shop_lore_select_off")
					: (on ? "screen.chestshop.shop_lore_toggle_on" : "screen.chestshop.shop_lore_toggle_off");
				lore.add(Component.translatable(key)
					.withStyle(on ? plain(ChatFormatting.GREEN) : plain(ChatFormatting.GRAY)));
				if (on) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			}
			case ShopData.ACTION -> lore.add(Component.translatable("screen.chestshop.shop_lore_action")
				.withStyle(plain(ChatFormatting.AQUA)));
			case ShopData.RESET -> lore.add(Component.translatable("screen.chestshop.shop_lore_reset")
				.withStyle(plain(ChatFormatting.GOLD)));
			default -> {
			}
		}
		if (!lore.isEmpty()) {
			List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
			lines.addAll(lore);
			stack.set(DataComponents.LORE, new ItemLore(lines));
		}
		return stack;
	}

	private ItemStack baseItem(int index, ShopData.Slot slot) {
		if (slot.type == ShopData.CYCLE) {
			List<ShopData.Option> options = options(slot);
			if (!options.isEmpty()) {
				ShopData.Option option = options.get(cycles.getOrDefault(key(index), 0) % options.size());
				if (!option.item.isEmpty()) return option.item;
			}
		}
		return slot.item;
	}

	private int baseCount(int index, ShopData.Slot slot) {
		if (slot.type == ShopData.CYCLE) {
			List<ShopData.Option> options = options(slot);
			if (!options.isEmpty()) {
				ShopData.Option option = options.get(cycles.getOrDefault(key(index), 0) % options.size());
				return option.count;
			}
		}
		return slot.count;
	}

	private Component priceLine(boolean sell, ShopData.Slot slot) {
		MutableComponent out = Component.translatable(sell ? "screen.chestshop.shop_lore_price" : "screen.chestshop.shop_lore_pays")
			.withStyle(plain(sell ? ChatFormatting.RED : ChatFormatting.GOLD));
		for (int i = 0; i < slot.prices.size(); i++) {
			if (i > 0) out.append(Component.literal(" + ").withStyle(plain(ChatFormatting.WHITE)));
			out.append(priceText(slot.prices.get(i))
				.withStyle(plain(i % 2 == 0 ? ChatFormatting.GREEN : ChatFormatting.AQUA)));
		}
		return out;
	}

	private static Style plain(ChatFormatting color) {
		return Style.EMPTY.withItalic(false).withColor(color);
	}

	private MutableComponent priceText(ShopData.Price price) {
		if (price.type == ShopData.PRICE_XP) {
			return Component.translatable("screen.chestshop.shop_levels", price.amount);
		}
		if (price.type == ShopData.PRICE_SCORE) {
			return Component.literal(price.objective + " * " + price.amount);
		}
		return Component.empty().append(price.item.getHoverName()).append(" * " + price.amount);
	}

	private void trade(ShopData.Slot slot, int index, ServerPlayer sp) {
		ShopData.Price goods = goods(index, slot);
		boolean sell = slot.type == ShopData.SELL;
		List<ShopData.Price> pay = sell ? slot.prices : List.of(goods);
		List<ShopData.Price> gain = sell ? List.of(goods) : slot.prices;
		if (!canPay(sp, pay)) {
			message(sp, shop.failText, "screen.chestshop.shop_fail_default", ChatFormatting.RED);
			return;
		}
		pay(sp, pay);
		gain(sp, gain);
		run(slot.command);
		message(sp, shop.okText, "screen.chestshop.shop_ok_default", ChatFormatting.GREEN);
		rebuild();
	}

	private ShopData.Price goods(int index, ShopData.Slot slot) {
		ShopData.Price price = new ShopData.Price();
		price.type = ShopData.PRICE_ITEM;
		price.item = baseItem(index, slot);
		price.amount = Math.max(1, baseCount(index, slot));
		return price;
	}

	private boolean canPay(ServerPlayer sp, List<ShopData.Price> prices) {
		for (ShopData.Price price : prices) {
			if (price.type == ShopData.PRICE_ITEM) {
				if (count(sp, price.item) < price.amount) return false;
			} else if (price.type == ShopData.PRICE_XP) {
				if (sp.experienceLevel < price.amount) return false;
			} else if (price.type == ShopData.PRICE_SCORE) {
				ScoreAccess score = score(sp, price.objective);
				if (score == null || score.get() < price.amount) return false;
			}
		}
		return true;
	}

	private void pay(ServerPlayer sp, List<ShopData.Price> prices) {
		for (ShopData.Price price : prices) {
			if (price.type == ShopData.PRICE_ITEM) {
				remove(sp, price.item, price.amount);
			} else if (price.type == ShopData.PRICE_XP) {
				sp.giveExperienceLevels(-price.amount);
			} else if (price.type == ShopData.PRICE_SCORE) {
				ScoreAccess score = score(sp, price.objective);
				if (score != null) score.set(score.get() - price.amount);
			}
		}
	}

	private void gain(ServerPlayer sp, List<ShopData.Price> prices) {
		for (ShopData.Price price : prices) {
			if (price.type == ShopData.PRICE_ITEM) {
				ItemStack stack = price.item.copyWithCount(Math.max(1, price.amount));
				sp.getInventory().add(stack);
				if (!stack.isEmpty()) sp.drop(stack, false);
			} else if (price.type == ShopData.PRICE_XP) {
				sp.giveExperienceLevels(price.amount);
			} else if (price.type == ShopData.PRICE_SCORE) {
				ScoreAccess score = score(sp, price.objective);
				if (score != null) score.set(score.get() + price.amount);
			}
		}
	}

	private int count(ServerPlayer sp, ItemStack target) {
		int total = 0;
		for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
			ItemStack stack = sp.getInventory().getItem(i);
			if (matches(stack, target)) total += stack.getCount();
		}
		return total;
	}

	private void remove(ServerPlayer sp, ItemStack target, int amount) {
		int left = amount;
		for (int i = 0; i < sp.getInventory().getContainerSize() && left > 0; i++) {
			ItemStack stack = sp.getInventory().getItem(i);
			if (!matches(stack, target)) continue;
			int take = Math.min(left, stack.getCount());
			stack.shrink(take);
			left -= take;
			if (stack.isEmpty()) sp.getInventory().setItem(i, ItemStack.EMPTY);
		}
	}

	private boolean matches(ItemStack stack, ItemStack target) {
		if (stack.isEmpty() || target.isEmpty()) return false;
		return shop.strict ? ItemStack.isSameItemSameComponents(stack, target) : stack.is(target.getItem());
	}

	private ScoreAccess score(ServerPlayer sp, String objectiveName) {
		Scoreboard board = sp.level().getScoreboard();
		Objective objective = board.getObjective(objectiveName);
		if (objective == null) return null;
		ScoreHolder holder = ScoreHolder.forNameOnly(sp.getScoreboardName());
		return board.getOrCreatePlayerScore(holder, objective);
	}

	private void run(String command) {
		if (command == null || command.isBlank()) return;
		MinecraftServer server = player.level().getServer();
		if (server != null) {
			// 与数据包函数保持一致：商店命令由服务端执行，普通玩家也能触发。
			server.getCommands().performPrefixedCommand(
				player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS), command);
		}
	}

	private void message(ServerPlayer sp, String text, String fallback, ChatFormatting color) {
		if (text != null && !text.isBlank()) {
			sp.sendOverlayMessage(SectionText.toComponent(text, Style.EMPTY.withColor(color)));
		} else {
			sp.sendOverlayMessage(Component.translatable(fallback));
		}
	}

	private List<ShopData.Option> options(ShopData.Slot slot) {
		if (!slot.options.isEmpty()) return slot.options;
		ShopData.Option option = new ShopData.Option();
		option.item = slot.item;
		option.count = slot.count;
		option.label = slot.item.getHoverName().getString();
		option.command = slot.command;
		return List.of(option);
	}

	private String optionName(ShopData.Option option) {
		if (option.label != null && !option.label.isBlank()) return option.label;
		return option.item.getHoverName().getString();
	}

	private boolean selected(int index, ShopData.Slot slot) {
		Integer value = selects.get(key(index));
		return value == null ? slot.defaultOn : value != 0;
	}
}
