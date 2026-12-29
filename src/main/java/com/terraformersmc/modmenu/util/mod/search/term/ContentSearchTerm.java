package com.terraformersmc.modmenu.util.mod.search.term;

import java.util.Locale;
import java.util.Random;

import com.terraformersmc.modmenu.util.mod.Mod;

import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchArgumentType;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class ContentSearchTerm extends SearchTerm<SearchArgumentType.StringSearch> {
    private final String content;

    public ContentSearchTerm(SearchArgumentType.StringSearch data) {
        super(data);
        this.content = data.content().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(Mod mod) {
        String modName = mod.getName().toLowerCase(Locale.ROOT);
        String modTranslatedName = mod.getTranslatedName().toLowerCase(Locale.ROOT);
        String modId = mod.getId().toLowerCase(Locale.ROOT);
        String modDescription = mod.getDescription().toLowerCase(Locale.ROOT);
        String modTranslatedDescription = mod.getDescription().toLowerCase(Locale.ROOT);
        String modSummary = mod.getSummary().toLowerCase(Locale.ROOT);

        return modName.contains(this.content) // Search mod name
                || modTranslatedName.contains(this.content) // Search mod translated name
                || modId.contains(this.content) // Search mod ID
                || modDescription.contains(this.content) // Search mod description
                || modTranslatedDescription.contains(this.content) // Search mod translated description
                || modSummary.contains(this.content) // Search mod summary
                || ContentSearchTerm.authorMatches(mod, this.content); // Search via author
    }

    @Override
    public @Nullable TextColor getColor() {
        Random random = new Random(content.hashCode());
        return TextColor.fromRgb(Mth.hsvToRgb(random.nextFloat(1f), random.nextFloat(0.7f, 0.8f), 0.9f));
    }

    private static boolean authorMatches(Mod mod, String query) {
        return mod.getAuthors().stream()
                .map(s -> s.toLowerCase(Locale.ROOT))
                .anyMatch(s -> s.contains(query));
    }
}
