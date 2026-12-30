package com.terraformersmc.modmenu.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.CommandNode;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.SearchCommandSuggestions;
import com.terraformersmc.modmenu.util.mod.search.color.InheritSearchColor;
import com.terraformersmc.modmenu.util.mod.search.color.NoSearchColor;
import com.terraformersmc.modmenu.util.mod.search.color.TextSearchColor;
import com.terraformersmc.modmenu.util.mod.search.term.InvertedSearchTerm;
import com.terraformersmc.modmenu.util.mod.search.term.SearchTerm;
import com.terraformersmc.modmenu.util.mod.search.SearchArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(CommandSuggestions.class)
public class MixinCommandSuggestions {
    @Shadow
    @Final
    private EditBox input;

    @Shadow
    @Final
    private Screen screen;

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Definition(id = "getSmartUsage", method = "Lcom/mojang/brigadier/CommandDispatcher;getSmartUsage(Lcom/mojang/brigadier/tree/CommandNode;Ljava/lang/Object;)Ljava/util/Map;")
    @Expression("@(this.minecraft.player.connection.getCommands().getSmartUsage(?, ?))")
    @WrapOperation(method = "*", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Map<CommandNode<ModsScreen>, String> fillNodeUsage(
            CommandDispatcher<ModsScreen> instance,
            CommandNode<ModsScreen> node,
            Object source,
            Operation<Map<CommandNode<ModsScreen>, String>> original,
            @Local(argsOnly = true) final SuggestionContext<ModsScreen> suggestionContext
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance, node, source);

        return ((ModsScreen) screen).dispatcher.getSmartUsage(suggestionContext.parent, ((ModsScreen) screen));
    }

