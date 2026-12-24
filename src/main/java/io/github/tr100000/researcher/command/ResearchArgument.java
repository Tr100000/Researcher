package io.github.tr100000.researcher.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.tr100000.researcher.ClientDelegate;
import io.github.tr100000.researcher.ModUtils;
import io.github.tr100000.researcher.Research;
import io.github.tr100000.researcher.api.ResearchHolder;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ResearchArgument implements SerializableArgument<Research> {
    private static final ResearchArgument INSTANCE = new ResearchArgument();
    public static final SerializableArgument.Type<ResearchArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static final SimpleCommandExceptionType NOT_READY = new SimpleCommandExceptionType(ModUtils.getTranslated("commands", "not_ready"));
    public static final DynamicCommandExceptionType RESEARCH_NOT_FOUND = new DynamicCommandExceptionType(research ->
            ModUtils.getTranslated("argument", "research_not_found", research));

    @Override
    public Research parse(StringReader reader, ParseContext context) throws CommandSyntaxException {
        Identifier id = Identifier.read(reader);
        ResearchHolder researchHolder = ClientDelegate.INSTANCE.forceGetResearchManager();
        if (researchHolder != null || !researchHolder.isInitialized()) {
            throw NOT_READY.create();
        }
        Research research = researchHolder.get(id);
        if (research == null) {
            throw RESEARCH_NOT_FOUND.createWithContext(reader, id);
        }

        return research;
    }

    public static ArgumentType<Research> research() {
        return INSTANCE.toBrigadier();
    }

    public static Research getResearch(final CommandContext<?> context, final String name) {
        return context.getArgument(name, Research.class);
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        ResearchHolder researchHolder = ClientDelegate.INSTANCE.forceGetResearchManager();
        Set<Identifier> ids = researchHolder != null ? researchHolder.listAllIds() : Collections.emptySet();
        return SuggestionContext.suggestResource(ids, builder);
    }

    @Override
    public Type<? extends SerializableArgument<Research>> type() {
        return TYPE;
    }

    public static void register() {
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, ModUtils.id("research"), TYPE);
    }
}
