package cn.chestshop.client.widget;

import com.google.gson.JsonElement;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorStandItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class ShopCompat {
	private static final ThreadLocal<HolderLookup.Provider> REGISTRY_OVERRIDE = new ThreadLocal<>();

	public static <T> T withRegistries(HolderLookup.Provider registries, java.util.function.Supplier<T> action) {
		HolderLookup.Provider old = REGISTRY_OVERRIDE.get();
		REGISTRY_OVERRIDE.set(registries);
		try {
			return action.get();
		} finally {
			if (old == null) REGISTRY_OVERRIDE.remove();
			else REGISTRY_OVERRIDE.set(old);
		}
	}
	public static final String META = "{\n  \"pack\": {\n    \"min_format\": 107,\n    \"max_format\": 107,\n    \"description\": \"箱子商店\"\n  }\n}\n";
	public static final String FUNCTIONS = "function";
	public static final String FUNCTION_TAGS = "tags/function";
	public static final String BLOCK_TAGS = "tags/block";
	public static final String BOXES = "{\n  \"values\": [\n    \"minecraft:chest\",\n    \"minecraft:trapped_chest\",\n    \"minecraft:barrel\",\n    \"#minecraft:shulker_boxes\",\n    \"minecraft:ender_chest\"\n  ]\n}\n";
	public static final String BIG = "{\n  \"values\": [\n    \"minecraft:chest\",\n    \"minecraft:trapped_chest\"\n  ]\n}\n";
	public static final String ICON_NBT = "components:{\"minecraft:custom_data\":{chestshop:{}}}";
	public static final String RETURNED_ITEM = "{Item:{id:\"minecraft:stone\",count:1},Tags:[\"chestshop.ret\"]}";
	public static final String CLEAR_NAME = "execute if data block ~ ~ ~ CustomName run data modify block ~ ~ ~ CustomName set value \"\"";
	public static final String DROPPED = "execute as @e[type=minecraft:item] if items entity @s contents *[minecraft:custom_data~{chestshop:{}}] run function chestshop:dropped";

	private ShopCompat() {}

	public static String anyIcon() {
		return "*[minecraft:custom_data~{chestshop:{}}]";
	}

	public static String shopIcon(String shop) {
		return "*[minecraft:custom_data~{chestshop:{s:\"" + shop + "\"}}]";
	}

	public static String pageIcon(String shop, int page) {
		return "*[minecraft:custom_data~{chestshop:{s:\"" + shop + "\",p:" + page + "}}]";
	}

	public static String slotIcon(String shop, int page, int slot, ItemStack icon) {
		return "*[minecraft:custom_data~{chestshop:{s:\"" + shop + "\",p:" + page + ",i:" + slot + "}}]";
	}

	public static String occupied(int slot) {
		return "if items block ~ ~ ~ container." + slot + " *";
	}

	public static String missing(int slot, String icon) {
		return "unless items block ~ ~ ~ container." + slot + " " + icon;
	}

	public static String enderOccupied(int slot) {
		return "if items entity @s enderchest." + slot + " *";
	}

	public static String enderMissing(int slot, String icon) {
		return "unless items entity @s enderchest." + slot + " " + icon;
	}

	public static String enderIcon(int slot) {
		return "if items entity @s enderchest." + slot + " " + anyIcon();
	}

	public static void globalFiles(Collection<String> shops, Map<String, String> out) {
	}

	public static void shopFiles(String shop, List<ItemStack> icons, Map<String, String> out) {
	}

	public static ItemStack icon(ItemStack item, int count, List<Component> lore, String shop, int page, int slot) {
		ItemStack stack = item.copyWithCount(count);
		if (!lore.isEmpty()) {
			List<Component> lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
			lines.addAll(lore);
			stack.set(DataComponents.LORE, new ItemLore(lines));
		}
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			CompoundTag mark = new CompoundTag();
			mark.putString("s", shop);
			mark.putInt("p", page);
			mark.putInt("i", slot);
			tag.put("chestshop", mark);
		});
		return stack;
	}

	public static ItemStack withGlint(ItemStack item) {
		ItemStack copy = item.copy();
		copy.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return copy;
	}

	public static boolean canPlaceOrUse(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return false;
		Item item = stack.getItem();
		if (item instanceof BlockItem || item instanceof ProjectileItem || item instanceof BucketItem
			|| item instanceof SpawnEggItem || item instanceof BoatItem || item instanceof MinecartItem
			|| item instanceof ArmorStandItem || item instanceof NameTagItem || item instanceof LeadItem
			|| item instanceof BoneMealItem || item instanceof ShearsItem || item instanceof FlintAndSteelItem
			|| item instanceof HoeItem || item instanceof ShovelItem || item instanceof AxeItem
			|| item instanceof BowItem || item instanceof CrossbowItem || item instanceof TridentItem
			|| item instanceof ShieldItem || item instanceof SpyglassItem || item instanceof EnderEyeItem
			|| item instanceof WrittenBookItem || item instanceof FireworkRocketItem
			|| item instanceof InstrumentItem || item instanceof BundleItem) {
			return true;
		}
		return stack.has(DataComponents.FOOD) || stack.has(DataComponents.CONSUMABLE)
			|| stack.has(DataComponents.EQUIPPABLE) || stack.has(DataComponents.USE_REMAINDER);
	}

	public static ItemStack filler() {
		ItemStack stack = new ItemStack(Items.STAINED_GLASS_PANE.gray());
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
		return stack;
	}

	public static ItemStack blankIcon(int cmd, String shop, int page, int slot) {
		ItemStack stack = new ItemStack(Items.STAINED_GLASS_PANE.lightGray());
		stack.set(DataComponents.MAX_STACK_SIZE, 1);
		stack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, new java.util.LinkedHashSet<>()));
		if (cmd > 0) stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of((float) cmd), List.of(), List.of(), List.of()));
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			CompoundTag mark = new CompoundTag();
			mark.putString("s", shop);
			mark.putInt("p", page);
			mark.putInt("i", slot);
			tag.put("chestshop", mark);
		});
		return stack;
	}

	private static final char TITLE_MARKER = '\uE003';
	private static final Identifier TITLE_MARKER_FONT = Identifier.fromNamespaceAndPath("chestshop", "chestshop_marker");

	private static Component titleMarker() {
		return Component.literal(String.valueOf(TITLE_MARKER))
			.withStyle(Style.EMPTY.withFont(new FontDescription.Resource(TITLE_MARKER_FONT)).withColor(0xFFFFFF).withItalic(false));
	}

	public static ItemStack openItemStack(ShopData shop) {
		ItemStack stack = shop.openItem.isEmpty() ? new ItemStack(Items.CHEST) : shop.openItem.copyWithCount(1);
		stack.set(DataComponents.MAX_STACK_SIZE, 1);
		Component name;
		boolean setName = true;
		if (shop.openItemNameSet) {
			if (!shop.openItemName.isBlank()) {
				name = SectionText.toComponent(shop.openItemName, Style.EMPTY);
			} else {
				name = null;
				setName = false;
				stack.remove(DataComponents.CUSTOM_NAME);
			}
		} else {
			name = stack.get(DataComponents.CUSTOM_NAME);
			if (name == null) {
				name = shop.title.isBlank()
					? Component.translatable("screen.chestshop.shop_open_item_default")
					: SectionText.toComponent(shop.title, Style.EMPTY);
			}
		}
		if (setName) stack.set(DataComponents.CUSTOM_NAME, name);
		if (shop.openItemLoreSet) {
			if (shop.openItemLore.isBlank()) {
				stack.remove(DataComponents.LORE);
			} else {
				List<Component> lore = new ArrayList<>();
				for (String line : shop.openItemLore.replace("\\n", "\n").split("[\\n|]")) {
					if (!line.isBlank()) lore.add(SectionText.toComponent(line.trim(), Style.EMPTY));
				}
				stack.set(DataComponents.LORE, new ItemLore(lore));
			}
		} else {
			List<Component> lore = new ArrayList<>();
			if (!shop.title.isBlank()) lore.add(SectionText.toComponent(shop.title, Style.EMPTY.withColor(0xAAAAAA)));
			lore.add(Component.translatable("screen.chestshop.shop_open_item_lore").withStyle(Style.EMPTY.withColor(0x808080)));
			stack.set(DataComponents.LORE, new ItemLore(lore));
		}
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, shop.openItemGlint);
		if (shop.openItemUnbreakable) stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
		else stack.remove(DataComponents.UNBREAKABLE);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			CompoundTag mark = new CompoundTag();
			mark.putString("open", shop.id);
			mark.putBoolean("big", shop.large());
			mark.putInt("rows", shop.size() / 9);
			mark.putBoolean("use", shop.openItemUsable);
			tag.put("chestshop_open", mark);
		});
		return stack;
	}

	public static Component customTitleComponent(ShopData shop) {
		Identifier fontId = shop.guiFont == null || shop.guiFont.isBlank() ? null : Identifier.tryParse(shop.guiFont);
		if (fontId == null && shop.title.isBlank()) return null;
		MutableComponent out = Component.empty();
		out.append(titleMarker());
		if (fontId != null) {
			out.append(Component.literal("\uE000\uE001\uE002")
				.withStyle(Style.EMPTY.withFont(new FontDescription.Resource(fontId)).withColor(0xFFFFFF).withItalic(false)));
		}
		if (!shop.title.isBlank()) {
			Style titleStyle = fontId == null
				? Style.EMPTY
				: Style.EMPTY.withFont(FontDescription.DEFAULT).withColor(0x404040).withItalic(false);
			out.append(SectionText.toComponent(shop.title, titleStyle));
		}
		return out;
	}

	public static boolean sameItem(ItemStack a, ItemStack b) {
		return ItemStack.isSameItemSameComponents(a, b);
	}

	public static String itemArg(ItemStack stack) {
		return GiveCommands.item(stack, null, true);
	}

	public static String payArg(ItemStack stack, boolean strict) {
		if (!strict) return GiveCommands.item(stack, null);
		String arg = GiveCommands.strict(stack);
		return arg != null && matches(arg, stack) ? arg : null;
	}

	private static boolean matches(String predicate, ItemStack stack) {
		var connection = Minecraft.getInstance().getConnection();
		if (connection == null) return true;
		try {
			CommandBuildContext context = CommandBuildContext.simple(connection.registryAccess(), connection.enabledFeatures());
			return ItemPredicateArgument.itemPredicate(context).parse(new StringReader(predicate)).test(stack);
		} catch (Exception e) {
			return false;
		}
	}

	public static String textArg(Component text) {
		Minecraft mc = Minecraft.getInstance();
		RegistryAccess regs = mc.level != null ? mc.level.registryAccess() : RegistryAccess.EMPTY;
		DynamicOps<JsonElement> ops = regs.createSerializationContext(JsonOps.INSTANCE);
		return ComponentSerialization.CODEC.encodeStart(ops, text).getOrThrow().toString();
	}

	public static String nameNbt(Component text) {
		try {
			Tag tag = ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, text).getOrThrow();
			return GiveCommands.snbt(tag);
		} catch (RuntimeException e) {
			return "\"" + text.getString().replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
		}
	}

	public static String stackSnbt(ItemStack stack, HolderLookup.Provider registries) {
		if (stack == null || stack.isEmpty() || registries == null) return "";
		try {
			DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
			return GiveCommands.snbt(ItemStack.CODEC.encodeStart(ops, stack.copyWithCount(1)).getOrThrow());
		} catch (RuntimeException e) {
			return "";
		}
	}

	public static String stackSnbt(ItemStack stack) {
		HolderLookup.Provider override = REGISTRY_OVERRIDE.get();
		if (override != null) return stackSnbt(stack, override);
		Minecraft mc = Minecraft.getInstance();
		if (stack == null || stack.isEmpty() || mc.level == null) return "";
		try {
			DynamicOps<Tag> ops = mc.level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			return GiveCommands.snbt(ItemStack.CODEC.encodeStart(ops, stack.copyWithCount(1)).getOrThrow());
		} catch (RuntimeException e) {
			return "";
		}
	}

	public static ItemStack stackFromSnbt(String snbt, HolderLookup.Provider registries) {
		if (snbt == null || snbt.isEmpty() || registries == null) return ItemStack.EMPTY;
		try {
			DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
			return ItemStack.CODEC.parse(ops, TagParser.parseCompoundFully(snbt)).result().orElse(ItemStack.EMPTY);
		} catch (Exception e) {
			return ItemStack.EMPTY;
		}
	}

	public static ItemStack stackFromSnbt(String snbt) {
		HolderLookup.Provider override = REGISTRY_OVERRIDE.get();
		if (override != null) return stackFromSnbt(snbt, override);
		Minecraft mc = Minecraft.getInstance();
		if (snbt == null || snbt.isEmpty() || mc.level == null) return ItemStack.EMPTY;
		try {
			DynamicOps<Tag> ops = mc.level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			return ItemStack.CODEC.parse(ops, TagParser.parseCompoundFully(snbt)).result().orElse(ItemStack.EMPTY);
		} catch (Exception e) {
			return ItemStack.EMPTY;
		}
	}
}