    // This appears to be a lot but this is just cancelling a long chain so we don't get {@code NullPointerException}s
    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Expression("this.minecraft.player.connection.getCommands()")
    @WrapOperation(method = "*", at = @At("MIXINEXTRAS:EXPRESSION"))
    private @Nullable CommandDispatcher<ClientSuggestionProvider> nullOutGetCommands(
            ClientPacketListener instance,
            Operation<CommandDispatcher<ClientSuggestionProvider>> original
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Expression("this.minecraft.player.connection")
    @WrapOperation(method = "*", at = @At("MIXINEXTRAS:EXPRESSION"))
    private @Nullable ClientPacketListener nullOutConnection(
            LocalPlayer instance,
            Operation<ClientPacketListener> original
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Expression("this.minecraft.player")
    @WrapOperation(method = "*", at = @At("MIXINEXTRAS:EXPRESSION"))
    private @Nullable LocalPlayer nullOutPlayer(Minecraft instance, Operation<LocalPlayer> original) {
        if (!isSearchCommandSuggestions()) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getSuggestionsProvider", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getSuggestionsProvider()Lnet/minecraft/client/multiplayer/ClientSuggestionProvider;")
    @Expression("this.minecraft.player.connection.getSuggestionsProvider()")
    @WrapOperation(method = "*", at = @At("MIXINEXTRAS:EXPRESSION"))
    private @Nullable ClientSuggestionProvider nullOutGetSuggestionsProvider(
            ClientPacketListener instance,
            Operation<ClientSuggestionProvider> original
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance);
        return null;
    }

    @Definition(id = "y", local = @Local(type = int.class, name = "y"))
    @Expression("72")
    @ModifyExpressionValue(method = "showSuggestions", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int showSuggestions(int original) {
        if (!isSearchCommandSuggestions()) return original;
        return input.getBottom() + 2;
    }

    @Definition(id = "y", local = @Local(type = int.class, name = "y"))
    @Expression("@(72) + 12 * y")
    @ModifyExpressionValue(method = "extractUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int extractUsage(int original) {
        if (!isSearchCommandSuggestions()) return original;
        return input.getBottom() + 2;
    }

    @Definition(id = "clamp", method = "Lnet/minecraft/util/Mth;clamp(III)I")
    @Expression("clamp(?, ?, @(?))")
    @ModifyExpressionValue(method = {"updateUsageInfo", "showSuggestions"}, at = @At("MIXINEXTRAS:EXPRESSION"))
    private int updateUsageInfo(int original) {
        if (!isSearchCommandSuggestions()) return original;
        return Integer.MAX_VALUE;
    }

    @Definition(id = "startsWithSlash", local = @Local(type = boolean.class, name = "startsWithSlash"))
    @Expression("startsWithSlash = ?")
    @Inject(method = "updateCommandInfo", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void startsWithSlash(CallbackInfo ci, @Local(name = "startsWithSlash") LocalBooleanRef startsWithSlash) {
        if (!isSearchCommandSuggestions()) return;
        startsWithSlash.set(false);
    }

    @Definition(id = "isCommand", local = @Local(type = boolean.class, name = "isCommand"))
    @Expression("isCommand = ?")
    @Inject(method = "updateCommandInfo", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void setIsCommand(
            CallbackInfo ci,
            @Local(name = "command") String command,
            @Local(name = "isCommand") LocalBooleanRef isCommand
    ) {
        if (!isSearchCommandSuggestions()) return;
        isCommand.set(isCommand.get() && !command.isBlank());
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Expression("this.minecraft.player.connection.getCommands()")
    @WrapOperation(method = "updateCommandInfo", at = @At("MIXINEXTRAS:EXPRESSION"))
    private CommandDispatcher<ModsScreen> updateCommandInfo(
            ClientPacketListener instance,
            Operation<CommandDispatcher<ModsScreen>> original
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance);
        return ((ModsScreen) this.screen).dispatcher;
    }

    @Definition(id = "commands", local = @Local(type = CommandDispatcher.class, name = "commands"))
    @Definition(id = "parse", method = "Lcom/mojang/brigadier/CommandDispatcher;parse(Lcom/mojang/brigadier/StringReader;Ljava/lang/Object;)Lcom/mojang/brigadier/ParseResults;")
    @Expression("commands.parse(?, ?)")
    @WrapOperation(method = "updateCommandInfo", at = @At("MIXINEXTRAS:EXPRESSION"))
    private <S> ParseResults<S> updateCommandInfo(
            CommandDispatcher<S> instance,
            StringReader command,
            S source,
            Operation<ParseResults<S>> original
    ) {
        if (!isSearchCommandSuggestions()) return original.call(instance, command, source);
        return original.call(instance, command, screen);
    }

    @Definition(id = "ARGUMENT_STYLES", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;ARGUMENT_STYLES:Ljava/util/List;")
    @Definition(id = "get", method = "Ljava/util/List;get(I)Ljava/lang/Object;")
    @Definition(id = "nextColor", local = @Local(type = int.class, name = "nextColor"))
    @Expression("@(ARGUMENT_STYLES.get(nextColor))")
    @WrapOperation(method = "formatText", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static <E> E injectCustomColors(
            List<E> instance,
            int i,
            Operation<E> original,
            @Local(name = "argument") ParsedArgument<ClientSuggestionProvider, ?> argument
    ) {
        if (argument.getResult() instanceof SearchTerm searchTerm) {
            Style searchColor = switch (searchTerm.getSearchColor()) {
                case InheritSearchColor _ -> (Style) original.call(instance, i);
                case NoSearchColor _ -> Style.EMPTY;
                case TextSearchColor(TextColor color) -> Style.EMPTY.withColor(color);
            };
            if (searchTerm instanceof InvertedSearchTerm) {
                searchColor = searchColor.withShadowColor(ARGB.scaleRGB(TextColor.RED.getValue() | 0xFF000000, 0.25F));
            }

            return (E) searchColor;
        }
        return original.call(instance, i);
    }
    
    private @Unique boolean isSearchCommandSuggestions() {
        return (Object) this instanceof SearchCommandSuggestions;
    }

    @Mixin(CommandSuggestions.SuggestionsList.class)
    public static final class MixinSuggestionsList {
        @Definition(id = "keepSuggestions", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;keepSuggestions:Z")
        @Expression("?.keepSuggestions = ?")
        @WrapWithCondition(method = "useSuggestion", at = @At("MIXINEXTRAS:EXPRESSION"))
        private boolean clearAutoComplete(CommandSuggestions instance, boolean value, @Local(name = "suggestion") Suggestion suggestion) {
            return !(suggestion instanceof SearchArgumentType.ClearAutoCompleteSuggestion);
        }
    }
}
