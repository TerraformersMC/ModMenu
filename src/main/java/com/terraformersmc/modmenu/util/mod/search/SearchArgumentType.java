package com.terraformersmc.modmenu.util.mod.search;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class SearchArgumentType implements ArgumentType<SearchArgumentType.Search> {
    public static final char TAG_CHARACTER = '@';
    public static final String TAG_STRING = TAG_CHARACTER + ""; // This gets resolved to a constant at compile time
    public static final char NEGATION_CHARACTER = '!';
    public static final String NEGATION_STRING = NEGATION_CHARACTER + "";
    public static final char SPLIT_CHARACTER = ':';
    public static final String SPLIT_STRING = SPLIT_CHARACTER + "";
    public static SearchArgumentType search() {
        return new SearchArgumentType();
    }

    private static CompletableFuture<Suggestions> getSuggestions(CommandContext<ModsScreen> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        var reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        return getSuggestions(reader, context, builder, false);
    }
    private static CompletableFuture<Suggestions> getSuggestions(StringReader reader, CommandContext<ModsScreen> context, SuggestionsBuilder builder, boolean inverted) throws CommandSyntaxException {
        if (reader.getRemainingLength() > 0 && reader.peek() == NEGATION_CHARACTER) {
            if (inverted) return builder.buildFuture();
            reader.skip();
            return getSuggestions(reader, context, builder, true);
        }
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

        int prevCursor = reader.getCursor();
        String parse = StringArgumentType.string().parse(reader);
        String userRawText = reader.getString().substring(prevCursor, reader.getCursor());
        for (BasicTagSearchType value : context.getSource().getSearch().searchTypes.basicTags()) {
            // Non-English tags often use characters not allowed in unquoted strings, for those we surround them with quotes using their preferred quote if supplied, and escape any remaining illegal characters
            if (value.search().contains(parse)) {
                String formattedSearch = quoteString(value.search(), quote);
                formattedSearch = TAG_CHARACTER + formattedSearch;

                if (inverted) formattedSearch = NEGATION_CHARACTER + formattedSearch;

                builder.suggest(formattedSearch);
            }
        }
        for (CompoundTagSearchType value : context.getSource().getSearch().searchTypes.compoundTags()) {
            // Non-English tags often use characters not allowed in unquoted strings, for those we surround them with quotes using their preferred quote if supplied, and escape any remaining illegal characters
            if (value.search().equals(parse) && reader.getRemainingLength() > 0 && reader.peek() == SPLIT_CHARACTER) {
                reader.skip();
                String formattedSearch = userRawText;
                formattedSearch = TAG_CHARACTER + formattedSearch;

                if (inverted) formattedSearch = NEGATION_CHARACTER + formattedSearch;

                formattedSearch += SPLIT_CHARACTER;

                final String finalFormattedSearch = formattedSearch;
                str = reader.getRemaining();
                if (str.startsWith("'")) {
                    quote = '\'';
                    reader = new StringReader(str + "'");
                } else if (str.startsWith("\"")) {
                    quote = '"';
                    reader = new StringReader(str + "\"");
                }
                String finalParse = StringArgumentType.string().parse(reader);
                final char finalQuote = quote;
                value.autocomplete().provide(context.getSource(), suggestion -> {
                    if (suggestion.contains(finalParse)) {
                        builder.suggest(finalFormattedSearch + quoteString(suggestion, finalQuote));
                    }
                });

            } else if (value.search().contains(parse)) {
                String formattedSearch = quoteString(value.search, quote);
                formattedSearch = TAG_CHARACTER + formattedSearch;

                if (inverted) formattedSearch = NEGATION_CHARACTER + formattedSearch;

                formattedSearch += SPLIT_CHARACTER;

                suggestSpecial(builder, formattedSearch);
            }
        }
        return builder.buildFuture();
    }

    private static final MethodHandle RESULT_HANDLE = createResultMethodHandle();

    private static List<Suggestion> getResult(SuggestionsBuilder builder) {
        try {
            return (List<Suggestion>) RESULT_HANDLE.invokeExact(builder);
        } catch (Throwable t) {
            throw new AssertionError("Failed to invoke method handle for SuggestionsBuilder.result!", t);
        }
    }

    private static MethodHandle createResultMethodHandle() {
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(SuggestionsBuilder.class, MethodHandles.lookup());
            return lookup.findVarHandle(SuggestionsBuilder.class, "result", List.class).toMethodHandle(VarHandle.AccessMode.GET);
        } catch (Throwable t) {
            throw new AssertionError("Failed to get method handle for SuggestionsBuilder.result!", t);
        }
    }

    private static SuggestionsBuilder suggestSpecial(SuggestionsBuilder builder, final String text) {
        if (text.equals(builder.getRemaining())) {
            return builder;
        }
        getResult(builder).add(new ClearAutoCompleteSuggestion(StringRange.between(builder.getStart(), builder.getInput().length()), text));
        return builder;
    }

    public static class ClearAutoCompleteSuggestion extends Suggestion {
        public ClearAutoCompleteSuggestion(StringRange range, String text) {
            super(range, text);
        }
    }

    private static String quoteString(String value, char quote) {
        boolean useQuotes = false;
        for (char c : value.toCharArray()) {
            if (!StringReader.isAllowedInUnquotedString(c)) {
                useQuotes = true;
                break;
            }
        }
        String formattedSearch;
        if (useQuotes) {
            formattedSearch = quote + value.replace("\\", "\\\\").replace(quote + "", "\\" + quote) + quote;
        } else {
            formattedSearch = value;
        }
        return formattedSearch;
    }

    interface BasicModPredicate {
        boolean matches(ModsScreen screen, Mod mod);
    }

    interface CompoundModPredicate {
        boolean matches(ModsScreen screen, Mod mod, String rhs);
    }

    interface AutocompleteProvider {
        void provide(ModsScreen screen, Consumer<String> consumer);
    }

    public record SearchTypes(List<BasicTagSearchType> basicTags, List<CompoundTagSearchType> compoundTags) {}

    public record BasicTagSearchType(String search, BasicModPredicate matches, @Nullable TextColor color) {}
    public record CompoundTagSearchType(String search, CompoundModPredicate matches, AutocompleteProvider autocomplete, @Nullable TextColor color) {}

    private static final TextColor CONFIGURABLE_COLOR = TextColor.GOLD;
    private static final TextColor HAS_UPDATE_COLOR = TextColor.fromRgb(0xb29be5);
    public static SearchTypes collectAllTags() {
        return new SearchTypes(collectAllBasicTags(), collectAllCompoundTags());
    }
    private static List<CompoundTagSearchType> collectAllCompoundTags() {
        return List.of(
                new CompoundTagSearchType("author", (_, mod, search) -> {
                    return mod.getAuthors().stream().anyMatch(search::equals);
                }, (screen, provider) -> {
                    ModMenu.MODS.values().stream().filter(mod -> {
                        if (ModMenuConfig.CONFIG_MODE.getValue()) {
                            return screen.getModHasConfigScreen(mod.getId());
                        } else {
                            return !mod.isHidden();
                        }
                    }).map(Mod::getAuthors).flatMap(Collection::stream).distinct().forEach(provider);
                }, TextColor.fromRgb(0xe59bb2)) // TODO color tbd
        );
    }
    private static List<BasicTagSearchType> collectAllBasicTags() {
        List<BasicTagSearchType> searchKeys = new ArrayList<>();
        for (Mod.Badge badge : Mod.Badge.values()) {
            String searchKey = badge.getSearchKey();
            if (searchKey == null) continue;
            for (String s : I18n.get(searchKey).split(" ")) {
                searchKeys.add(new BasicTagSearchType(s, (_, mod) -> mod.getBadges().contains(badge), badge.getSearchColor()));
            }
        }

        for (String s : I18n.get("modmenu.searchTerms.configurable").split(" ")) {
            searchKeys.add(new BasicTagSearchType(s, (screen, mod) -> screen.getModHasConfigScreen(mod.getId()), CONFIGURABLE_COLOR));
        }

        for (String s : I18n.get("modmenu.searchTerms.hasUpdate").split(" ")) {
            searchKeys.add(new BasicTagSearchType(s, (_, mod) -> mod.hasUpdate(), HAS_UPDATE_COLOR));
        }

        return searchKeys;
    }

    public static SuggestionProvider<ModsScreen> listSuggestions(int i) {
        return SearchArgumentType::getSuggestions;
    }

    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(
            id -> Component.translatableEscape("argument.item.id.invalid", id)
    );

    @Override
    public Search parse(StringReader reader) throws CommandSyntaxException {
        return parse(reader, null);
    }

    @Override
    public <S> Search parse(StringReader reader, @Nullable S source) throws CommandSyntaxException {
        return parse(reader, source instanceof ModsScreen screen ? screen : null, false);
    }

    public Search parse(StringReader reader, @Nullable ModsScreen source, boolean alreadyNegating) throws CommandSyntaxException {
        if (reader.peek() == NEGATION_CHARACTER) {
            if (alreadyNegating) {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().create("!");
            }
            reader.skip();
            if (reader.getRemainingLength() == 0 || Character.isWhitespace(reader.peek())) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().create("<space>");
            return new InvertedSearch(parse(reader, source, true));
        }
        if (reader.peek() == TAG_CHARACTER) {
            reader.read();
            String name = StringArgumentType.string().parse(reader);
            if (reader.getRemainingLength() > 0 && reader.peek() == SPLIT_CHARACTER) {
                List<CompoundTagSearchType> compoundTagSearchTypes = (source != null ? source.getSearch().searchTypes : collectAllTags()).compoundTags();
                Optional<CompoundTagSearchType> compoundTagSearchType = compoundTagSearchTypes.stream().filter(a -> a.search.equals(name)).findAny();
                reader.skip();
                if (reader.getRemainingLength() >= 0 && Character.isWhitespace(reader.peek())) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().create("<space>");
                String argument = StringArgumentType.string().parse(reader);
                if (compoundTagSearchType.isEmpty()) {
                    throw ERROR_UNKNOWN_ITEM.createWithContext(reader, TAG_CHARACTER + name + SPLIT_CHARACTER + argument);
                }
                return new CompoundTagSearch(name, argument, compoundTagSearchType.get());
            } else {
                List<BasicTagSearchType> basicTagSearchTypes = (source != null ? source.getSearch().searchTypes : collectAllTags()).basicTags();
                Optional<BasicTagSearchType> basicTagSearchType = basicTagSearchTypes.stream().filter(a -> a.search().equals(name)).findAny();
                if (basicTagSearchType.isEmpty()) {
                    throw ERROR_UNKNOWN_ITEM.createWithContext(reader, TAG_CHARACTER + name);
                }
                return new BasicTagSearch(name, basicTagSearchType.get());
            }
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

    public sealed interface SearchColor {}

    public record InheritSearchColor() implements SearchColor {}
    public record NoSearchColor() implements SearchColor {}
    public record TextSearchColor(@Nullable TextColor color) implements SearchColor {}

    public interface Search {
        boolean matches(ModsScreen screen, Mod mod);
        SearchColor getSearchColor();
    }
    public sealed interface TagSearch extends Search {}
    public record InvertedSearch(Search search) implements Search {

        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            return !search().matches(screen, mod);
        }

        @Override
        public SearchColor getSearchColor() {
            return search().getSearchColor();
        }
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
        public SearchColor getSearchColor() {
            return isColored() ? new InheritSearchColor() : new NoSearchColor();
        }
    }
    public record BasicTagSearch(String tag, BasicTagSearchType searchType) implements TagSearch {
        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            return searchType.matches().matches(screen, mod);
        }

        @Override
        public SearchColor getSearchColor() {
            return new TextSearchColor(searchType().color());
        }
    }

    public record CompoundTagSearch(String tag, String rhs, CompoundTagSearchType searchType) implements TagSearch {
        @Override
        public boolean matches(ModsScreen screen, Mod mod) {
            return searchType.matches().matches(screen, mod, rhs());
        }

        @Override
        public SearchColor getSearchColor() {
            return new TextSearchColor(searchType().color());
        }
    }
}
