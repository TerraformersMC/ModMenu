package com.terraformersmc.modmenu.util.mod.search.term;

import com.terraformersmc.modmenu.util.mod.Mod;

import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchArgumentType;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public abstract class SearchTerm<T extends SearchArgumentType.Search> {
    private final T data;

    public SearchTerm(T data) {
        this.data = data;
    }

    public T getData() {
        return this.data;
    }

    public abstract boolean matches(Mod mod);

    public abstract @Nullable TextColor getColor();

    public final Style getStyle() {
        return Style.EMPTY.withColor(this.getColor());
    }
}
