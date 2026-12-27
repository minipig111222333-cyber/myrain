package dev.myrain;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.levelgen.Heightmap;

public class MyRain implements ClientModInitializer {
    private int lightningTimer = 100;
    private int fakeId = -1_000_000;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("myrain", "main"));
        KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.myrain.settings", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                client.gui.setScreen(new SettingsScreen(client.gui.screen()));
            }
            tickLightning(client);
        });

        // кнопка в меню паузы (Esc)
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen) {
                Screens.getWidgets(screen).add(Button.builder(
                                Component.translatable("myrain.button"),
                                b -> client.gui.setScreen(new SettingsScreen(screen)))
                        .bounds(8, 8, 100, 20)
                        .build());
            }
        });
    }

    // молния существует только на клиенте: не поджигает и не бьёт
    private void tickLightning(Minecraft client) {
        ClientLevel level = client.level;
        if (!Config.INSTANCE.thunder || level == null || client.player == null || client.isPaused()) return;
        if (!level.dimensionType().hasSkyLight() || --lightningTimer > 0) return;

        RandomSource random = level.getRandom();
        lightningTimer = 100 + random.nextInt(300); // раз в 5-20 секунд

        int x = client.player.getBlockX() + random.nextInt(97) - 48;
        int z = client.player.getBlockZ() + random.nextInt(97) - 48;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);

        LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
        bolt.setId(fakeId--); // чтобы не пересечься с ID настоящих сущностей
        bolt.setPos(x + 0.5, y, z + 0.5);
        bolt.setVisualOnly(true);
        level.addEntity(bolt);
    }
}
