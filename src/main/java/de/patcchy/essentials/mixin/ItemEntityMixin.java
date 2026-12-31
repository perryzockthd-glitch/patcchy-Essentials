package de.patcchy.essentials.mixin;

import de.patcchy.essentials.Config;
import de.patcchy.essentials.ScaledState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityMixin {
    @Unique private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void essentials$state(ItemEntity entity, ItemEntityRenderState state, float delta, CallbackInfo ci) {
        Config c = Config.get;
        String id = Registries.ITEM.getId(entity.getStack().getItem()).toString();
        ((ScaledState) state).essentials$setScale(c.itemScale ? c.groundScale * c.groundItems.getOrDefault(id, 1f) : 1f);
    }

    @Inject(method = RENDER, at = @At("HEAD"))
    private void essentials$push(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.push();
        float s = ((ScaledState) state).essentials$getScale();
        matrices.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void essentials$pop(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }
}
