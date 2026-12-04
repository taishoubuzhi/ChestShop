package cn.chestshop.client.widget;

import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

public final class UiTheme {
	private static final Map<EditBox, String> LAST_VALID = new WeakHashMap<>();

	private UiTheme() {}

	public static void setFilter(EditBox box, Predicate<String> predicate) {
		LAST_VALID.put(box, box.getValue());
		box.addFormatter((text, cursor) -> FormattedCharSequence.forward(text, Style.EMPTY));
		box.setResponder(text -> {
			if (predicate.test(text)) {
				LAST_VALID.put(box, text);
				return;
			}
			String previous = LAST_VALID.getOrDefault(box, "");
			if (!previous.equals(text)) {
				box.setValue(previous);
				box.setCursorPosition(previous.length());
			}
		});
	}

	public static final int PANEL_BG = 0xFF1E2024;
	public static final int PANEL_BORDER = 0xFF35393F;
	public static final int HEADER_BG = 0xFF262A31;
	public static final int INPUT_BG = 0xFF141619;
	public static final int INPUT_BORDER = 0xFF3A4048;
	public static final int INPUT_TEXT = 0xFFE6E9ED;
	public static final int LABEL = 0xFFD4D9E0;
	public static final int MUTED = 0xFF8B94A1;
	public static final int ACCENT = 0xFF3A6EA5;
	public static final int SLOT_BG = 0xFF2A2E34;
	public static final int SLOT_INSET = 0xFF1A1C20;
	public static final int PREVIEW_WELL = 0xFF1A1C20;
	public static final int BUTTON_BG = 0xFF2B2F36;
	public static final int BUTTON_HOVER = 0xFF3A404A;
	public static final int BUTTON_DISABLED = 0xFF232529;
	public static final int BUTTON_TEXT = 0xFFE2E6EC;
	public static final int BUTTON_TEXT_DISABLED = 0xFF666D77;
	public static final int LIST_BG = 0xFF181A1E;
	public static final int LIST_HOVER = 0xFF2E333B;
	public static final int LIST_TEXT = 0xFFD4D9E0;
	public static final int LIST_BORDER = 0xFF35393F;
	public static final int HEADER_H = 24;
	public static final int PAD = 10;
	public static final int ICON = 16;
	private static final Identifier REFRESH =
		Identifier.fromNamespaceAndPath("chestshop", "textures/gui/refresh.png");

	public static int cPanelBg() { return PANEL_BG; }
	public static int cPanelBorder() { return PANEL_BORDER; }
	public static int cHeaderBg() { return HEADER_BG; }
	public static int cInputBg() { return INPUT_BG; }
	public static int cInputBorder() { return INPUT_BORDER; }
	public static int cInputText() { return INPUT_TEXT; }
	public static int cLabel() { return LABEL; }
	public static int cMuted() { return MUTED; }
	public static int cAccent() { return ACCENT; }
	public static int cPreviewWell() { return PREVIEW_WELL; }
	public static int cButtonBg() { return BUTTON_BG; }
	public static int cButtonHover() { return BUTTON_HOVER; }
	public static int cButtonDisabled() { return BUTTON_DISABLED; }
	public static int cButtonText() { return BUTTON_TEXT; }
	public static int cButtonTextDisabled() { return BUTTON_TEXT_DISABLED; }
	public static int cListBg() { return LIST_BG; }
	public static int cListHover() { return LIST_HOVER; }
	public static int cListText() { return LIST_TEXT; }
	public static int cListBorder() { return LIST_BORDER; }
	public static int cHeaderTitle() { return 0xFFF0E9DD; }
	public static int cButtonEdge() { return 0xFF3A4048; }
	public static int cScrollTrack() { return SLOT_BG; }
	public static int cScrollThumb() { return 0xFF5A6270; }
	public static int cFocus() { return ACCENT; }
	public static int cInputWellBorder(boolean focused) { return focused ? cFocus() : INPUT_BORDER; }

