package com.terraformersmc.modmenu.util.mod.search.type;

import com.terraformersmc.modmenu.util.mod.search.predicate.CompoundModPredicate;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;

public record CompoundTagSearchType(
        String search,
        CompoundModPredicate matches,
        AutocompleteProvider autocomplete,
        @Nullable TextColor color
) {

}
