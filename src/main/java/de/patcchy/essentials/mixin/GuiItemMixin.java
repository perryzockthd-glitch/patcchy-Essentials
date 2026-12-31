package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public class GuiItemMixin {
    @Unique private static final String DRAW = "drawItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;III)V";

    @Inject(method = DRAW, at = @At("HEAD"))
    private void essentials$push(LivingEntity entity, World world, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        var matrices = ((DrawContext) (Object) this).getMatrices();
        matrices.pushMatrix();
        Config c = Config.get;
        if (!c.itemScale || stack.isEmpty()
                || de.patcchy.essentials.MenuScreen.drawingIcons) return;
        float s = c.guiScale * c.guiItems.getOrDefault(Registries.ITEM.getId(stack.getItem()).toString(), 1f);
        matrices.translate(x + 8, y + 8);
        matrices.scale(s, s);
        matrices.translate(-x - 8, -y - 8);
    }

    @Inject(method = DRAW, at = @At("RETURN"))
    private void essentials$pop(LivingEntity entity, World world, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        ((DrawContext) (Object) this).getMatrices().popMatrix();
    }
}
