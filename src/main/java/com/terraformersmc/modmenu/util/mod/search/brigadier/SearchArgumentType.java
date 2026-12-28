package com.terraformersmc.modmenu.util.mod.search.brigadier;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class SearchArgumentType implements ArgumentType<SearchArgumentType.Search> {
    public static SearchArgumentType search() {
        return new SearchArgumentType();
    }

    @Override
    public Search parse(StringReader reader) throws CommandSyntaxException {
        if (reader.peek() == '@') {
            reader.read(); // yeet
            return new TagSearch(StringArgumentType.string().parse(reader));
        }
        return new StringSearch(StringArgumentType.string().parse(reader));
    }

    public static Search getSearch(final CommandContext<?> context, final String name) {
        return context.getArgument(name, Search.class);
    }

    @Override
    public String toString() {
        return "search()";
    }

    public sealed interface Search {}
    public record StringSearch(String value) implements Search {}
    public record TagSearch(String tag) implements Search {}
}
