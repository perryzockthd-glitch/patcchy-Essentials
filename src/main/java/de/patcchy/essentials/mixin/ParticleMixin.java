package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    // Ersetzt die Vanilla-Totem-Partikel durch die eingefärbten
    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V", at = @At("HEAD"), cancellable = true)
    private void essentials$totem(Entity entity, ParticleEffect effect, int age, CallbackInfo ci) {
        if (Config.get.totem && Config.get.totemParticles && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING
                && entity != MinecraftClient.getInstance().player) ci.cancel();
    }
}
