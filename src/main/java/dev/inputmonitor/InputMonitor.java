package dev.inputmonitor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** Read-only: times how long each press and release waits for the next game tick. */
public final class InputMonitor implements ClientModInitializer {
    private static final class Row {
        final String name;
        final KeyBinding binding;
        long pressedAt, releasedAt;
        double pressMs, releaseMs;
        int shortTaps;

        Row(String name, KeyBinding binding) {
            this.name = name;
            this.binding = binding;
        }
    }

    private static final List<Row> ROWS = new ArrayList<>();
    private static long lastFrame, windowStart;
    private static double worstFrameMs, shownWorstMs;

    private static void createRows() {
        GameOptions o = MinecraftClient.getInstance().options;
        ROWS.add(new Row("Forward", o.forwardKey));
        ROWS.add(new Row("Back", o.backKey));
        ROWS.add(new Row("Left", o.leftKey));
        ROWS.add(new Row("Right", o.rightKey));
        ROWS.add(new Row("Jump", o.jumpKey));
        ROWS.add(new Row("Sneak", o.sneakKey));
        ROWS.add(new Row("Sprint", o.sprintKey));
        ROWS.add(new Row("Attack (left click)", o.attackKey));
        ROWS.add(new Row("Use (right click)", o.useKey));
        ROWS.add(new Row("Pick (middle click)", o.pickItemKey));
    }

    /** Called by both mixins with a test for whether a binding uses the key or button. */
    public static void onInput(int action, Predicate<KeyBinding> matches) {
        if (MinecraftClient.getInstance().currentScreen != null) return;
        long now = System.nanoTime();
        for (Row row : ROWS) {
            if (!matches.test(row.binding)) continue;
            if (action == GLFW.GLFW_PRESS) {
                row.pressedAt = now;
            } else if (action == GLFW.GLFW_RELEASE) {
                if (row.pressedAt != 0) row.shortTaps++; // down and up between two ticks
                row.releasedAt = now;
            }
        }
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (ROWS.isEmpty()) createRows();
            long now = System.nanoTime();
            for (Row row : ROWS) {
                if (row.pressedAt != 0) row.pressMs = (now - row.pressedAt) / 1e6;
                if (row.releasedAt != 0) row.releaseMs = (now - row.releasedAt) / 1e6;
                row.pressedAt = row.releasedAt = 0;
            }
        });
        HudElementRegistry.addLast(Identifier.of("inputmonitor", "hud"), (context, tickCounter) -> {
            long now = System.nanoTime();
            if (lastFrame != 0) worstFrameMs = Math.max(worstFrameMs, (now - lastFrame) / 1e6);
            lastFrame = now;
            if (now - windowStart > 3_000_000_000L) {
                shownWorstMs = worstFrameMs;
                worstFrameMs = 0;
                windowStart = now;
            }
            var font = MinecraftClient.getInstance().textRenderer;
            int y = 4;
            context.drawTextWithShadow(font, String.format("Worst frame %.0f ms", shownWorstMs), 4, y, 0xFFFFFF55);
            for (Row row : ROWS) {
                y += 10;
                context.drawTextWithShadow(font, String.format("%s: press %.0f | release %.0f | short %d",
                        row.name, row.pressMs, row.releaseMs, row.shortTaps), 4, y, 0xFFFFFFFF);
            }
        });
    }
}
