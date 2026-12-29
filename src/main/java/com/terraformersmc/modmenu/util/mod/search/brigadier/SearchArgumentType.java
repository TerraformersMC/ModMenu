package com.terraformersmc.modmenu.util.mod.search.brigadier;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.term.ContentSearchTerm;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class SearchArgumentType implements ArgumentType<SearchArgumentType.Search> {
    public static SearchArgumentType search() {
        return new SearchArgumentType();
    }


    public static void listSuggestions() {

    }

    record TagSearchType(String search, BiPredicate<ModsScreen, Mod> matches, @Nullable TextColor color) {}

    private static final TextColor CONFIGURABLE_COLOR = TextColor.fromRgb(0x65bbd8);
    private static final TextColor HAS_UPDATE_COLOR = TextColor.fromRgb(0xaad865);
    // there is no need to cache this
    private static List<TagSearchType> collectAllTags() {
        List<TagSearchType> searchKeys = new ArrayList<>();
        for (Mod.Badge badge : Mod.Badge.values()) {
            String searchKey = badge.getSearchKey();
            if (searchKey == null) continue;
            for (String s : I18n.get(searchKey).split(" ")) {
                searchKeys.add(new TagSearchType(s, (_, mod) -> mod.getBadges().contains(badge), badge.getSearchColor()));
            }
        }

        for (String s : I18n.get("modmenu.searchTerms.configurable").split(" ")) {
            searchKeys.add(new TagSearchType(s, (screen, mod) -> screen.getModHasConfigScreen(mod.getId()), CONFIGURABLE_COLOR));
        }

        for (String s : I18n.get("modmenu.searchTerms.hasUpdate").split(" ")) {
            searchKeys.add(new TagSearchType(s, (_, mod) -> mod.hasUpdate(), HAS_UPDATE_COLOR));
        }

        return searchKeys;
    }

    public static SuggestionProvider<ModsScreen> listSuggestions(int i) {
        return (context, builder) -> {
            StringReader reader = new StringReader(builder.getInput());
            reader.setCursor(builder.getStart());
            if (reader.getRemainingLength() == 0 || reader.peek() != '@') return builder.buildFuture();
            reader.read(); // yeet
            var str = reader.getRemaining();
            if (str.startsWith("'")) reader = new StringReader(str + "'");
            else if (str.startsWith("\"")) reader = new StringReader(str + "\"");

            String parse = null;
            try {
                parse = StringArgumentType.string().parse(reader);
            } catch (CommandSyntaxException e) {
                return builder.buildFuture(); // ???
            }
//                System.out.println("needs to match " + parse);
            for (TagSearchType value : collectAllTags()) {
                if (value.search().contains(parse)) {
                    builder.suggest("@" + value.search());
                }
            }
            return builder.buildFuture();
        };
    }

    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(
            id -> Component.translatableEscape("argument.item.id.invalid", id)
    );

    @Override
    public Search parse(StringReader reader) throws CommandSyntaxException {
        if (reader.peek() == '@') {
            reader.read(); // yeet
            List<TagSearchType> tagSearchTypes = collectAllTags();
            String name = StringArgumentType.string().parse(reader);
            if (tagSearchTypes.stream().noneMatch(a -> a.search().equals(name))) {
                throw ERROR_UNKNOWN_ITEM.createWithContext(reader, "@"+ name);
            }
            return new TagSearch(name);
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

    public sealed interface Search {
        boolean matches(ModsScreen screen, Mod mod);
        @Nullable TextColor getColor();
    }
    public record StringSearch(String content) implements Search {
        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            String content = this.content.toLowerCase(Locale.ROOT);
            String modName = mod.getName().toLowerCase(Locale.ROOT);
            String modTranslatedName = mod.getTranslatedName().toLowerCase(Locale.ROOT);
            String modId = mod.getId().toLowerCase(Locale.ROOT);
            String modDescription = mod.getDescription().toLowerCase(Locale.ROOT);
            String modTranslatedDescription = mod.getDescription().toLowerCase(Locale.ROOT);
            String modSummary = mod.getSummary().toLowerCase(Locale.ROOT);

            return modName.contains(content) // Search mod name
                    || modTranslatedName.contains(content) // Search mod translated name
                    || modId.contains(content) // Search mod ID
                    || modDescription.contains(content) // Search mod description
                    || modTranslatedDescription.contains(content) // Search mod translated description
                    || modSummary.contains(content) // Search mod summary
                    || authorMatches(mod, content); // Search via author
        }

        private static boolean authorMatches(Mod mod, String query) {
            return mod.getAuthors().stream()
                    .map(s -> s.toLowerCase(Locale.ROOT))
                    .anyMatch(s -> s.contains(query));
        }

        @Override
        public @Nullable TextColor getColor() {
            return null;
        }
    }
    public record TagSearch(String tag) implements Search {
        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            return collectAllTags().stream().filter(a -> a.search().equals(tag)).findAny().map(searchType -> searchType.matches().test(screen, mod)).orElse(false);
        }

        public @Nullable TextColor getColor() {
            return collectAllTags().stream().filter(a -> a.search().equals(tag)).findAny().map(TagSearchType::color).orElse(null);
        }
    }
}
