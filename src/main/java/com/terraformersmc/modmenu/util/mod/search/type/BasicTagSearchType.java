package com.terraformersmc.modmenu.util.mod.search.type;

import com.terraformersmc.modmenu.util.mod.search.predicate.BasicModPredicate;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public record BasicTagSearchType(
        String search,
        BasicModPredicate matches,
        @Nullable TextColor color
) {

}
