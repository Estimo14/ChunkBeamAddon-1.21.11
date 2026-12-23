
package com.example.addon.modules;

import com.example.addon.AddonTemplate;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public class ChunkBeam extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Double> radius = sgGeneral.add(
        new DoubleSetting.Builder()
            .name("radius")
            .description("Radius of the circular marker.")
            .defaultValue(11.0)
            .range(2.0, 40.0)
            .build()
    );

    private final Setting<Double> beamHeight = sgGeneral.add(
        new DoubleSetting.Builder()
            .name("beam-height")
            .description("Height of the central beam.")
            .defaultValue(24.0)
            .range(2.0, 100.0)
            .build()
    );

    private final Setting<Double> ringWidth = sgGeneral.add(
        new DoubleSetting.Builder()
            .name("ring-width")
            .description("Width of the circular ring.")
            .defaultValue(0.35)
            .range(0.1, 2.0)
            .build()
    );

    private final Setting<SettingColor> beamColor = sgRender.add(
        new ColorSetting.Builder()
            .name("beam-color")
            .description("Color of the beam and ring.")
            .defaultValue(new SettingColor(255, 190, 70, 255))
            .build()
    );

    public ChunkBeam() {
        super(AddonTemplate.CATEGORY, "chunk-beam",
            "Renders a circular chunk marker with a vertical beam.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.level == null) return;

        int chunkX = mc.player.blockPosition().getX() >> 4;
        int chunkZ = mc.player.blockPosition().getZ() >> 4;

        double centerX = chunkX * 16.0 + 8.0;
        double centerZ = chunkZ * 16.0 + 8.0;
        double y = Math.floor(mc.player.getY()) + 0.05;

        SettingColor c = beamColor.get();

        // Central vertical beam
        double beamWidth = 0.22;
        AABB beam = new AABB(
            centerX - beamWidth, y, centerZ - beamWidth,
            centerX + beamWidth, y + beamHeight.get(),
            centerZ + beamWidth
        );

        event.renderer.box(beam, c, c, ShapeMode.Both, 0);

        // Circular ring made from small glowing segments
        int segments = 64;
        double r = radius.get();
        double width = ringWidth.get();

        for (int i = 0; i < segments; i++) {
            double angle = (Math.PI * 2.0 * i) / segments;

            double x = centerX + Math.cos(angle) * r;
            double z = centerZ + Math.sin(angle) * r;

            AABB marker = new AABB(
                x - width / 2.0, y, z - width / 2.0,
                x + width / 2.0, y + 0.12, z + width / 2.0
            );

            event.renderer.box(marker, c, c, ShapeMode.Both, 0);
        }
    }
}
