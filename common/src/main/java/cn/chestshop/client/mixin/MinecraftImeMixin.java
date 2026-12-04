package cn.chestshop.client.mixin;

import cn.chestshop.client.widget.ImeCaret;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MinecraftImeMixin {

	@Unique
	private boolean chestshop$inOurScreen;

	@Inject(method = "setScreen", at = @At("RETURN"))
	private void chestshop$enableIme(Screen screen, CallbackInfo ci) {
		Screen now = ((Gui) (Object) this).screen();
		boolean ours = now != null && now.getClass().getName().startsWith("cn.chestshop");
		if (ours) {
			ImeCaret.setEnabled(true);
		} else if (now == null && chestshop$inOurScreen) {
			ImeCaret.setEnabled(false);
		}
		chestshop$inOurScreen = ours;
	}
}
