package dev.myrain;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class SettingsScreen extends Screen {
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("myrain.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 60;
        Config c = Config.INSTANCE;

        addRenderableWidget(new StringWidget(x, y - 24, 200, 20, title, font));
        toggle(x, y, "myrain.rain", () -> c.rain, () -> c.rain = !c.rain);
        toggle(x, y + 24, "myrain.sound", () -> c.rainSound, () -> c.rainSound = !c.rainSound);
        toggle(x, y + 48, "myrain.thunder", () -> c.thunder, () -> c.thunder = !c.thunder);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x, y + 84, 200, 20).build());
    }

    private void toggle(int x, int y, String key, BooleanSupplier value, Runnable flip) {
        addRenderableWidget(Button.builder(label(key, value.getAsBoolean()), b -> {
            flip.run();
            Config.INSTANCE.save();
            b.setMessage(label(key, value.getAsBoolean()));
        }).bounds(x, y, 200, 20).build());
    }

    private static Component label(String key, boolean on) {
        return Component.translatable(key)
                .append(": ")
                .append(Component.translatable(on ? "options.on" : "options.off"));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
