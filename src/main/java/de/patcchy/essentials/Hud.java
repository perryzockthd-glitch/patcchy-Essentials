package de.patcchy.essentials;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import java.util.*;

public final class Hud {
    private static final Map<UUID, Integer> POPS = new HashMap<>();

    static void pop(LivingEntity e) {
        var player = MinecraftClient.getInstance().player;
        if (!Config.get.totem || !Config.get.popCounter || player == null || e == player) return;
        int n = POPS.merge(e.getUuid(), 1, Integer::sum);
        player.sendMessage(Text.literal("§d" + e.getName().getString() + " §fTotem-Pop §e#" + n), true);
    }

    public static void died(LivingEntity e) { POPS.remove(e.getUuid()); }

    static void render(DrawContext ctx) {
        Config c = Config.get;
        var client = MinecraftClient.getInstance();
        var player = client.player;
        if (!c.hud || player == null || client.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        if (c.hudFps) lines.add(client.getCurrentFps() + " FPS");
        if (c.hudPing && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) lines.add(entry.getLatency() + " ms");
        }
        if (c.hudCoords) lines.add((int) Math.floor(player.getX()) + " / " + (int) Math.floor(player.getY())
                + " / " + (int) Math.floor(player.getZ()));
        int y = 6;
        for (String s : lines) {
            int x = c.hudRight ? ctx.getScaledWindowWidth() - client.textRenderer.getWidth(s) - 6 : 6;
            ctx.fill(x - 3, y - 2, x + client.textRenderer.getWidth(s) + 3, y + 10, 0x90000000);
            ctx.drawTextWithShadow(client.textRenderer, s, x, y, 0xFFFFFFFF);
            y += 13;
        }

        int x = c.hudRight ? ctx.getScaledWindowWidth() - 60 : 6;
        if (c.hudTotems) {
            int count = 0;
            var inv = player.getInventory();
            for (int i = 0; i < inv.size(); i++)
                if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count += inv.getStack(i).getCount();
            item(ctx, new ItemStack(Items.TOTEM_OF_UNDYING), x, y, "x" + count, count < 2 ? 0xFFFF5555 : 0xFFFFFFFF);
            y += 18;
        }
        if (c.hudArmor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isEmpty() || !stack.isDamageable()) continue;
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                item(ctx, stack, x, y, percent + "%", percent < 25 ? 0xFFFF5555 : 0xFFFFFFFF);
                y += 18;
            }
        }
    }

    private static void item(DrawContext ctx, ItemStack stack, int x, int y, String label, int color) {
        MenuScreen.drawingIcons = true;
        ctx.drawItem(stack, x, y);
        MenuScreen.drawingIcons = false;
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + 20, y + 4, color);
    }
}
