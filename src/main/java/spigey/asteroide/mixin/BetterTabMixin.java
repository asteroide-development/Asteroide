package spigey.asteroide.mixin;

import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.BetterTab;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;import spigey.asteroide.modules.RTCSettingsModule;
import spigey.asteroide.utils.UsernameHash;

@Mixin(value = BetterTab.class, remap = false)
public class BetterTabMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void modifyPlayerName(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        final RTCSettingsModule rtc = Modules.get().get(RTCSettingsModule.class);
        if(!checkOnline(entry.getProfile().getName()) || !rtc.disableIcon.get()) return;
        cir.setReturnValue(Text.empty().append("\uE429 ").append(cir.getReturnValue()));
    }

    private boolean checkOnline(String username){
        return UsernameHash.isOnline(username.replaceAll("§[a-z0-9]", ""));
    }
}
