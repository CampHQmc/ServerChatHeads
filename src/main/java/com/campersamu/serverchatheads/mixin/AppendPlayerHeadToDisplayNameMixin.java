package com.campersamu.serverchatheads.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.campersamu.serverchatheads.ChatHeadsInit.createHead;
import static com.campersamu.serverchatheads.ChatHeadsInit.shouldModifyDisplayName;

@Mixin(Player.class)
public class AppendPlayerHeadToDisplayNameMixin {

    @Shadow
    @Final
    private GameProfile gameProfile;

    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void serverchatheads$appendHeadIfEnabled(CallbackInfoReturnable<Component> cir) {
        if (shouldModifyDisplayName()) cir.setReturnValue(((MutableComponent) createHead(gameProfile)).append(" ").append(cir.getReturnValue()));
    }

}
