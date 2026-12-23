package com.ashalex.cinematics.client;

import com.ashalex.cinematics.CinematicsMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class SkipControl {

    private static final float HOLD_TICKS = 20f;
    private static final Identifier HOLLOW = CinematicsMod.id("textures/misc/hold_to_skip_hollow.png");
    private static final Identifier FULL = CinematicsMod.id("textures/misc/hold_to_skip_full.png");
    private static final Identifier HOLLOW_ALT = CinematicsMod.id("textures/misc/hold_to_skip_hollow_alt.png");
    private static final Identifier FULL_ALT = CinematicsMod.id("textures/misc/hold_to_skip_full_alt.png");
    private static final int ICON_SIZE = 24;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private static KeyMapping key;
    private static float held;
    private static boolean skipped;

    static void register(KeyMapping.Category category) {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.cinematics.skip", InputConstants.KEY_BACKSPACE, category));
    }

    public static void update(float ticks) {
        ClientSession session = ClientCinematics.skippable();
        if (!key.isDown()) skipped = false;
        if (!key.isDown() || skipped || session == null) {
            held = 0f;
            return;
        }
        held += ticks;
        if (held < HOLD_TICKS) return;
        held = 0f;
        skipped = true;
        session.skip();
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        if (ClientCinematics.skippable() == null) return;
        Font font = Minecraft.getInstance().font;
        Component text = Component.translatable("cinematics.skip", key.getTranslatedKeyMessage());
        int x = graphics.guiWidth() - ICON_SIZE - 6;
        int y = graphics.guiHeight() - ICON_SIZE - 38;
        drawIcon(graphics, x, y, held / HOLD_TICKS);
        graphics.text(font, text, x - 4 - font.width(text), y + (ICON_SIZE - font.lineHeight) / 2 + 1, TEXT_COLOR);
    }

    private static void drawIcon(GuiGraphicsExtractor graphics, int x, int y, float progress) {
        boolean alt = ClientSettings.get().altSkipIcon && exists(HOLLOW_ALT) && exists(FULL_ALT);
        Identifier full = alt ? FULL_ALT : FULL;
        drawPart(graphics, alt ? HOLLOW_ALT : HOLLOW, x, y, 0, 0, ICON_SIZE, ICON_SIZE);
        if (progress <= 0f) return;

        for (int row = 0; row < ICON_SIZE; row++) {
            int start = 0;
            while (start < ICON_SIZE) {
                int end = start;
                while (end < ICON_SIZE && isRevealed(end, row, progress)) end++;
                if (end > start) drawPart(graphics, full, x, y, start, row, end - start, 1);
                start = end + 1;
            }
        }
    }

    private static boolean exists(Identifier texture) {
        return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
    }

    private static boolean isRevealed(int column, int row, float progress) {
        double right = column + 0.5 - ICON_SIZE / 2.0;
        double down = row + 0.5 - ICON_SIZE / 2.0;
        double turn = Mth.positiveModulo(Math.atan2(right, -down) / (Math.PI * 2), 1.0);
        return turn < progress;
    }

    private static void drawPart(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                                 int left, int top, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + left, y + top, left, top, width, height, ICON_SIZE, ICON_SIZE);
    }

    private SkipControl() {}
}
