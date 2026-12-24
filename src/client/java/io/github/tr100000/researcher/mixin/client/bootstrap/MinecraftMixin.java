package io.github.tr100000.researcher.mixin.client.bootstrap;

import io.github.tr100000.researcher.api.reward.ResearchClientRewardRegistry;
import io.github.tr100000.researcher.api.trigger.TriggerHandlerRegistry;
import io.github.tr100000.researcher.api.trigger.util.ComponentsPredicateHelper;
import io.github.tr100000.researcher.api.trigger.util.EntityPredicateHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/lang/Thread;currentThread()Ljava/lang/Thread;"))
    private void afterModInit(CallbackInfo ci) {
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            TriggerHandlerRegistry.printNonRegistered();
            EntityPredicateHelper.printNonRegistered();
            ComponentsPredicateHelper.printNonRegistered();
            ResearchClientRewardRegistry.printNonRegistered();
        }
    }
}
