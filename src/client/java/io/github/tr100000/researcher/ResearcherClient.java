package io.github.tr100000.researcher;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.tr100000.researcher.api.recipe.RecipeUnlockDisplayRegistry;
import io.github.tr100000.researcher.api.reward.ResearchClientRewardRegistry;
import io.github.tr100000.researcher.command.ResearcherClientCommand;
import io.github.tr100000.researcher.compat.JeiDelegate;
import io.github.tr100000.researcher.compat.ReiDelegate;
import io.github.tr100000.researcher.compat.RrvDelegate;
import io.github.tr100000.researcher.config.ResearcherConfigs;
import io.github.tr100000.researcher.impl.recipe.CraftingRecipeUnlockDisplay;
import io.github.tr100000.researcher.impl.reward.ResearcherClientRewards;
import io.github.tr100000.researcher.networking.ResearcherClientNetworking;
import io.github.tr100000.researcher.screen.ResearchHud;
import io.github.tr100000.researcher.screen.ResearchScreen;
import io.github.tr100000.trutils.api.utils.RecipeViewerDelegate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import static io.github.tr100000.researcher.Researcher.LOGGER;

@NullMarked
public class ResearcherClient implements ClientModInitializer {
    public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(ModUtils.id("main"));
    public static final KeyMapping OPEN_RESEARCH_SCREEN_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(ModUtils.id("open_research_screen").toLanguageKey("key"), InputConstants.KEY_R, KEY_CATEGORY));

    @Nullable
    public static Holder<SoundEvent> RESEARCH_FINISHED_SOUND;

    public static RecipeViewerDelegate recipeViewerDelegate = RecipeViewerDelegate.NONE;

    @Override
    public void onInitializeClient() {
        ResearcherTriggerHandlers.register();

        RESEARCH_FINISHED_SOUND = Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, ModUtils.id("ui.toast.research_finished"), SoundEvent.createVariableRangeEvent(ModUtils.id("ui.toast.research_finished")));

        ResearcherClientNetworking.registerClientRecievers();

        ClientCommandRegistrationCallback.EVENT.register(ResearcherClientCommand::register);

        RecipeUnlockDisplayRegistry.register(ShapedRecipe.SERIALIZER, CraftingRecipeUnlockDisplay::createShaped);
        RecipeUnlockDisplayRegistry.register(ShapelessRecipe.SERIALIZER, CraftingRecipeUnlockDisplay::createShapeless);
        RecipeUnlockDisplayRegistry.register(TransmuteRecipe.SERIALIZER, CraftingRecipeUnlockDisplay::createTransmute);

        ResearchClientRewardRegistry.register(ResearcherRewardTypes.EXPERIENCE, ResearcherClientRewards::ofExperience);
        ResearchClientRewardRegistry.register(ResearcherRewardTypes.FIREWORKS, ResearcherClientRewards::ofFireworks);
        ResearchClientRewardRegistry.register(ResearcherRewardTypes.LOOT, ResearcherClientRewards::ofLoot);

        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, ResearchHud.LAYER_ID, ResearchHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (OPEN_RESEARCH_SCREEN_KEY.consumeClick()) {
                if (client.gui.screen() instanceof ResearchScreen researchScreen) {
                    client.gui.setScreen(researchScreen.parent);
                }
                else {
                    client.gui.setScreen(new ResearchScreen(client.gui.screen()));
                }
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> ResearchScreen.setSelected(null));

        if (!ResearcherConfigs.client.disableRecipeViewerIntegration.get())
            initRecipeViewerDelegate();
    }

    private void initRecipeViewerDelegate() {
        if (FabricLoader.getInstance().isModLoaded("roughlyenoughitems")) {
            LOGGER.info("REI integration enabled");
            recipeViewerDelegate = new ReiDelegate();
        }
        else if (FabricLoader.getInstance().isModLoaded("jei")) {
            LOGGER.info("JEI integration enabled");
            recipeViewerDelegate = new JeiDelegate();
        }
        else if (FabricLoader.getInstance().isModLoaded("rrv")) {
            LOGGER.info("RRV integration enabled");
            recipeViewerDelegate = new RrvDelegate();
        }
    }
}
