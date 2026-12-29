package com.terraformersmc.modmenu.util.mod.search;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchArgumentType;
import com.terraformersmc.modmenu.util.mod.search.term.BadgeSearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.ConfigurableSearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.ContentSearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.HasUpdateSearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.SearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.TermData;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

public class SearchQuery {
    private static final Pattern TERM_SEPARATOR = Pattern.compile("(\\s+|$)");

    private final List<SearchTerm> terms;

    protected SearchQuery(List<SearchTerm> terms) {
        this.terms = terms;
    }

//    protected FormattedCharSequence formatText(int start, int length) {
//        List<FormattedCharSequence> texts = new ArrayList<>();
//        int end = start + length;
//
//        for (SearchTerm term : this.terms) {
//            TermData data = term.getData();
//            String string = data.contentWithWhitespace();
//
//            int termStart = data.start();
//            int termEnd = termStart + string.length();
//
//            if (termEnd < start || termStart > end) {
//                continue;
//            } else if (termEnd > end) {
//                string = string.substring(0, end - termStart);
//            } else if (start > termStart) {
//                string = string.substring(start - termStart);
//            }
//
//            Style style = term.getStyle();
//            texts.add(FormattedCharSequence.forward(string, style));
//
//            start += string.length();
//        }
//
//        return FormattedCharSequence.composite(texts);
//    }

    protected boolean matches(Mod mod) {
        for (SearchTerm term : this.terms) {
            if (!term.matches(mod)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String toString() {
        return "SearchQuery{terms=" + this.terms + "}";
    }

    protected static SearchQuery parse(List<SearchArgumentType.Search> searches, ModsScreen screen) {
        List<SearchTerm> terms = new ArrayList<>();


        int start = 0;

        for (SearchArgumentType.Search search : searches) {
            SearchTerm term = SearchQuery.parseTerm(search, screen);
            terms.add(term);
        }

        return new SearchQuery(terms);
    }

    // TODO ideally this should be moved into SearchArgumentType
    protected static SearchTerm parseTerm(SearchArgumentType.Search search, ModsScreen screen) {
        return switch (search) {
            case SearchArgumentType.TagSearch s -> {
                BadgeSearchTerm term = getBadgeFromKeyword(s);
                if (term != null) {
                    yield term;
                } else if (SearchQuery.isKeyword(s.tag(), "modmenu.searchTerms.configurable")) {
                    yield new ConfigurableSearchTerm(s, screen);
                } else if (SearchQuery.isKeyword(s.tag(), "modmenu.searchTerms.hasUpdate")) {
                    yield new HasUpdateSearchTerm(s);
                }
                yield new ContentSearchTerm(new SearchArgumentType.StringSearch(s.tag())/*TODO error*/);
            }
            case SearchArgumentType.StringSearch s -> {
                yield new ContentSearchTerm(s);
            }
        };
//        String content = data.content();
//
//        if (content.startsWith("@")) {
//            String keyword = content.substring(1);
//
//            BadgeSearchTerm term = getBadgeFromKeyword(keyword, data);
//            if (term != null) {
//                return term;
//            } else if (SearchQuery.isKeyword(keyword, "modmenu.searchTerms.configurable")) {
//                return new ConfigurableSearchTerm(data, screen);
//            } else if (SearchQuery.isKeyword(keyword, "modmenu.searchTerms.hasUpdate")) {
//                return new HasUpdateSearchTerm(data);
//            }
//        }
//
//        return new ContentSearchTerm(data);
    }

    protected static @Nullable BadgeSearchTerm getBadgeFromKeyword(SearchArgumentType.TagSearch data) {
        for (Mod.Badge badge : Mod.Badge.values()) {
            if (isKeyword(data.tag(), badge.getSearchKey())) {
                return new BadgeSearchTerm(data, badge);
            }
        }
        return null;
    }

    protected static boolean isKeyword(String keyword, @Nullable String translationKey) {
        if (translationKey == null) return false;

        String translated = I18n.get(translationKey);

        for (String option : translated.split(" ")) {
            if (keyword.equals(option)) {
                return true;
            }
        }

        return false;
    }
}
