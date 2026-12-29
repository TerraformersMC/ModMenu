package com.terraformersmc.modmenu.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.terraformersmc.modmenu.gui.ModsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@org.spongepowered.asm.mixin.Mixin(net.minecraft.client.gui.components.CommandSuggestions.class)
public interface AccessorCommandSuggestions {
    @Invoker
    static FormattedCharSequence callFormatText(final ParseResults<ClientSuggestionProvider> currentParse, final String text, final int offset) {
        throw new UnsupportedOperationException();
    }

    @Invoker
    static String callCalculateSuggestionSuffix(final String contents, final String suggestion) {
        throw new UnsupportedOperationException();
    }

    @Invoker
    FormattedCharSequence callFormatChat(final String text, final int offset);

    @Invoker
    void callRecomputeUsageBoxWidth();

    @Invoker
    List<FormattedCharSequence> callFillNodeUsage(final SuggestionContext<ClientSuggestionProvider> suggestionContext, final Style usageFormat);

    @Invoker
    void callUpdateUsageInfo(final @Nullable ParseResults<ModsScreen/*ClientSuggestionProvider*/> currentParse, final Suggestions suggestions);

    @Invoker
    static FormattedCharSequence callGetExceptionMessage(final CommandSyntaxException e) {
        throw new UnsupportedOperationException();
    }

    @Invoker
    static int callGetLastWordIndex(final String text) {
        throw new UnsupportedOperationException();
    }

    @Invoker
    static boolean callHasMessageArguments(final ParseResults<ModsScreen/*ClientSuggestionProvider*/> parseResults) {
        throw new UnsupportedOperationException();
    }

    @Invoker
    List<Suggestion> callSortSuggestions(final Suggestions suggestions);

    @Accessor
    boolean isCommandsAllowed();

    @Accessor
    void setCommandsAllowed(boolean commandsAllowed);

    @Accessor
    boolean isMessagesAllowed();

    @Accessor
    void setMessagesAllowed(boolean messagesAllowed);

    @Accessor
    boolean isAllowHiding();

    @Accessor
    void setAllowHiding(boolean allowHiding);

    @Accessor
    boolean isKeepSuggestions();

    @Accessor
    void setKeepSuggestions(boolean keepSuggestions);

    @Accessor
    boolean isAllowSuggestions();

    @Accessor
    void setAllowSuggestions(boolean allowSuggestions);

    @Accessor
    boolean isCurrentParseIsMessage();

    @Accessor
    void setCurrentParseIsMessage(boolean currentParseIsMessage);

    @Accessor
    boolean isCurrentParseIsCommand();

    @Accessor
    void setCurrentParseIsCommand(boolean currentParseIsCommand);

    @Accessor
    CommandSuggestions.@Nullable SuggestionsList getSuggestions();

    @Accessor
    void setSuggestions(CommandSuggestions.@Nullable SuggestionsList suggestions);

    @Accessor
    CompletableFuture<Suggestions> getPendingSuggestions();

    @Accessor
    void setPendingSuggestions(CompletableFuture<Suggestions> pendingSuggestions);

    @Accessor
    @Nullable ParseResults<ModsScreen/*ClientSuggestionProvider*/> getCurrentParse();

    @Accessor
    void setCurrentParse(@Nullable ParseResults<ModsScreen/*ClientSuggestionProvider*/> currentParse);

    @Accessor
    int getCommandUsageWidth();

    @Accessor
    void setCommandUsageWidth(int commandUsageWidth);

    @Accessor
    int getCommandUsagePosition();

    @Accessor
    void setCommandUsagePosition(int commandUsagePosition);

    @Accessor
    List<FormattedCharSequence> getCommandUsage();

    @Mutable
    @Accessor
    void setCommandUsage(List<FormattedCharSequence> commandUsage);

    @Accessor
    int getFillColor();

    @Mutable
    @Accessor
    void setFillColor(int fillColor);

    @Accessor
    boolean isAnchorToBottom();

    @Mutable
    @Accessor
    void setAnchorToBottom(boolean anchorToBottom);

    @Accessor
    int getSuggestionLineLimit();

    @Mutable
    @Accessor
    void setSuggestionLineLimit(int suggestionLineLimit);

    @Accessor
    int getLineStartOffset();

    @Mutable
    @Accessor
    void setLineStartOffset(int lineStartOffset);

    @Accessor
    boolean isOnlyShowIfCursorPastError();

    @Mutable
    @Accessor
    void setOnlyShowIfCursorPastError(boolean onlyShowIfCursorPastError);

    @Accessor
    boolean isCommandsOnly();

    @Mutable
    @Accessor
    void setCommandsOnly(boolean commandsOnly);

    @Accessor
    Font getFont();

    @Mutable
    @Accessor
    void setFont(Font font);

    @Accessor
    EditBox getInput();

    @Mutable
    @Accessor
    void setInput(EditBox input);

    @Accessor
    Screen getScreen();

    @Mutable
    @Accessor
    void setScreen(Screen screen);

    @Accessor
    Minecraft getMinecraft();

    @Mutable
    @Accessor
    void setMinecraft(Minecraft minecraft);

    @Accessor
    static Component getMESSAGES_NOT_ALLOWED_TEXT() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setMESSAGES_NOT_ALLOWED_TEXT(Component MESSAGES_NOT_ALLOWED_TEXT) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Component getCOMMANDS_NOT_ALLOWED_TEXT() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setCOMMANDS_NOT_ALLOWED_TEXT(Component COMMANDS_NOT_ALLOWED_TEXT) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static int getUSAGE_OFFSET_FROM_BOTTOM() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setUSAGE_OFFSET_FROM_BOTTOM(int USAGE_OFFSET_FROM_BOTTOM) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static int getLINE_HEIGHT() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setLINE_HEIGHT(int LINE_HEIGHT) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static List<Style> getARGUMENT_STYLES() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setARGUMENT_STYLES(List<Style> ARGUMENT_STYLES) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Style getUSAGE_FORMAT() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setUSAGE_FORMAT(Style USAGE_FORMAT) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Style getLITERAL_STYLE() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setLITERAL_STYLE(Style LITERAL_STYLE) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Style getUNPARSED_STYLE() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setUNPARSED_STYLE(Style UNPARSED_STYLE) {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Pattern getWHITESPACE_PATTERN() {
        throw new UnsupportedOperationException();
    }

    @Mutable
    @Accessor
    static void setWHITESPACE_PATTERN(Pattern WHITESPACE_PATTERN) {
        throw new UnsupportedOperationException();
    }
}
