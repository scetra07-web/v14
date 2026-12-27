package de.carve;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.phys.Vec3;

/**
 * A butterfly knife in first person while you hold a sword. It is only drawn when HandMixin really
 * hid the vanilla hand, so you never see both.
 */
public final class Knife {
    private static long hiddenAt;

    public static boolean wanted() {
        Minecraft mc = Minecraft.getInstance();
        return Settings.on("Butterfly Knife") && mc.player != null && mc.options.getCameraType().isFirstPerson()
                && mc.player.getMainHandItem().is(ItemTags.SWORDS);
    }

    public static void hidden() { hiddenAt = System.currentTimeMillis(); }

    static void render(Minecraft mc, float partial, long now) {
        if (!wanted() || now - hiddenAt > 250) return;
        double yaw = Math.toRadians(mc.player.getViewYRot(partial)), pitch = Math.toRadians(mc.player.getViewXRot(partial));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = new Vec3(-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), Math.cos(yaw) * Math.sin(pitch));
        Vec3 forward = mc.player.getViewVector(partial);
        // half the screen height at distance 1, so the knife keeps its place with any FOV
        double half = Math.tan(Math.toRadians(mc.options.fov().get()) / 2), depth = 0.35, unit = half * depth;
        float swing = mc.player.getAttackAnim(partial);
        double stab = Math.sin(swing * Math.PI);
        Vec3 pivot = mc.player.getEyePosition(partial).add(forward.scale(depth))
                .add(right.scale(unit * (0.78 - stab * 0.35))).add(up.scale(unit * (-0.55 + stab * 0.2)));

        // flips once when you attack, otherwise rests with a slight breathing motion
        double base = Math.toRadians(122) + Math.sin(now / 900.0) * 0.04;
        double flip = swing > 0 ? swing * Math.PI * 2 : 0;
        blade(pivot, right, up, unit, base);
        handle(pivot, right, up, unit, base + Math.PI + flip, 0.035);
        handle(pivot, right, up, unit, base + Math.PI - flip * 0.5 + 0.22, -0.035);
        Souls.glowDot(pivot, right, up, unit * 0.025, 0xF0FFFFFF);
    }

    private static Vec3 point(Vec3 pivot, Vec3 right, Vec3 up, double unit, double angle, double along, double across) {
        double c = Math.cos(angle), s = Math.sin(angle);
        return pivot.add(right.scale((c * along - s * across) * unit)).add(up.scale((s * along + c * across) * unit));
    }

    private static void blade(Vec3 p, Vec3 r, Vec3 u, double unit, double angle) {
        Vec3 a = point(p, r, u, unit, angle, 0, 0.05), b = point(p, r, u, unit, angle, 0.62, 0.055);
        Vec3 tip = point(p, r, u, unit, angle, 0.86, -0.01);
        Vec3 c = point(p, r, u, unit, angle, 0.62, -0.05), d = point(p, r, u, unit, angle, 0, -0.04);
        CarveVisuals.quad(a, b, c, d, 0xF0262A36);
        CarveVisuals.quad(b, tip, c, c, 0xF03A4052);
        Gizmos.line(a, b, Settings.wave(0, 255), 2.0f);
        Gizmos.line(b, tip, Settings.wave(0, 255), 2.0f);
        Gizmos.line(tip, c, 0xFFFFFFFF, 1.5f);
        Gizmos.line(c, d, 0xFFFFFFFF, 1.5f);
    }

    private static void handle(Vec3 p, Vec3 r, Vec3 u, double unit, double angle, double offset) {
        CarveVisuals.quad(point(p, r, u, unit, angle, 0, offset + 0.028), point(p, r, u, unit, angle, 0.7, offset + 0.04),
                point(p, r, u, unit, angle, 0.7, offset - 0.04), point(p, r, u, unit, angle, 0, offset - 0.028), 0xF0121318);
        Gizmos.line(point(p, r, u, unit, angle, 0.14, offset), point(p, r, u, unit, angle, 0.55, offset), Settings.wave(1, 255), 4.0f);
    }
}
