package de.patcchy.essentials;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import java.util.*;

public final class Effects {
    public static final String[] MAZE = {"Schockwelle", "Spirale", "Nova", "Säule", "Einschlag"};
    public static final String[] KILL = {"Blitz", "Schockwelle", "Spirale", "Explosion", "Seelen", "Herzen", "Feuerwerk", "Säule", "Zufall"};

    private static final class Fx {
        final int style, color; final Vec3d pos; final float radius; int age;
        Fx(int style, int color, Vec3d pos, float radius) { this.style = style; this.color = color; this.pos = pos; this.radius = radius; }
    }

    /** Momentaufnahme der Pose beim Totem-Pop. */
    public static final class Ghost {
        public Vec3d pos; public float bodyYaw, headYaw, pitch, limbPos, limbAmp, swing;
        public boolean sneaking, using; public long until;
    }

    /** Von der Mod selbst gezeichnete Schockwelle (unabhängig von Partikel-Einstellungen). */
    public record Wave(Vec3d pos, float radius, long start) {}
    public static final List<Wave> WAVES = new ArrayList<>();

    private static final List<Fx> ACTIVE = new ArrayList<>();
    public static final List<Ghost> GHOSTS = new ArrayList<>();
    private static final Map<Integer, Long> HITS = new HashMap<>();
    private static Object lastWorld;
    private static long lastMaze;

    private static int lastTarget;

    public static void hit(Entity target) {
        if (!(target instanceof LivingEntity living) || living.isDead()) return;
        long now = System.currentTimeMillis();
        // Klick und Server-Meldung desselben Treffers nur einmal zählen
        if (target.getId() == lastTarget && now - HITS.getOrDefault(target.getId(), 0L) < 450) return;
        lastTarget = target.getId();
        HITS.values().removeIf(t -> now - t > 5000);
        HITS.put(target.getId(), now);
        Config c = Config.get;
        var player = MinecraftClient.getInstance().player;
        if (!c.maze || player == null || now - lastMaze < 150) return;
        if (c.maceOnly && !player.getMainHandStack().isOf(Items.MACE)) return;
        lastMaze = now;
        boolean smash = player.getMainHandStack().isOf(Items.MACE) && player.fallDistance > 1.5;
        mace(pos(target), smash);
    }

    private static void mace(Vec3d at, boolean smash) {
        Config c = Config.get;
        float radius = c.mazeRadius * (smash ? 1.7f : 1f);
        WAVES.add(new Wave(at, radius, System.currentTimeMillis()));
        ACTIVE.add(new Fx((int) c.mazeStyle, Config.rgb(c.mazeHue, c.mazeSat), at, radius));
        if (smash) ACTIVE.add(new Fx(0, Config.rgb(c.mazeHue, c.mazeSat), at, radius * 1.3f));
        if (c.maceSound) sound(smash ? "item.mace.smash_ground_heavy" : "item.mace.smash_ground", 0.7f);
    }

    private static void sound(String id, float volume) {
        var world = MinecraftClient.getInstance().world;
        if (world != null) world.playSoundClient(SoundEvent.of(Identifier.of("minecraft", id)), SoundCategory.PLAYERS, volume, 1f);
    }

    /** "Testen"-Button: Effekt 4 Blöcke vor dem Spieler abspielen. */
    public static void preview(int module) {
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;
        double yaw = Math.toRadians(player.getYaw());
        Vec3d at = pos(player).add(-Math.sin(yaw) * 4, 0, Math.cos(yaw) * 4);
        if (module == 0) mace(at, false);
        else kill(at);
    }

    public static void totem(LivingEntity e) {
        Hud.pop(e);
        Config c = Config.get;
        if (!c.totem || e == MinecraftClient.getInstance().player) return;
        if (c.totemParticles) {
            int color = Config.rgb(c.totemHue, c.totemSat);
            ACTIVE.add(new Fx(2, color, pos(e), 2.5f));
            ACTIVE.add(new Fx(1, color, pos(e), 1f));
        }
        if (c.totemOutline) {
            Ghost g = new Ghost();
            g.pos = pos(e);
            g.bodyYaw = e.bodyYaw;
            g.headYaw = e.headYaw;
            g.pitch = e.getPitch();
            g.limbPos = e.limbAnimator.getAnimationProgress(1f);
            g.limbAmp = e.limbAnimator.getAmplitude(1f);
            g.swing = e.handSwingProgress;
            g.sneaking = e.isSneaking();
            g.using = e.isUsingItem();
            g.until = System.currentTimeMillis() + (long) (c.outlineSeconds * 1000);
            GHOSTS.add(g);
        }
    }

