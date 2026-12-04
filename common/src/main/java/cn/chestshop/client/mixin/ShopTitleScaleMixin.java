package cn.chestshop.client.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public abstract class ShopTitleScaleMixin {

	@Shadow
	protected int imageWidth;

	@Redirect(method = "extractLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V", ordinal = 0))
	private void chestshop$scaleShopTitle(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int color, boolean shadow) {
		String raw = text.getString();
		if (!raw.startsWith("\uE003")) {
			g.text(font, text, x, y, color, shadow);
			return;
		}
		Component prefix = null;
		MutableComponent body = Component.empty();
		for (Component sibling : text.getSiblings()) {
			String value = sibling.getString();
			if (value.equals("\uE003")) continue;
			if (value.equals("\uE000\uE001\uE002")) {
				prefix = sibling;
				continue;
			}
			if (!value.isEmpty()) body.append(sibling.copy());
		}
		if (prefix != null) {
			g.text(font, prefix, x, y, color, false);
			x += 8;
		}
		if (body.getString().isEmpty()) return;
		int maxWidth = Math.max(8, this.imageWidth - x - 8);
		int width = font.width(body);
		float scale = width > maxWidth ? (float) maxWidth / width : 1.0F;
		g.pose().pushMatrix();
		g.pose().translate((float) x, (float) y);
		g.pose().scale(scale, scale);
		g.text(font, body, 0, 0, color, shadow);
		g.pose().popMatrix();
	}
}
