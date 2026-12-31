package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Shadow private ItemStack mainHand;
    @Shadow private float equipProgressMainHand;

    @Inject(method = "updateHeldItems", at = @At("TAIL"))
    private void essentials$noDip(CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (player != null && Config.get.oldAttack && Config.get.noDip
                && ItemStack.areItemsEqual(mainHand, player.getMainHandStack())) equipProgressMainHand = 1f;
    }
}
