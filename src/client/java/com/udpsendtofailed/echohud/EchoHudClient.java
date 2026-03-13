package com.udpsendtofailed.echohud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class EchoHudClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EchoHudConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> SoundTracker.tick());
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }
}
