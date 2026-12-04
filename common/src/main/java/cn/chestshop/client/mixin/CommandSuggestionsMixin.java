package cn.chestshop.client.mixin;

import cn.chestshop.client.widget.CommandSuggestionHost;
import com.mojang.brigadier.ParseResults;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {

	@Shadow @Final private EditBox input;
	@Shadow @Final private Font font;
	@Shadow @Final private int fillColor;
	@Shadow @Final private List<FormattedCharSequence> commandUsage;
	@Shadow private int commandUsagePosition;
	@Shadow private int commandUsageWidth;
	@Shadow private ParseResults<net.minecraft.client.multiplayer.ClientSuggestionProvider> currentParse;
	@Shadow private CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> pendingSuggestions;

	@Inject(method = "setAllowSuggestions", at = @At("RETURN"))
	private void chestshop$clearWhenDisabled(boolean allow, CallbackInfo ci) {
		if (allow || !(Minecraft.getInstance().gui.screen() instanceof CommandSuggestionHost)) return;
		currentParse = null;
		pendingSuggestions = null;
		commandUsage.clear();
	}

	@Inject(method = "extractUsage", at = @At("HEAD"), cancellable = true)
	private void chestshop$usageInEditor(GuiGraphicsExtractor g, CallbackInfo ci) {
		if (!(Minecraft.getInstance().gui.screen() instanceof CommandSuggestionHost ed)) return;
		ci.cancel();
		ed.renderCommandUsage(g, commandUsage, commandUsagePosition, commandUsageWidth, fillColor, font, input);
	}
}
