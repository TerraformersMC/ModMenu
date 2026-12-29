package com.terraformersmc.modmenu.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.tree.CommandNode;
import com.terraformersmc.modmenu.util.mod.search.brigadier.Sandbox;
import com.terraformersmc.modmenu.util.mod.search.brigadier.SearchCommandSuggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;

@Mixin(CommandSuggestions.class)
public class MixinCommandSuggestions {
    @Shadow
    @Final
    private EditBox input;

    @WrapMethod(method = "fillNodeUsage")
    List<FormattedCharSequence> a(SuggestionContext<ClientSuggestionProvider> suggestionContext, Style usageFormat, Operation<List<FormattedCharSequence>> original) {
        try {
            return original.call(suggestionContext, usageFormat);
        } catch (Throwable t) {
            t.printStackTrace();
            throw t;
        }
    }
    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Definition(id = "getSmartUsage", method = "Lcom/mojang/brigadier/CommandDispatcher;getSmartUsage(Lcom/mojang/brigadier/tree/CommandNode;Ljava/lang/Object;)Ljava/util/Map;")
    @Expression("@(this.minecraft.player.connection.getCommands().getSmartUsage(?, ?))")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Map<CommandNode<Object>, String> fillNodeUsage(CommandDispatcher<Object> instance, CommandNode<Object> node, Object source, Operation<Map<CommandNode<Object>, String>> original, @Local(argsOnly = true) final SuggestionContext<Object> suggestionContext) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance, node, source);

        return Sandbox.DISPATCHER
                .getSmartUsage(suggestionContext.parent, new Object());
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Definition(id = "getSmartUsage", method = "Lcom/mojang/brigadier/CommandDispatcher;getSmartUsage(Lcom/mojang/brigadier/tree/CommandNode;Ljava/lang/Object;)Ljava/util/Map;")
    @Expression("@(this.minecraft.player.connection.getCommands()).getSmartUsage(?, ?)")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private CommandDispatcher<ClientSuggestionProvider> fillNodeUsage(ClientPacketListener instance, Operation<CommandDispatcher<ClientSuggestionProvider>> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Definition(id = "getSmartUsage", method = "Lcom/mojang/brigadier/CommandDispatcher;getSmartUsage(Lcom/mojang/brigadier/tree/CommandNode;Ljava/lang/Object;)Ljava/util/Map;")
    @Expression("@(this.minecraft.player.connection).getCommands().getSmartUsage(?, ?)")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private ClientPacketListener fillNodeUsage(LocalPlayer instance, Operation<ClientPacketListener> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getCommands", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    @Definition(id = "getSmartUsage", method = "Lcom/mojang/brigadier/CommandDispatcher;getSmartUsage(Lcom/mojang/brigadier/tree/CommandNode;Ljava/lang/Object;)Ljava/util/Map;")
    @Expression("@(this.minecraft.player).connection.getCommands().getSmartUsage(?, ?)")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private LocalPlayer fillNodeUsage(Minecraft instance, Operation<LocalPlayer> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getSuggestionsProvider", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getSuggestionsProvider()Lnet/minecraft/client/multiplayer/ClientSuggestionProvider;")
    @Expression("@(this.minecraft.player.connection.getSuggestionsProvider())")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private ClientSuggestionProvider fillNodeUsage2(ClientPacketListener instance, Operation<ClientSuggestionProvider> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getSuggestionsProvider", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getSuggestionsProvider()Lnet/minecraft/client/multiplayer/ClientSuggestionProvider;")
    @Expression("@(this.minecraft.player.connection).getSuggestionsProvider()")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private ClientPacketListener fillNodeUsage2(LocalPlayer instance, Operation<ClientPacketListener> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/gui/components/CommandSuggestions;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "player", field = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/player/LocalPlayer;")
    @Definition(id = "connection", field = "Lnet/minecraft/client/player/LocalPlayer;connection:Lnet/minecraft/client/multiplayer/ClientPacketListener;")
    @Definition(id = "getSuggestionsProvider", method = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getSuggestionsProvider()Lnet/minecraft/client/multiplayer/ClientSuggestionProvider;")
    @Expression("@(this.minecraft.player).connection.getSuggestionsProvider()")
    @WrapOperation(method = "fillNodeUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private LocalPlayer fillNodeUsage2(Minecraft instance, Operation<LocalPlayer> original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original.call(instance);
        return null;
    }

    @Definition(id = "y", local = @Local(type = int.class, name = "y"))
    @Expression("72")
    @ModifyExpressionValue(method = "showSuggestions", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int showSuggestions(int original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original;
        return input.getBottom() + 2;
    }

    @Definition(id = "y", local = @Local(type = int.class, name = "y"))
    @Expression("@(72) + 12 * y")
    @ModifyExpressionValue(method = "extractUsage", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int extractUsage(int original) {
        if (!((Object) this instanceof SearchCommandSuggestions)) return original;
        return input.getBottom() + 2;
    }
}
