package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Effects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class StatusMixin {
    // TAIL: läuft garantiert auf dem Client-Thread
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void essentials$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        var world = MinecraftClient.getInstance().world;
        if (world == null) return;
        Entity entity = packet.getEntity(world);
        if (entity == null) return;
        if (packet.getStatus() == 35 && entity instanceof LivingEntity living) Effects.totem(living);
        if (packet.getStatus() == 3) {
            Effects.death(entity);
            if (entity instanceof LivingEntity dead) de.patcchy.essentials.Hud.died(dead);
        }
    }

    @Inject(method = "onEntityDamage", at = @At("TAIL"))
    private void essentials$damage(net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket packet, CallbackInfo ci) {
        var client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || packet.sourceCauseId() != client.player.getId()) return;
        Entity target = client.world.getEntityById(packet.entityId());
        if (target != null) Effects.hit(target);
    }
}