    public static void death(Entity e) {
        Long hitAt = HITS.remove(e.getId());
        Config c = Config.get;
        if (!c.killFx || hitAt == null || System.currentTimeMillis() - hitAt > 5000) return;
        kill(pos(e));
    }

    private static void kill(Vec3d at) {
        Config c = Config.get;
        int style = (int) c.killStyle, random = KILL.length - 1;
        if (style == random) style = new Random().nextInt(random);
        MinecraftClient client = MinecraftClient.getInstance();
        if (style == 0 && client.world != null) {
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, client.world);
            bolt.setPosition(at.x, at.y, at.z);
            bolt.setCosmetic(true);
            client.world.addEntity(bolt);
        }
        // Blitz und Schockwelle nutzen den Ring, Säule ist Animation 3
        int fx = style <= 1 ? 0 : style == 2 ? 1 : style == 7 ? 3 : style + 10;
        ACTIVE.add(new Fx(fx, Config.rgb(c.killHue, c.killSat), at, 3.5f));
        if (c.killSound) sound("entity.player.levelup", 0.6f);
    }

    private static Vec3d pos(Entity e) { return new Vec3d(e.getX(), e.getY(), e.getZ()); }

    static void tick(MinecraftClient client) {
        if (lastWorld != client.world) { ACTIVE.clear(); WAVES.clear(); GHOSTS.clear(); HITS.clear(); lastWorld = client.world; }
        WAVES.removeIf(w -> System.currentTimeMillis() - w.start() > 600);
        GHOSTS.removeIf(g -> System.currentTimeMillis() > g.until);
        for (Iterator<Fx> it = ACTIVE.iterator(); it.hasNext(); ) {
            Fx f = it.next();
            spawn(client, f);
            if (++f.age >= 10) it.remove();
        }
    }

    private static void spawn(MinecraftClient client, Fx f) {
        var dust = new DustParticleEffect(f.color, 1.2f);
        double t = f.age / 10.0, x = f.pos.x, y = f.pos.y, z = f.pos.z;
        switch (f.style) {
            case 0 -> { // Ring, der sich ausbreitet
                double r = 0.3 + t * f.radius;
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI / 24;
                    add(client, dust, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r);
                    if (i % 4 == 0) add(client, dust, x + Math.cos(a) * r * 0.6, y + 1.0, z + Math.sin(a) * r * 0.6);
                }
            }
            case 1 -> { // Doppelspirale
                for (int i = 0; i < 8; i++) {
                    double h = (f.age + i / 8.0) / 10.0, a = h * Math.PI * 4;
                    for (int s = 0; s < 2; s++)
                        add(client, dust, x + Math.cos(a + s * Math.PI), y + h * 2.2, z + Math.sin(a + s * Math.PI));
                }
            }
            case 2 -> { // Nova: Kugel
                if (f.age % 2 != 0) return;
                double r = 0.3 + t * f.radius;
                for (int i = 0; i < 60; i++) {
                    double py = 1 - 2 * (i + 0.5) / 60, q = Math.sqrt(1 - py * py), a = i * 2.39996;
                    add(client, dust, x + Math.cos(a) * q * r, y + 1 + py * r, z + Math.sin(a) * q * r);
                }
            }
            case 3 -> { // Säule
                for (int i = 0; i < 24; i++) {
                    double a = i * 0.8 + f.age * 0.6, h = i / 6.0;
                    add(client, dust, x + Math.cos(a) * 0.5, y + h, z + Math.sin(a) * 0.5);
                }
            }
            case 4 -> { // Einschlag: Strahlen am Boden
                double r = 0.4 + t * f.radius;
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI / 5;
                    for (int k = 0; k < 4; k++)
                        add(client, dust, x + Math.cos(a) * (r - k * 0.2), y + 0.1 + (3 - k) * t * 0.5, z + Math.sin(a) * (r - k * 0.2));
                }
            }
            case 13 -> { if (f.age == 0) add(client, ParticleTypes.EXPLOSION_EMITTER, x, y + 1, z); }
            case 14 -> scatter(client, ParticleTypes.SOUL, x, y, z, 5);
            case 15 -> scatter(client, ParticleTypes.HEART, x, y, z, 3);
            default -> { if (f.age < 3) scatter(client, ParticleTypes.FIREWORK, x, y + 1, z, 30); }
        }
    }

    private static void scatter(MinecraftClient client, ParticleEffect p, double x, double y, double z, int n) {
        for (int i = 0; i < n; i++)
            add(client, p, x + Math.random() - 0.5, y + Math.random() * 1.8, z + Math.random() - 0.5);
    }

    private static void add(MinecraftClient client, ParticleEffect p, double x, double y, double z) {
        client.world.addParticleClient(p, true, true, x, y, z, 0, 0.02, 0);
    }
}
