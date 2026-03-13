package com.udpsendtofailed.echohud.mixin;

import com.udpsendtofailed.echohud.SoundTracker;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public class SoundSystemMixin {

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;", at = @At("HEAD"))
    private void echohud$onSoundPlay(SoundInstance soundInstance, CallbackInfoReturnable<?> cir) {
        SoundTracker.onSoundPlayed(soundInstance);
    }
}
