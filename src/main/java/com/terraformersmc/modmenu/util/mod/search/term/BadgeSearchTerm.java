package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.util.mod.Mod;

import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchArgumentType;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public class BadgeSearchTerm extends SearchTerm<SearchArgumentType.TagSearch> {
    private final Mod.Badge badge;

    public BadgeSearchTerm(SearchArgumentType.TagSearch data, Mod.Badge badge) {
        super(data);
        this.badge = badge;
    }

    @Override
    public boolean matches(Mod mod) {
        return mod.getBadges().contains(this.badge);
    }

    @Override
    public @Nullable TextColor getColor() {
        return this.badge.getSearchColor();
    }
}
