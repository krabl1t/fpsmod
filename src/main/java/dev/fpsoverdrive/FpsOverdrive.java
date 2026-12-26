package dev.fpsoverdrive;

import dev.fpsoverdrive.core.FrameStats;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class FpsOverdrive implements ClientModInitializer {
    private static final FrameStats STATS = new FrameStats(10_000);
    private static final List<GarbageCollectorMXBean> GCS = ManagementFactory.getGarbageCollectorMXBeans();
    private static long last, lastRefresh;
    private static boolean visible = true;
    private static String line1 = "", line2 = "";
    public static boolean cullSmall; // off by default: it changes what you see
    private static float[] recording;
    private static int recorded;

    public static void onFrame(long now) {
        if (last != 0) {
            float ms = (now - last) / 1_000_000f;
            STATS.add(ms);
            if (recording != null && recorded < recording.length) recording[recorded++] = ms;
        }
        last = now;
    }

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("fpsoverdrive", "hud"),
                (graphics, delta) -> draw(graphics));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("fpso")
                        .then(ClientCommandManager.literal("hud").executes(c -> {
                            visible = !visible;
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("cull").executes(c -> {
                            if (recording != null) {
                                c.getSource().sendFeedback(Component.literal("Stop recording first."));
                                return 0;
                            }
                            cullSmall = !cullSmall;
                            c.getSource().sendFeedback(Component.literal("Item/XP culling: " + (cullSmall ? "on" : "off")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("record").executes(c -> {
                            recording = new float[1_000_000];
                            recorded = 0;
                            c.getSource().sendFeedback(Component.literal("Recording. /fpso stop to save."));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("stop").executes(c -> {
                            c.getSource().sendFeedback(Component.literal(save()));
                            return 1;
                        }))));
    }

    private static void draw(GuiGraphics g) {
        if (!visible) return;
        long now = System.nanoTime();
        if (now - lastRefresh > 500_000_000L) {
            lastRefresh = now;
            refresh();
        }
        var font = Minecraft.getInstance().font;
        g.drawString(font, line1, 4, 4, 0xFFFFFFFF);
        g.drawString(font, line2, 4, 14, 0xFFFFFFFF);
    }

    private static void refresh() {
        var s = STATS.summarize();
        long count = 0, time = 0;
        for (var gc : GCS) {
            count += Math.max(0, gc.getCollectionCount());
            time += Math.max(0, gc.getCollectionTime());
        }
        Runtime rt = Runtime.getRuntime();
        line1 = String.format(Locale.ROOT, "FPS %.0f | 1%% %.0f | 0.1%% %.0f | med %.2f ms | p99 %.2f ms",
                s.avgFps(), s.low1Fps(), s.low01Fps(), s.medianMs(), s.p99Ms());
        line2 = String.format(Locale.ROOT, "spikes %d | heap %d MB | GC %d (%d ms total)",
                s.spikes(), (rt.totalMemory() - rt.freeMemory()) >> 20, count, time);
    }

    private static String save() {
        if (recording == null) return "Not recording.";
        Path file = FabricLoader.getInstance().getGameDir()
                .resolve("fpso-cull-" + (cullSmall ? "on-" : "off-") + System.currentTimeMillis() + ".csv");
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            out.write("frame_ms\n");
            for (int i = 0; i < recorded; i++) out.write(recording[i] + "\n");
        } catch (IOException e) {
            return "Save failed, recording kept: " + e.getMessage();
        }
        recording = null;
        return "Saved " + recorded + " frames to " + file.getFileName();
    }
}
