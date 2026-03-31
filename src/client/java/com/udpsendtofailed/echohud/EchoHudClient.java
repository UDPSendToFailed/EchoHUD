package com.udpsendtofailed.echohud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class EchoHudClient implements ClientModInitializer {

    private static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "key.echohud.toggle",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_H,
            KeyMapping.Category.MISC
    );

    @Override
    public void onInitializeClient() {
        EchoHudConfig.load();

        KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SoundTracker.tick();
            while (TOGGLE_KEY.consumeClick()) {
                EchoHudConfig.enabled = !EchoHudConfig.enabled;
                EchoHudConfig.save();
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("echohud", "indicators"), HudRenderer::render);
    }
}