	public static void drawPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, cPanelBg());
		hLine(g, x, y, w, cPanelBorder());
		hLine(g, x, y + h - 1, w, cPanelBorder());
		vLine(g, x, y, h, cPanelBorder());
		vLine(g, x + w - 1, y, h, cPanelBorder());
		hLine(g, x + 1, y + 1, w - 2, 0xFF3A3F47);
		vLine(g, x + 1, y + 1, h - 2, 0xFF3A3F47);
	}

	public static void drawHeader(GuiGraphicsExtractor g, Font font, Component title, int x, int y, int w) {
		g.fill(x + 1, y + 1, x + w - 1, y + HEADER_H, cHeaderBg());
		g.fill(x + 1, y + HEADER_H - 1, x + w - 1, y + HEADER_H, PANEL_BORDER);
		g.centeredText(font, title, x + w / 2, y + 8, cHeaderTitle());
	}

	public static int headerIconX(int panelX, int panelW) {
		return panelX + panelW - 5 - ICON;
	}

	public static int headerIconY(int panelY) {
		return panelY + (HEADER_H - ICON) / 2;
	}

	public static boolean hitIcon(int x, int y, double mx, double my) {
		return mx >= x && mx < x + ICON && my >= y && my < y + ICON;
	}

	public static void playClick() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	public static boolean inFooterBar(double mx, double my, int left, int top, int width, int height, int footerH) {
		return mx >= left && mx < left + width && my >= top + height - footerH && my < top + height;
	}

	public static boolean clickWidgets(double mx, double my, int button, AbstractWidget... widgets) {
		for (AbstractWidget w : widgets) {
			if (w != null && w.visible && w.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(mx, my, new net.minecraft.client.input.MouseButtonInfo(button, 0)), false)) return true;
		}
		return false;
	}

	public static boolean consumeRefreshClick(int x, int y, double mx, double my, Runnable onReset) {
		if (!hitIcon(x, y, mx, my)) return false;
		playClick();
		onReset.run();
		return true;
	}

	public static void drawRefreshIcon(GuiGraphicsExtractor g, int x, int y, boolean hovered) {
		if (hovered) fillDisc(g, x, y, ICON, 0x3DFFFFFF);
		float t = hovered ? 1.0F : 0.68F;
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(0.5F, 0.5F);
		g.blit(REFRESH, 0, 0, 32, 32, 0.0F, 0.0F, 1.0F, 1.0F);
		g.pose().popMatrix();
	}

	private static void fillDisc(GuiGraphicsExtractor g, int x, int y, int size, int color) {
		float mid = (size - 1) * 0.5F;
		float r2 = mid * mid;
		for (int iy = 0; iy < size; iy++) {
			float dy = iy - mid;
			int start = -1;
			for (int ix = 0; ix <= size; ix++) {
				float dx = ix - mid;
				boolean in = ix < size && dx * dx + dy * dy <= r2;
				if (in && start < 0) {
					start = ix;
				} else if (!in && start >= 0) {
					g.fill(x + start, y + iy, x + ix, y + iy + 1, color);
					start = -1;
				}
			}
		}
	}

	public static void drawSlot(GuiGraphicsExtractor g, int x, int y) {
		drawSlot(g, x, y, 18);
	}

	public static void drawSlot(GuiGraphicsExtractor g, int x, int y, int size) {
		g.fill(x, y, x + size, y + size, SLOT_BG);
		g.fill(x, y, x + size - 1, y + size - 1, SLOT_INSET);
		g.fill(x + 1, y + 1, x + size - 1, y + size - 1, SLOT_BG);
		g.fill(x + 1, y + 1, x + size - 2, y + size - 2, SLOT_INSET);
	}

	public static void drawSlotBox(GuiGraphicsExtractor g, int x, int y, int size) {
		g.fill(x, y, x + size, y + size, SLOT_BG);
		g.fill(x + 1, y + 1, x + size - 1, y + size - 1, SLOT_INSET);
	}

	public static void drawPreviewFrame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, cPreviewWell());
		hLine(g, x, y, w, cPanelBorder());
		hLine(g, x, y + h - 1, w, cPanelBorder());
		vLine(g, x, y, h, cPanelBorder());
		vLine(g, x + w - 1, y, h, cPanelBorder());
	}

	public static void label(GuiGraphicsExtractor g, Font font, String cn, int x, int y) {
		g.text(font, cn, x, y, cLabel(), false);
	}

	public static void label(GuiGraphicsExtractor g, Font font, Component cn, int x, int y) {
		g.text(font, cn, x, y, cLabel(), false);
	}

	public static void muted(GuiGraphicsExtractor g, Font font, String text, int x, int y) {
		g.text(font, text, x, y, cMuted(), false);
	}

	public static void clipLabel(GuiGraphicsExtractor g, Font font, String text, int x, int y, int maxW, int color) {
		if (text == null) return;
		String ell = "...";
		String shown = text;
		if (font.width(shown) > maxW) {
			shown = font.plainSubstrByWidth(text, Math.max(8, maxW - font.width(ell))) + ell;
		}
		g.text(font, shown, x, y, color, false);
	}

	public static final int INSERT_CARET_H = 7;

	public static void fillInsertCaret(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
		if (x2 != x1 + 1 || y2 - y1 <= INSERT_CARET_H) {
			g.fill(x1, y1, x2, y2, color);
			return;
		}
		int top = (y1 + y2 - INSERT_CARET_H) / 2;
		g.fill(x1, top, x2, top + INSERT_CARET_H, color);
	}

	public static void fillInsertCaret(GuiGraphicsExtractor g, RenderType type, int x1, int y1, int x2, int y2, int color) {
		fillInsertCaret(g, x1, y1, x2, y2, color);
	}

	public static void strokeInputWell(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean focused) {
		int border = cInputWellBorder(focused);
		hLine(g, x - 1, y - 1, w + 2, border);
		hLine(g, x - 1, y + h, w + 2, border);
		vLine(g, x - 1, y - 1, h + 2, border);
		vLine(g, x + w, y - 1, h + 2, border);
	}

	public static void drawInputWell(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean focused) {
		int border = cInputWellBorder(focused);
		g.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
		g.fill(x, y, x + w, y + h, cInputBg());
	}

	public static void drawScrollBar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll) {
		drawScrollBar(g, x, y, h, scroll, maxScroll, 4);
	}

	public static void drawThinScrollBar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll) {
		drawThinScrollBar(g, x, y, h, scroll, maxScroll, false);
	}

	public static void drawThinScrollBar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll, boolean hot) {
		drawScrollBar(g, x, y, h, scroll, maxScroll, 3, hot);
	}

	public static void drawScrollBar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll, int barW) {
		drawScrollBar(g, x, y, h, scroll, maxScroll, barW, false);
	}

	public static void drawScrollBar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll, int barW, boolean hot) {
		if (maxScroll <= 0) return;
		int thumbH = thumbHeight(h, maxScroll);
		int thumbY = thumbTop(y, h, scroll, maxScroll);
		g.fill(x, y, x + barW, y + h, hot ? 0xFF4A5058 : cScrollTrack());
		g.fill(x, thumbY, x + barW, thumbY + thumbH, cScrollThumb());
	}


	public static void drawButton(GuiGraphicsExtractor g, Font font, Component label, int x, int y, int w, int h, boolean hovered, boolean active) {
		drawButton(g, font, label, x, y, w, h, hovered, active, false, false);
	}

	public static void drawButton(GuiGraphicsExtractor g, Font font, Component label, int x, int y, int w, int h, boolean hovered, boolean active, boolean primary) {
		drawButton(g, font, label, x, y, w, h, hovered, active, primary, false);
	}

	public static void drawButton(GuiGraphicsExtractor g, Font font, Component label, int x, int y, int w, int h, boolean hovered, boolean active, boolean primary, boolean focused) {
		int bg;
		int color;
		if (!active) {
			bg = cButtonDisabled();
			color = cButtonTextDisabled();
		} else if (primary) {
			bg = hovered ? 0xFF4F87C3 : ACCENT;
			color = 0xFFFFFFFF;
		} else {
			bg = hovered ? cButtonHover() : cButtonBg();
			color = cButtonText();
		}
		g.fill(x, y, x + w, y + h, bg);
		int light = focused ? 0xFFFFFFFF : 0xFF4A5058;
		int dark = 0xFF141518;
		hLine(g, x, y, w, light);
		vLine(g, x, y, h, light);
		hLine(g, x, y + h - 1, w, dark);
		vLine(g, x + w - 1, y, h, dark);
		g.centeredText(font, label, x + w / 2, y + (h - 8) / 2, color);
	}

	public static int thumbHeight(int h, int maxScroll) {
		if (maxScroll <= 0 || h <= 0) return Math.max(h, 10);
		float ratio = (float) h / (h + maxScroll);
		return Math.max(10, (int) (h * ratio));
	}

	public static int thumbTop(int y, int h, int scroll, int maxScroll) {
		int thumbH = thumbHeight(h, maxScroll);
		if (maxScroll <= 0) return y;
		return y + (int) ((h - thumbH) * ((float) scroll / maxScroll));
	}

	public static boolean hitScrollBar(int x, int y, int h, double mx, double my) {
		return mx >= x - 2 && mx < x + 8 && my >= y && my < y + h;
	}

	public static boolean hitThumb(int x, int y, int h, int scroll, int maxScroll, double mx, double my) {
		if (!hitScrollBar(x, y, h, mx, my) || maxScroll <= 0) return false;
		int thumbH = thumbHeight(h, maxScroll);
		int ty = thumbTop(y, h, scroll, maxScroll);
		return my >= ty && my < ty + thumbH;
	}

	public static double grabOffset(int y, int h, int scroll, int maxScroll, double my) {
		int thumbH = thumbHeight(h, maxScroll);
		double off = my - thumbTop(y, h, scroll, maxScroll);
		if (off < 0) off = 0;
		if (off > thumbH) off = thumbH;
		return off;
	}

	public static int scrollAt(int y, int h, int maxScroll, double my) {
		return scrollAtGrab(y, h, maxScroll, my, thumbHeight(h, maxScroll) / 2.0);
	}

	public static int scrollAtGrab(int y, int h, int maxScroll, double my, double grabFromThumbTop) {
		if (maxScroll <= 0 || h <= 1) return 0;
		int thumbH = thumbHeight(h, maxScroll);
		int travel = h - thumbH;
		if (travel <= 0) return 0;
		double t = (my - y - grabFromThumbTop) / (double) travel;
		if (t < 0) t = 0;
		if (t > 1) t = 1;
		return (int) Math.round(t * maxScroll);
	}

	public static final class ScrollClick {
		public final int scroll;
		public final double grab;
		public ScrollClick(int scroll, double grab) {
			this.scroll = scroll;
			this.grab = grab;
		}
	}

	public static ScrollClick clickBar(int x, int y, int h, int scroll, int maxScroll, double mx, double my) {
		if (maxScroll <= 0 || !hitScrollBar(x, y, h, mx, my)) return null;
		if (hitThumb(x, y, h, scroll, maxScroll, mx, my)) {
			return new ScrollClick(scroll, grabOffset(y, h, scroll, maxScroll, my));
		}
		return new ScrollClick(scrollAt(y, h, maxScroll, my), thumbHeight(h, maxScroll) / 2.0);
	}

	public static void drawThinHScrollBar(GuiGraphicsExtractor g, int x, int y, int w, int scroll, int maxScroll) {
		if (maxScroll <= 0 || w <= 0) return;
		int thumbW = thumbHeight(w, maxScroll);
		int thumbX = thumbTop(x, w, scroll, maxScroll);
		g.fill(x, y, x + w, y + 3, cScrollTrack());
		g.fill(thumbX, y, thumbX + thumbW, y + 3, cScrollThumb());
	}

	public static boolean hitHScrollBar(int x, int y, int w, double mx, double my) {
		return mx >= x && mx < x + w && my >= y - 2 && my < y + 8;
	}

	public static ScrollClick clickHBar(int x, int y, int w, int scroll, int maxScroll, double mx, double my) {
		if (maxScroll <= 0 || !hitHScrollBar(x, y, w, mx, my)) return null;
		int thumbW = thumbHeight(w, maxScroll);
		int tx = thumbTop(x, w, scroll, maxScroll);
		if (mx >= tx && mx < tx + thumbW) {
			return new ScrollClick(scroll, grabOffset(x, w, scroll, maxScroll, mx));
		}
		return new ScrollClick(scrollAt(x, w, maxScroll, mx), thumbW / 2.0);
	}
	public static void pushOverlay(GuiGraphicsExtractor g) {
		g.pose().pushMatrix();
		g.pose().translate(0.0F, 0.0F);
	}

	public static void popOverlay(GuiGraphicsExtractor g) {
		g.pose().popMatrix();
	}
	private static void hLine(GuiGraphicsExtractor g, int x, int y, int w, int color) {
		g.fill(x, y, x + w, y + 1, color);
	}

	private static void vLine(GuiGraphicsExtractor g, int x, int y, int h, int color) {
		g.fill(x, y, x + 1, y + h, color);
	}
}
