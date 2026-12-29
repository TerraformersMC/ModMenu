package com.terraformersmc.modmenu.util.mod.search;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;

public class SearchArgumentType implements ArgumentType<SearchArgumentType.Search> {
    public static final char TAG_CHARACTER = '#';
    public static final String TAG_STRING = TAG_CHARACTER + ""; // This gets resolved to a constant at compile time
    public static SearchArgumentType search() {
        return new SearchArgumentType();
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
        return (_, builder) -> {
            StringReader reader = new StringReader(builder.getInput());
            reader.setCursor(builder.getStart());
            if (reader.getRemainingLength() == 0 || reader.peek() != TAG_CHARACTER) return builder.buildFuture();
            reader.read();
            var str = reader.getRemaining();
            char quote = '"';
            if (str.startsWith("'")) {
                quote = '\'';
                reader = new StringReader(str + "'");
            } else if (str.startsWith("\"")) {
                reader = new StringReader(str + "\"");
            }

            String parse = StringArgumentType.string().parse(reader);

            for (TagSearchType value : collectAllTags()) {
                // Non-English tags often use characters not allowed in unquoted strings, for those we surround them with quotes using their preferred quote if supplied, and escape any remaining illegal characters
                if (value.search().contains(parse)) {
                    boolean useQuotes = false;
                    for (char c : value.search().toCharArray()) {
                        if (!StringReader.isAllowedInUnquotedString(c)) {
                            useQuotes = true;
                            break;
                        }
                    }
                    String formattedSearch;
                    if (useQuotes) {
                        formattedSearch = quote + value.search().replace("\\", "\\\\").replace(quote + "", "\\" + quote) + quote;
                    } else {
                        formattedSearch = value.search();
                    }
                    builder.suggest(TAG_CHARACTER + formattedSearch);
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
        if (reader.peek() == TAG_CHARACTER) {
            reader.read();
            List<TagSearchType> tagSearchTypes = collectAllTags();
            String name = StringArgumentType.string().parse(reader);
            if (tagSearchTypes.stream().noneMatch(a -> a.search().equals(name))) {
                throw ERROR_UNKNOWN_ITEM.createWithContext(reader, TAG_CHARACTER + name);
            }
            return new TagSearch(name);
        }
        // Absorbs all whitespace at the end into a blank search otherwise it throws an exception
        if (reader.getRemaining().isBlank()) {
            reader.setCursor(reader.getTotalLength());
            return new StringSearch("", false);
        }
        int cursor = reader.getCursor();
        try {
            String parse = StringArgumentType.string().parse(reader);

            if (reader.getRemainingLength() > 0 && !Character.isWhitespace(reader.peek())) { // For example "text with more text after the "quotes
                // Throw an exception to execute the catch clause
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().create(parse);
            }

            String rawString = reader.getString().substring(cursor, reader.getCursor());
            return new StringSearch(parse, rawString.contains("'") || rawString.contains("\""));
        } catch (CommandSyntaxException e) {
            // Fall back to just parsing until the next space
            reader.setCursor(cursor);
            StringBuilder builder = new StringBuilder();
            while (reader.getRemainingLength() > 0 && !Character.isWhitespace(reader.peek())) {
                builder.append(reader.read());
            }

            return new StringSearch(builder.toString(), false);
        }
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
    public record StringSearch(String content, boolean isColored) implements Search {
        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            String content = this.content.toLowerCase(Locale.ROOT);
            String modName = mod.getName().toLowerCase(Locale.ROOT);
            String modTranslatedName = mod.getTranslatedName().toLowerCase(Locale.ROOT);
            String modId = mod.getId().toLowerCase(Locale.ROOT);
            String modDescription = mod.getDescription().toLowerCase(Locale.ROOT);
            String modTranslatedDescription = mod.getTranslatedDescription().toLowerCase(Locale.ROOT);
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
