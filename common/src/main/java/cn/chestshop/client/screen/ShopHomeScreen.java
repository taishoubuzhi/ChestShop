package cn.chestshop.client.screen;

import cn.chestshop.client.DatapackNet;
import cn.chestshop.client.widget.ShopPack;
import cn.chestshop.client.widget.ShopRecents;
import cn.chestshop.client.widget.UiTheme;
import cn.chestshop.networking.DatapackOps;
import cn.chestshop.networking.payload.DatapackOpResultPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ShopHomeScreen extends Screen {
	private static final String K = "screen.chestshop.";
	private static final int ROW_H = 18;
	private static final int BTN_H = 20;
	private static final int NEW_W = 92;

	private final List<String> shops = new ArrayList<>();
	private int leftPos;
	private int topPos;
	private int panelW;
	private int panelH;
	private int actionY;
	private int listTitleY;
	private int listTop;
	private int listH;
	private int listRows;
	private int shopScroll;
	private boolean treeLoaded;
	private boolean requested;
	private Button newBtn;
	private Button refreshBtn;
	private Component status = Component.empty();

	public ShopHomeScreen() {
		super(Component.translatable(K + "home_title"));
	}

	@Override
	protected void init() {
		layout();
		int newW = NEW_W;
		int refreshW = 64;
		newBtn = this.addRenderableWidget(Button.builder(Component.translatable(K + "home_new"), b -> openEditor(null))
			.bounds(leftPos + UiTheme.PAD, actionY, newW, BTN_H).build());
		refreshBtn = this.addRenderableWidget(Button.builder(Component.translatable(K + "home_refresh"), b -> requestList())
			.bounds(leftPos + UiTheme.PAD + newW + 6, actionY, refreshW, BTN_H).build());
		if (!requested) {
			requested = true;
			requestList();
		}
	}

	private void layout() {
		panelW = Mth.clamp(this.width - 32, 260, 340);
		int innerW = panelW - UiTheme.PAD * 2;
		int visible = shops.isEmpty() ? 1 : Math.min(8, shops.size());
		listRows = visible;
		listH = shops.isEmpty() ? 36 : visible * ROW_H;
		panelH = UiTheme.HEADER_H + UiTheme.PAD + BTN_H + 8 + 11 + listH + 6 + 10 + UiTheme.PAD;
		leftPos = (this.width - panelW) / 2;
		topPos = Math.max(8, (this.height - panelH) / 2);
		actionY = topPos + UiTheme.HEADER_H + UiTheme.PAD;
		listTitleY = actionY + BTN_H + 8;
		listTop = listTitleY + 11;
		shopScroll = Mth.clamp(shopScroll, 0, maxScroll());
		placeButtons();
	}

	private void placeButtons() {
		if (newBtn == null || refreshBtn == null) return;
		newBtn.setPosition(leftPos + UiTheme.PAD, actionY);
		refreshBtn.setPosition(leftPos + UiTheme.PAD + NEW_W + 6, actionY);
	}

	private int maxScroll() {
		return Math.max(0, shops.size() - listRows);
	}

	private void requestList() {
		status = Component.translatable(K + "home_loading");
		DatapackNet.send(DatapackOps.LIST, "", "");
	}

	public void handleNet(DatapackOpResultPayload payload) {
		if (payload == null) return;
		if (payload.kind() == DatapackOps.KIND_TREE) {
			String extra = payload.extra() == null ? "" : payload.extra();
			shops.clear();
			shops.addAll(ShopRecents.ordered(ShopPack.shopIds(extra)));
			treeLoaded = true;
			status = Component.empty();
			layout();
			shopScroll = Mth.clamp(shopScroll, 0, maxScroll());
		} else if (payload.kind() == DatapackOps.KIND_ERR) {
			String extra = payload.extra() == null ? "" : payload.extra();
			status = Component.translatable(extra.isEmpty() ? K + "file_op_failed" : extra);
		}
	}

	private void openEditor(String id) {
		if (this.minecraft == null) return;
		UiTheme.playClick();
		if (id == null) this.minecraft.gui.setScreen(new ShopEditorScreen());
		else this.minecraft.gui.setScreen(new ShopEditorScreen(id));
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
		String title = Component.translatable(K + (hasRecent() ? "home_recent" : "home_all")).getString();
		UiTheme.label(g, font, title, leftPos + UiTheme.PAD, listTitleY);
		int x0 = leftPos + UiTheme.PAD;
		int x1 = leftPos + panelW - UiTheme.PAD;
		if (shops.isEmpty()) {
			if (treeLoaded) {
				UiTheme.clipLabel(g, font, Component.translatable(K + "home_empty").getString(), x0 + 2, listTop + 12, x1 - x0 - 4, UiTheme.cMuted());
			} else {
				UiTheme.clipLabel(g, font, status.getString(), x0 + 2, listTop + 12, x1 - x0 - 4, UiTheme.cMuted());
			}
			return;
		}
		int rowW = x1 - x0;
		for (int i = 0; i < listRows && i + shopScroll < shops.size(); i++) {
			String id = shops.get(i + shopScroll);
			int y = listTop + i * ROW_H;
			boolean hover = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + ROW_H;
			if (hover) {
				g.fill(x0, y, x1, y + ROW_H, UiTheme.cListHover());
				g.fill(x0, y, x0 + 1, y + ROW_H, UiTheme.cAccent());
			}
			g.item(new ItemStack(Items.CHEST), x0 + 2, y + 1);
			UiTheme.clipLabel(g, font, id, x0 + 22, y + 5, rowW - 26, UiTheme.cListText());
		}
		UiTheme.drawThinScrollBar(g, x1 - 3, listTop, listH, shopScroll, maxScroll());
		UiTheme.clipLabel(g, font, Component.translatable(K + "home_hint").getString(), x0, listTop + listH + 6, rowW, UiTheme.cMuted());
	}

	private boolean hasRecent() {
		List<String> recents = ShopRecents.list();
		for (String id : shops) {
			if (recents.contains(id)) return true;
		}
		return false;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mouseX = event.x();
		double mouseY = event.y();
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		int x0 = leftPos + UiTheme.PAD;
		int x1 = leftPos + panelW - UiTheme.PAD;
		if (mouseX >= x0 && mouseX < x1 && mouseY >= listTop && mouseY < listTop + listH && !shops.isEmpty()) {
			int idx = (int) ((mouseY - listTop) / ROW_H) + shopScroll;
			if (idx >= 0 && idx < shops.size()) {
				openEditor(shops.get(idx));
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (maxScroll() > 0) {
			if (scrollY < 0) shopScroll = Math.min(maxScroll(), shopScroll + 1);
			else if (scrollY > 0) shopScroll = Math.max(0, shopScroll - 1);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
