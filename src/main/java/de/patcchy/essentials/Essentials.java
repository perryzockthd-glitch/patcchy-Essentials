package de.patcchy.essentials;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Essentials implements ClientModInitializer {
    static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("patcchy-essentials", "main"));
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.patcchy-essentials.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        openKey = open;

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new MenuScreen());
            if (client.world == null || client.player == null) return;
            Effects.tick(client);

            // Old Attack Visuals: Schlag-Animation beim Essen/Blocken (nur optisch, kein Paket)
            Config c = Config.get;
            var p = client.player;
            if (c.oldAttack && c.swingWhileUsing && p.isUsingItem() && client.options.attackKey.isPressed()
                    && (!p.handSwinging || p.handSwingTicks >= 3)) {
                p.handSwinging = true;
                p.handSwingTicks = -1;
                p.preferredHand = Hand.MAIN_HAND;
            }
        });

        HudElementRegistry.addLast(Identifier.of("patcchy-essentials", "hud"), (ctx, tick) -> Hud.render(ctx));
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(Render::ghosts);
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(Render::blockOutline);
    }
}
