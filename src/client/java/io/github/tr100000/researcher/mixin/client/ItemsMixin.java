package io.github.tr100000.researcher.mixin.client;

import io.github.tr100000.researcher.api.trigger.util.EntityPredicateHelper;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.UnaryOperator;

@Mixin(Items.class)
public abstract class ItemsMixin {
    @Inject(method = "registerSpawnEgg", at = @At("RETURN"))
    private static void registerSpawnEgg(ResourceKey<Item> id, EntityType<?> type, CallbackInfoReturnable<Item> cir) {
        EntityPredicateHelper.registerItemForEntityType(type, cir.getReturnValue());
    }

    @Inject(method = "registerMinecart(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/entity/EntityType;Ljava/util/function/UnaryOperator;)Lnet/minecraft/world/item/Item;", at = @At("RETURN"))
    private static void registerMinecart(ResourceKey<Item> id, EntityType<? extends AbstractMinecart> type, UnaryOperator<Item.Properties> extraProperties, CallbackInfoReturnable<Item> cir) {
        EntityPredicateHelper.registerItemForEntityType(type, cir.getReturnValue());
    }

    @Inject(method = "registerBoat", at = @At("RETURN"))
    private static void registerBoat(ResourceKey<Item> id, EntityType<? extends AbstractBoat> type, CallbackInfoReturnable<Item> cir) {
        EntityPredicateHelper.registerItemForEntityType(type, cir.getReturnValue());
    }

    @Inject(method = "<clinit>", at = @At("HEAD"))
    private static void clinit(CallbackInfo ci) {
        RegistryEntryAddedCallback.event(BuiltInRegistries.ITEM).register((_, _, object) -> EntityPredicateHelper.onItemRegistered(object));
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void clinitEnd(CallbackInfo ci) {
        EntityPredicateHelper.registerDefault();
    }
}
