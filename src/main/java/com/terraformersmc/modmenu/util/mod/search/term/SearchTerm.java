package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.util.mod.Mod;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public abstract class SearchTerm {
    private final TermData data;

    public SearchTerm(TermData data) {
        this.data = data;
    }

    public TermData getData() {
        return this.data;
    }

    public abstract boolean matches(Mod mod);

    public abstract @Nullable TextColor getColor();

    public final Style getStyle() {
        return Style.EMPTY.withColor(this.getColor());
    }
}
