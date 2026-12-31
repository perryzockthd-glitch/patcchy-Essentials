package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Effects;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class AttackMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void essentials$hit(PlayerEntity player, Entity target, CallbackInfo ci) {
        Effects.hit(target);
    }
}
