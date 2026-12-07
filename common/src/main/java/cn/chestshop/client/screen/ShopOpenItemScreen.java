package cn.chestshop.client.screen;

import cn.chestshop.client.EditorAccess;
import cn.chestshop.client.widget.ShopCompat;
import cn.chestshop.client.widget.ShopData;
import cn.chestshop.client.widget.ThemedEditBox;
import cn.chestshop.client.widget.UiTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ShopOpenItemScreen extends Screen {
	private static final int PAD = 12;

	private final Screen parent;
	private final ShopData shop;
	private EditBox nameField;
	private EditBox loreField;
	private Button heldBtn;
	private Button glintBtn;
	private Button unbreakableBtn;
	private Button actionBtn;
	private Button giveBtn;
	private Button backBtn;
	private int leftPos;
	private int topPos;
	private int panelW;
	private int panelH;
	private Component status = Component.empty();

	public ShopOpenItemScreen(Screen parent, ShopData shop) {
		super(Component.translatable("screen.chestshop.shop_open_item_title"));
		this.parent = parent;
		this.shop = shop;
	}

	@Override
	protected void init() {
		if (!shop.openItemNameSet) {
			shop.openItemName = shop.title;
			shop.openItemNameSet = true;
		}
		if (!shop.openItemLoreSet) {
			shop.openItemLore = Component.translatable("screen.chestshop.shop_open_item_lore").getString();
			shop.openItemLoreSet = true;
		}
		panelW = Math.min(this.width - 20, 420);
		panelH = 240;
		leftPos = (this.width - panelW) / 2;
		topPos = Math.max(8, (this.height - panelH) / 2);
		int leftX = leftPos + PAD;
		int leftW = 120;
		int rightX = leftX + leftW + 10;
		int rightW = panelW - PAD * 2 - leftW - 10;
		int contentY = topPos + UiTheme.HEADER_H + 8;

		nameField = new ThemedEditBox(font, rightX, contentY + 12, rightW, 16,
			Component.translatable("screen.chestshop.shop_open_item_name_hint"));
		nameField.setMaxLength(64);
		nameField.setValue(shop.openItemName);
		nameField.setResponder(value -> shop.openItemName = value);
		addRenderableWidget(nameField);

		loreField = new ThemedEditBox(font, rightX, contentY + 48, rightW, 16,
			Component.translatable("screen.chestshop.shop_open_item_lore_hint"));
		loreField.setMaxLength(256);
		loreField.setValue(shop.openItemLore);
		loreField.setResponder(value -> shop.openItemLore = value);
		addRenderableWidget(loreField);

		heldBtn = addRenderableWidget(Button.builder(
			Component.translatable("screen.chestshop.shop_open_item_use_held"),
			b -> takeHeld()).bounds(leftX, contentY + 58, leftW, 18).build());
		glintBtn = addRenderableWidget(Button.builder(Component.empty(), b -> toggleGlint())
			.bounds(leftX, contentY + 80, leftW, 18).build());
		unbreakableBtn = addRenderableWidget(Button.builder(Component.empty(), b -> toggleUnbreakable())
			.bounds(leftX, contentY + 102, leftW, 18).build());
		actionBtn = addRenderableWidget(Button.builder(Component.empty(), b -> toggleAction())
			.bounds(leftX, contentY + 124, leftW, 18).build());

		int footerY = topPos + panelH - 32;
		int backW = 80;
		int giveW = 100;
		backBtn = addRenderableWidget(Button.builder(
			Component.translatable("screen.chestshop.shop_open_item_back"),
			b -> onClose()).bounds(leftPos + panelW - PAD - backW, footerY, backW, 20).build());
		giveBtn = addRenderableWidget(Button.builder(
			Component.translatable("screen.chestshop.shop_open_item_give"),
			b -> give()).bounds(backBtn.getX() - 6 - giveW, footerY, giveW, 20).build());
		refreshLabels();
	}

	private void takeHeld() {
		var player = minecraft == null ? null : minecraft.player;
		if (player == null) return;
		ItemStack held = player.getMainHandItem();
		shop.openItem = held.isEmpty() ? ItemStack.EMPTY : held.copyWithCount(1);
		status = Component.translatable("screen.chestshop.shop_open_item_held_set");
		refreshLabels();
	}

	private void toggleGlint() {
		shop.openItemGlint = !shop.openItemGlint;
		refreshLabels();
	}

	private void toggleUnbreakable() {
		shop.openItemUnbreakable = !shop.openItemUnbreakable;
		refreshLabels();
	}

	private void toggleAction() {
		shop.openItemUsable = !shop.openItemUsable;
		refreshLabels();
	}

	private ItemStack previewStack() {
		return shop.openItem.isEmpty() ? new ItemStack(Items.CHEST) : shop.openItem;
	}

	private void refreshLabels() {
		if (glintBtn != null) {
			glintBtn.setMessage(Component.translatable("screen.chestshop."
				+ (shop.openItemGlint ? "shop_open_item_glint_on" : "shop_open_item_glint_off")));
		}
		if (unbreakableBtn != null) {
			unbreakableBtn.setMessage(Component.translatable("screen.chestshop."
				+ (shop.openItemUnbreakable ? "shop_open_item_unbreakable_on" : "shop_open_item_unbreakable_off")));
		}
		boolean canAct = ShopCompat.canPlaceOrUse(previewStack());
		if (!canAct) shop.openItemUsable = false;
		if (actionBtn != null) {
			actionBtn.visible = canAct;
			actionBtn.active = canAct;
			actionBtn.setMessage(Component.translatable("screen.chestshop."
				+ (shop.openItemUsable ? "shop_open_item_usable_on" : "shop_open_item_usable_off")));
		}
	}

	private void give() {
		if (!ShopData.validId(shop.id)) {
			status = Component.translatable("screen.chestshop.shop_need_id");
			return;
		}
		shop.openItemEnabled = true;
		boolean given = EditorAccess.giveItem(ShopCompat.openItemStack(shop));
		status = Component.translatable(given
			? "screen.chestshop.shop_open_item_given"
			: "screen.chestshop.need_op");
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(g, mouseX, mouseY, partialTick);
		UiTheme.drawPanel(g, leftPos, topPos, panelW, panelH);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		UiTheme.drawHeader(g, font, this.title, leftPos, topPos, panelW);
		int leftX = leftPos + PAD;
		int leftW = 120;
		int rightX = leftX + leftW + 10;
		int contentY = topPos + UiTheme.HEADER_H + 8;
		g.fill(leftX + leftW + 4, contentY, leftX + leftW + 5, topPos + panelH - 40, UiTheme.cPanelBorder());
		UiTheme.label(g, font, Component.translatable("screen.chestshop.shop_open_item_preview"), leftX, contentY);
		ItemStack preview = ShopCompat.openItemStack(shop);
		UiTheme.drawSlot(g, leftX, contentY + 12, 18);
		g.item(preview, leftX + 1, contentY + 13);
		UiTheme.clipLabel(g, font, preview.getHoverName().getString(), leftX, contentY + 34, leftW, UiTheme.cMuted());
		UiTheme.label(g, font, Component.translatable("screen.chestshop.shop_open_item_name"), rightX, contentY);
		UiTheme.label(g, font, Component.translatable("screen.chestshop.shop_open_item_lore_label"), rightX, contentY + 36);
		int footerY = topPos + panelH - 32;
		if (!status.getString().isEmpty()) {
			int statusW = Math.max(16, giveBtn.getX() - 6 - leftX);
			UiTheme.clipLabel(g, font, status.getString(), leftX, footerY + 6, statusW, UiTheme.cMuted());
		}
	}

	@Override
	public void onClose() {
		if (minecraft != null) minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
