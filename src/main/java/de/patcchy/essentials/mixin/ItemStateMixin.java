package de.patcchy.essentials.mixin;

import de.patcchy.essentials.ScaledState;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.*;

@Mixin(ItemEntityRenderState.class)
public class ItemStateMixin implements ScaledState {
    @Unique private float essentials$scale = 1f;
    public float essentials$getScale() { return essentials$scale; }
    public void essentials$setScale(float scale) { essentials$scale = scale; }
}
