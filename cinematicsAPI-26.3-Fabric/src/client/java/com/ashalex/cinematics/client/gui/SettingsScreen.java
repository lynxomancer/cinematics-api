package com.ashalex.cinematics.client.gui;

import com.ashalex.cinematics.client.ClientSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class SettingsScreen extends Screen {

    private static final int WIDTH = 200;

    public SettingsScreen() {
        super(Component.translatable("cinematics.settings"));
    }

    @Override
    protected void init() {
        ClientSettings settings = ClientSettings.get();
        int x = (width - WIDTH) / 2;
        int y = height / 2 - 64;

        addRenderableWidget(new PercentSlider(x, y, "cinematics.settings.shake", settings.shake, value -> settings.shake = value));
        addRenderableWidget(new PercentSlider(x, y + 24, "cinematics.settings.zoom", settings.zoom, value -> settings.zoom = value));
        addRenderableWidget(CycleButton.onOffBuilder(settings.moveCamera)
                .create(x, y + 48, WIDTH, 20, Component.translatable("cinematics.settings.camera"),
                        (button, on) -> settings.moveCamera = on));
        addRenderableWidget(CycleButton.onOffBuilder(settings.altSkipIcon)
                .create(x, y + 72, WIDTH, 20, Component.translatable("cinematics.settings.alt_icon"),
                        (button, on) -> settings.altSkipIcon = on));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x, y + 108, WIDTH, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, height / 2 - 84, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        ClientSettings.get().save();
        super.onClose();
    }

    private static final class PercentSlider extends AbstractSliderButton {

        private final String label;
        private final Consumer<Float> save;

        private PercentSlider(int x, int y, String label, float initial, Consumer<Float> save) {
            super(x, y, WIDTH, 20, Component.empty(), initial);
            this.label = label;
            this.save = save;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(label, Math.round(value * 100)));
        }

        @Override
        protected void applyValue() {
            save.accept((float) value);
        }
    }
}
