package io.github.tr100000.researcher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.tr100000.researcher.Research;
import io.github.tr100000.researcher.screen.ResearchScreen;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import org.jspecify.annotations.NullMarked;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

@NullMarked
public final class ResearcherClientCommand {
    private ResearcherClientCommand() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(literal("researcher_client")
                .then(literal("show")
                        .then(argument("research", ResearchArgument.research())
                                .executes(ResearcherClientCommand::showResearch)
                        )
                )
        );
    }

    private static int showResearch(CommandContext<FabricClientCommandSource> context) {
        Minecraft client = context.getSource().getClient();
        Research research = ResearchArgument.getResearch(context, "research");
        ResearchScreen.setSelected(research);
        client.gui.setScreen(new ResearchScreen(client.gui.screen()));
        return 1;
    }
}
