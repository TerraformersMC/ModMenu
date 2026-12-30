package com.terraformersmc.modmenu.gui;

import com.google.common.base.Joiner;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.config.ModMenuConfigManager;
import com.terraformersmc.modmenu.gui.widget.DescriptionListWidget;
import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.gui.widget.SearchCommandSuggestions;
import com.terraformersmc.modmenu.gui.widget.entries.ModListEntry;
import com.terraformersmc.modmenu.util.DrawingUtil;
import com.terraformersmc.modmenu.util.ModMenuScreenTexts;
import com.terraformersmc.modmenu.util.TranslationUtil;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.ModBadgeRenderer;
import com.terraformersmc.modmenu.util.mod.search.ModSearch;
import com.terraformersmc.modmenu.util.mod.search.SearchArgumentType;
import com.terraformersmc.modmenu.util.mod.search.SearchCommand;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonLinks;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

public class ModsScreen extends Screen {
    private static final Identifier FILTERS_SPRITE_ENABLED = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "filters/enabled");
    private static final Identifier FILTERS_SPRITE_DISABLED= Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "filters/disabled");
    private static final Identifier FILTERS_SPRITE_FOCUSED = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "filters/focused");
    private static final Identifier CONFIGURE_SPRITE_ENABLED = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "configure/enabled");
    private static final Identifier CONFIGURE_SPRITE_DISABLED = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "configure/disabled");
    private static final Identifier CONFIGURE_SPRITE_FOCUSED = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "configure/focused");

    private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | ModsScreen");
    private final @Nullable Screen previousScreen;
    private @Nullable ModListEntry selected;
    private @Nullable ModBadgeRenderer modBadgeRenderer;
    private double scrollPercent = 0;
    private boolean keepFilterOptionsShown = false;
    private boolean init = false;
    private boolean filterOptionsShown = false;
    private static final int RIGHT_PANE_Y = 48;
    private int paneWidth;
    private int rightPaneX;
    private int searchBoxX;
    private int filtersX;
    private int filtersWidth;
    private int searchRowWidth;
    public final Set<String> showModChildren = new HashSet<>();
    public final CommandDispatcher<ModsScreen> dispatcher = SearchCommand.createCommandDispatcher();

    private @Nullable EditBox searchBox;
    private @Nullable ModSearch search;
    private @Nullable SpriteIconButton filtersButton;
    private @Nullable AbstractWidget sortingButton;
    private @Nullable AbstractWidget librariesButton;
    private @Nullable ModListWidget modList;
    private @Nullable SpriteIconButton configureButton;
    private @Nullable AbstractWidget websiteButton;
    private @Nullable AbstractWidget issuesButton;
    private @Nullable DescriptionListWidget descriptionListWidget;
    private @Nullable SearchCommandSuggestions commandSuggestions;

    public final Map<String, Boolean> modHasConfigScreen = new HashMap<>();
    public final Map<String, Throwable> modScreenErrors = new HashMap<>();

    private static final Component SEND_FEEDBACK_TEXT = Component.translatable("menu.sendFeedback");
    private static final Component REPORT_BUGS_TEXT = Component.translatable("menu.reportBugs");

    public ModsScreen(@Nullable Screen previousScreen) {
        super(ModMenuScreenTexts.TITLE);
        this.previousScreen = previousScreen;
    }

    @Override
    protected void init() {
        int paneY = ModMenuConfig.CONFIG_MODE.getValue() ? 48 : 48 + 19;
        this.paneWidth = this.width / 2 - 8;
        this.rightPaneX = this.width - this.paneWidth;

        // Mod list (initialized early for updateFiltersX)
        this.modList = new ModListWidget(this.minecraft,
                this.paneWidth,
                this.height - paneY - 36,
                paneY,
                ModMenuConfig.COMPACT_LIST.getValue() ? 23 : 36,
                this.modList,
                this
        );
        this.modList.setX(0);

        // Search box
        int filtersButtonSize = (ModMenuConfig.CONFIG_MODE.getValue() ? 0 : 22);
        int searchWidthMax = this.paneWidth - 32 - filtersButtonSize;
        int searchBoxWidth = ModMenuConfig.CONFIG_MODE.getValue() ? Math.min(200, searchWidthMax) : searchWidthMax;

        this.searchBoxX = this.paneWidth / 2 - searchBoxWidth / 2 - filtersButtonSize / 2;
        this.searchBox = new EditBox(this.font,
                this.searchBoxX,
                22,
                searchBoxWidth,
                20,
                this.searchBox,
                ModMenuScreenTexts.SEARCH
        );
        searchBox.setMaxLength(256);
        searchBox.setHint(Component.literal(SearchArgumentType.TAG_STRING));


        this.commandSuggestions = new SearchCommandSuggestions(this.minecraft, this, this.searchBox, this.font, true, true, 0, 7, false, 0xd0000000);
        this.commandSuggestions.setAllowSuggestions(false);
        this.commandSuggestions.updateCommandInfo();
        this.search = new ModSearch();

        this.onSearchUpdate(searchBox.getValue(), false);

        searchBox.setResponder(this::onSearchUpdate);

        // Filters button
        Component sortingText = ModMenuConfig.SORTING.getButtonText();
        Component librariesText = ModMenuConfig.SHOW_LIBRARIES.getButtonText();

        int sortingWidth = font.width(sortingText) + 28;
        int librariesWidth = font.width(librariesText) + 20;

        this.filtersWidth = librariesWidth + sortingWidth + 2;
        this.searchRowWidth = this.searchBoxX + searchBoxWidth + 22;

        this.updateFiltersX(true);

        if (!ModMenuConfig.CONFIG_MODE.getValue()) {
            this.filtersButton =
                    SpriteIconButton.builder(
                            ModMenuScreenTexts.TOGGLE_FILTER_OPTIONS,
                            button -> this.setFilterOptionsShown(!this.filterOptionsShown),
                            true
                    )
                    .size(20, 20)
                    .tooltip(ModMenuScreenTexts.TOGGLE_FILTER_OPTIONS)
                    .sprite(new WidgetSprites(
                            FILTERS_SPRITE_ENABLED,
                            FILTERS_SPRITE_DISABLED,
                            FILTERS_SPRITE_FOCUSED
                    ), 20, 20)
                    .build();
            this.filtersButton.setPosition(this.paneWidth / 2 + searchBoxWidth / 2 - 20 / 2 + 2, 22);
        }

        // Sorting button
        this.sortingButton = Button.builder(sortingText, button -> {
            ModMenuConfig.SORTING.cycleValue(this.minecraft.hasShiftDown() ? -1 : 1);
            ModMenuConfigManager.save();
            assert modList != null;
            modList.refreshEntries();
            button.setMessage(ModMenuConfig.SORTING.getButtonText());
        }).pos(this.filtersX, 45).size(sortingWidth, 20).build();

        // Show libraries button
        this.librariesButton = Button.builder(librariesText, button -> {
            var values = ModMenuConfig.LibraryVisibility.values();
            var value = ModMenuConfig.SHOW_LIBRARIES.getValue().ordinal();

            ModMenuConfig.SHOW_LIBRARIES.setValue(values[(values.length + value + (minecraft.hasShiftDown() ? -1 : 1) ) % values.length]);
            ModMenuConfigManager.save();
            assert modList != null;
            modList.refreshEntries();
            button.setMessage(ModMenuConfig.SHOW_LIBRARIES.getButtonText());
        }).pos(this.filtersX + sortingWidth + 2, 45).size(librariesWidth, 20).build();

        // Configure button
        if (!ModMenuConfig.HIDE_CONFIG_BUTTONS.getValue()) {
            this.configureButton =
                    SpriteIconButton.builder(
                            ModMenuScreenTexts.CONFIGURE,
                            button -> {
                                final String id = Objects.requireNonNull(selected).getMod().getId();
                                if (getModHasConfigScreen(id)) {
                                    this.safelyOpenConfigScreen(id);
                                } else {
                                    button.active = false;
                                }
                            },
                            true
                    )
                    .size(20,20)
                    .sprite(new WidgetSprites(
                            CONFIGURE_SPRITE_ENABLED,
                            CONFIGURE_SPRITE_DISABLED,
                            CONFIGURE_SPRITE_FOCUSED
                    ), 20, 20)
                    .build();
            this.configureButton.setPosition(width - 24, RIGHT_PANE_Y);
        }

        // Website button
        int urlButtonWidths = this.paneWidth / 2 - 2;
        int cappedButtonWidth = Math.min(urlButtonWidths, 200);
        this.websiteButton = Button.builder(ModMenuScreenTexts.WEBSITE, button -> {
                    final Mod mod = Objects.requireNonNull(selected).getMod();
                    boolean isMinecraft = selected.getMod().getId().equals("minecraft");
                    if (isMinecraft) {
                        var url = SharedConstants.getCurrentVersion().stable() ? CommonLinks.RELEASE_FEEDBACK : CommonLinks.SNAPSHOT_FEEDBACK;
                        ConfirmLinkScreen.confirmLinkNow(this, url, true);
                    } else {
                        var url = mod.getWebsite();
                        if (url != null) {
                            ConfirmLinkScreen.confirmLinkNow(this, URI.create(url), false);
                        }
                    }
                })
                .pos(this.rightPaneX + (urlButtonWidths / 2) - (cappedButtonWidth / 2), RIGHT_PANE_Y + 36)
                .size(Math.min(urlButtonWidths, 200), 20)
                .build();

        // Issues button
        this.issuesButton = Button.builder(ModMenuScreenTexts.ISSUES, button -> {
                    final Mod mod = Objects.requireNonNull(selected).getMod();
                    boolean isMinecraft = selected.getMod().getId().equals("minecraft");
                    if (isMinecraft) {
                        ConfirmLinkScreen.confirmLinkNow(this, CommonLinks.SNAPSHOT_BUGS_FEEDBACK, true);
                    } else {
                        var url = mod.getIssueTracker();
                        if (url != null) {
                            ConfirmLinkScreen.confirmLinkNow(this, URI.create(url), false);
                        }
                    }
                })
                .pos(this.rightPaneX + urlButtonWidths + 4 + (urlButtonWidths / 2) - (cappedButtonWidth / 2), RIGHT_PANE_Y + 36)
                .size(Math.min(urlButtonWidths, 200), 20)
                .build();

        // Description list
        this.descriptionListWidget = new DescriptionListWidget(
                this.minecraft,
                this.paneWidth,
                this.height - RIGHT_PANE_Y - 96,
                RIGHT_PANE_Y + 60,
                font.lineHeight + 1,
                this.descriptionListWidget,
                this
        );
        this.descriptionListWidget.setX(this.rightPaneX);

        // Mods folder button
        AbstractWidget modsFolderButton = Button.builder(ModMenuScreenTexts.MODS_FOLDER, button -> Blaze3D.openUri(getModsFolder().toUri())).pos(this.width / 2 - 154, this.height - 28).size(150, 20).build();

        // Done button
        AbstractWidget doneButton = Button.builder(CommonComponents.GUI_DONE, button -> minecraft.gui.setScreen(previousScreen)).pos(this.width / 2 + 4, this.height - 28).size(150, 20).build();

        // Initialize data
        modList.finalizeInit();
        descriptionListWidget.finalizeInit();
        this.setFilterOptionsShown(this.keepFilterOptionsShown && this.filterOptionsShown);

        // Add children
        this.addWidget(this.searchBox);
        this.setInitialFocus(this.searchBox);
        if (this.filtersButton != null) {
            this.addRenderableWidget(this.filtersButton);
        }

        this.addRenderableWidget(this.sortingButton);
        this.addRenderableWidget(this.librariesButton);
        this.addWidget(this.modList);
        if (this.configureButton != null) {
            this.addRenderableWidget(this.configureButton);
        }

        this.addRenderableWidget(this.websiteButton);
        this.addRenderableWidget(this.issuesButton);
        this.addWidget(this.descriptionListWidget);
        this.addRenderableWidget(modsFolderButton);
        this.addRenderableWidget(doneButton);

        this.init = true;
        this.keepFilterOptionsShown = true;
    }

    private void onSearchUpdate(String val) {
        onSearchUpdate(val, true);
    }

    private void onSearchUpdate(String val, boolean refreshEntries) {
        assert this.commandSuggestions != null;

        boolean empty = val.isEmpty();
        this.commandSuggestions.setAllowSuggestions(!empty);
        this.commandSuggestions.updateCommandInfo();
        try {
            if (empty) {
                getSearch().setMatches(_ -> true);
            } else {
                this.dispatcher.execute(val.stripTrailing(), this);
            }
            if (refreshEntries) {
                this.modList.refreshEntries(false);
            }
        } catch (CommandSyntaxException _) {

        }
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        assert this.commandSuggestions != null;
        return acceptSuggestionInput() && this.commandSuggestions.keyPressed(input) || super.keyPressed(input) || Objects.requireNonNull(this.searchBox).keyPressed(input);
    }

    @Override
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        assert this.commandSuggestions != null;
        return acceptSuggestionInput() && this.commandSuggestions.mouseScrolled(scrollY) || super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        assert this.commandSuggestions != null;
        return acceptSuggestionInput() && this.commandSuggestions.mouseClicked(event) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        assert this.searchBox != null;
        return this.searchBox.charTyped(input);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
        super.extractRenderState(drawContext, mouseX, mouseY, delta);
        ModListEntry selectedEntry = selected;
        if (selectedEntry != null) {
            assert this.descriptionListWidget != null;
            this.descriptionListWidget.extractRenderState(drawContext, mouseX, mouseY, delta);
        }

        assert this.modList != null;
        this.modList.extractRenderState(drawContext, mouseX, mouseY, delta);
        assert this.searchBox != null;
        this.searchBox.extractRenderState(drawContext, mouseX, mouseY, delta);
        drawContext.centeredText(this.font, this.title, this.modList.getWidth() / 2, 8, 0xFFFFFFFF);
        int grayColor = 0xFFAAAAAA;
        if (!ModMenuConfig.DISABLE_DRAG_AND_DROP.getValue()) {
            drawContext.centeredText(
                    this.font,
                    ModMenuScreenTexts.DROP_INFO_LINE_1,
                    this.width - this.modList.getWidth() / 2,
                    RIGHT_PANE_Y / 2 - minecraft.font.lineHeight - 1,
                    grayColor
            );
            drawContext.centeredText(
                    this.font,
                    ModMenuScreenTexts.DROP_INFO_LINE_2,
                    this.width - this.modList.getWidth() / 2,
                    RIGHT_PANE_Y / 2 + 1,
                    grayColor
            );
        }

        if (!ModMenuConfig.CONFIG_MODE.getValue()) {
            Component fullModCount = this.computeModCountText(true, false);
            if (!ModMenuConfig.CONFIG_MODE.getValue() && this.updateFiltersX(false)) {
                if (this.filterOptionsShown) {
                    if (font.width(fullModCount) <= this.filtersX - 5) {
                        drawContext.text(
                                font,
                                fullModCount.getVisualOrderText(),
                                this.searchBoxX,
                                52,
                                0xFFFFFFFF,
                                true
                        );
                    } else {
                        drawContext.text(
                                font,
                                computeModCountText(false, false).getVisualOrderText(),
                                this.searchBoxX,
                                46,
                                0xFFFFFFFF,
                                true
                        );
                        drawContext.text(
                                font,
                                computeLibraryCountText(false).getVisualOrderText(),
                                this.searchBoxX,
                                57,
                                0xFFFFFFFF,
                                true
                        );
                    }
                } else {
                    if (font.width(fullModCount) <= modList.getWidth() - 5) {
                        drawContext.text(font,
                                fullModCount.getVisualOrderText(),
                                this.searchBoxX,
                                52,
                                0xFFFFFFFF,
                                true
                        );
                    } else {
                        drawContext.text(
                                font,
                                computeModCountText(false, false).getVisualOrderText(),
                                this.searchBoxX,
                                46,
                                0xFFFFFFFF,
                                true
                        );
                        drawContext.text(
                                font,
                                computeLibraryCountText(false).getVisualOrderText(),
                                this.searchBoxX,
                                57,
                                0xFFFFFFFF,
                                true
                        );
                    }
                }
            }
        }

        if (selectedEntry != null) {
            Mod mod = selectedEntry.getMod();
            int x = this.rightPaneX;
            if ("java".equals(mod.getId())) {
                DrawingUtil.drawRandomVersionBackground(mod, drawContext, x, RIGHT_PANE_Y, 32, 32);
            }

            drawContext.blit(RenderPipelines.GUI_TEXTURED, this.selected.getIconTexture(), x, RIGHT_PANE_Y, 0.0F, 0.0F, 32, 32, 32, 32, 0xFFFFFFFF);
            int lineSpacing = font.lineHeight + 1;
            int imageOffset = 36;
            Component name = Component.literal(mod.getTranslatedName());
            FormattedText trimmedName = name;
            int maxNameWidth = this.width - (x + imageOffset);
            if (font.width(name) > maxNameWidth) {
                FormattedText ellipsis = FormattedText.of("...");
                trimmedName = FormattedText.composite(font.substrByWidth(name, maxNameWidth - font.width(ellipsis)), ellipsis);
            }

            drawContext.text(
                    font,
                    Language.getInstance().getVisualOrder(trimmedName),
                    x + imageOffset,
                    RIGHT_PANE_Y + 1,
                    0xFFFFFFFF,
                    true
            );

            if (mouseX > x + imageOffset && mouseY > RIGHT_PANE_Y + 1 &&
                    mouseY < RIGHT_PANE_Y + 1 + font.lineHeight &&
                    mouseX < x + imageOffset + font.width(trimmedName)) {
                drawContext.setTooltipForNextFrame(ModMenuScreenTexts.modIdTooltip(mod.getId()), mouseX, mouseY);
            }

            if (this.init || modBadgeRenderer == null || modBadgeRenderer.getMod() != mod) {
                modBadgeRenderer = new ModBadgeRenderer(
                        x + imageOffset + minecraft.font.width(trimmedName) + 2,
                        RIGHT_PANE_Y,
                        width - 28,
                        selectedEntry.mod,
                        this
                );
                this.init = false;
            }

            if (!ModMenuConfig.HIDE_BADGES.getValue()) {
                modBadgeRenderer.draw(drawContext, mouseX, mouseY);
            }

            if (mod.isReal()) {
                drawContext.text(
                        font,
                        mod.getPrefixedVersion(),
                        x + imageOffset,
                        RIGHT_PANE_Y + 2 + lineSpacing,
                        0xFFAAAAAA,
                        true
                );
            }

            String authors;
            List<String> names = mod.getAuthors();
            if (!names.isEmpty()) {
                if (names.size() > 1) {
                    authors = Joiner.on(", ").join(names);
                } else {
                    authors = names.getFirst();
                }

                DrawingUtil.drawWrappedString(
                        drawContext,
                        I18n.get("modmenu.authorPrefix", authors),
                        x + imageOffset,
                        RIGHT_PANE_Y + 2 + lineSpacing * 2,
                        this.paneWidth - imageOffset - 4,
                        1,
                        0xFFAAAAAA
                );
            }
        }

        if (acceptSuggestionInput()) {
            assert this.commandSuggestions != null;
            this.commandSuggestions.extractRenderState(drawContext, mouseX, mouseY);
        }
    }

    private Component computeModCountText(boolean includeLibs, boolean onInit) {
        int[] rootMods = formatModCount(ModMenu.ROOT_MODS.values()
                .stream()
                .filter(mod -> !mod.isHidden() && !mod.getBadges().contains(Mod.Badge.LIBRARY))
                .map(Mod::getId)
                .collect(Collectors.toSet()), onInit);
        if (includeLibs && !onInit) {
            var visibility = ModMenuConfig.SHOW_LIBRARIES.getValue();

            int[] rootLibs = formatModCount(ModMenu.ROOT_MODS.values()
                    .stream()
                    .filter(mod -> !mod.isHidden() && mod.getBadges().contains(Mod.Badge.LIBRARY) && !visibility.hideMod(mod, getModHasConfigScreen(mod.getId())))
                    .map(Mod::getId)
                    .collect(Collectors.toSet()), false);

            if (rootLibs.length == 1 && rootLibs[0] != 0 || rootLibs.length == 2 && rootLibs[1] != 0) {
                return TranslationUtil.translateNumeric("modmenu.showingModsLibraries", rootMods, rootLibs);
            }
        }

        return TranslationUtil.translateNumeric("modmenu.showingMods", rootMods);
    }

    private Component computeLibraryCountText(boolean onInit) {
        var visibility = ModMenuConfig.SHOW_LIBRARIES.getValue();
        if (!onInit) {
            int[] rootLibs = formatModCount(ModMenu.ROOT_MODS.values()
                    .stream()
                    .filter(mod -> !mod.isHidden() && mod.getBadges().contains(Mod.Badge.LIBRARY) && !visibility.hideMod(mod, this.getModHasConfigScreen(mod.getId())))
                    .map(Mod::getId)
                    .collect(Collectors.toSet()), false);
            return TranslationUtil.translateNumeric("modmenu.showingLibraries", rootLibs);
        } else {
            return Component.empty();
        }
    }

    private int[] formatModCount(Set<String> set, boolean allVisible) {
        assert this.modList != null;
        int visible = this.modList.getDisplayedCountFor(set);
        int total = set.size();
        if (visible == total || allVisible) {
            return new int[]{total};
        } else {
            return new int[]{visible, total};
        }
    }

    @Override
    protected void changeFocus(ComponentPath componentPath) {
        super.changeFocus(componentPath);
        if (commandSuggestions != null) commandSuggestions.setAllowSuggestions(acceptSuggestionInput());
    }

    private boolean acceptSuggestionInput() {
        return this.searchBox != null && !this.searchBox.getValue().isEmpty() && searchBox.isFocused();
    }

    @Override
    public void onClose() {
        assert this.modList != null;
        this.modList.close();
        this.minecraft.gui.setScreen(this.previousScreen);
    }

    private void setFilterOptionsShown(boolean filterOptionsShown) {
        this.filterOptionsShown = filterOptionsShown;
        assert this.sortingButton != null;
        this.sortingButton.visible = filterOptionsShown;
        assert this.librariesButton != null;
        this.librariesButton.visible = filterOptionsShown;
    }

    public @Nullable ModListEntry getSelectedEntry() {
        return selected;
    }

    public void updateSelectedEntry(@Nullable ModListEntry entry) {
        if (entry == null) {
            return;
        }

        this.selected = entry;
        String modId = selected.getMod().getId();

        assert this.descriptionListWidget != null;
        this.descriptionListWidget.updateSelectedMod(selected.getMod());

        if (this.configureButton != null) {
            this.configureButton.active = getModHasConfigScreen(modId);
            this.configureButton.visible =
                    getModHasConfigScreen(modId) || modScreenErrors.containsKey(modId);

            if (modScreenErrors.containsKey(modId)) {
                Throwable e = modScreenErrors.get(modId);
                this.configureButton.setTooltip(Tooltip.create(ModMenuScreenTexts.configureError(modId, e)));
            } else {
                this.configureButton.setTooltip(Tooltip.create(ModMenuScreenTexts.CONFIGURE));
            }
        }

        boolean isMinecraft = modId.equals("minecraft");
        assert this.websiteButton != null;
        this.websiteButton.setMessage(isMinecraft ? SEND_FEEDBACK_TEXT : ModMenuScreenTexts.WEBSITE);
        assert this.issuesButton != null;
        this.issuesButton.setMessage(isMinecraft ? REPORT_BUGS_TEXT : ModMenuScreenTexts.ISSUES);

        this.websiteButton.visible = true;
        this.websiteButton.active = isMinecraft || selected.getMod().getWebsite() != null;

        this.issuesButton.visible = true;
        this.issuesButton.active = isMinecraft || selected.getMod().getIssueTracker() != null;
    }

    public void updateScrollPercent(double scrollPercent) {
        this.scrollPercent = scrollPercent;
    }

    public ModSearch getSearch() {
        assert this.search != null;
        return this.search;
    }

    private boolean updateFiltersX(boolean onInit) {
        if ((this.filtersWidth + font.width(this.computeModCountText(true, onInit)) + 20) >= this.searchRowWidth &&
                ((this.filtersWidth + font.width(this.computeModCountText(false, onInit)) + 20) >= this.searchRowWidth ||
                        (this.filtersWidth + font.width(this.computeLibraryCountText(onInit)) + 20) >= this.searchRowWidth
                )) {
            this.filtersX = this.paneWidth / 2 - this.filtersWidth / 2;
            return !filterOptionsShown;
        } else {
            this.filtersX = this.searchRowWidth - this.filtersWidth + 1;
            return true;
        }
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        Path modsDirectory = FabricLoader.getInstance().getGameDir().resolve("mods");

        // Filter out none mods
        List<Path> mods = paths.stream().filter(ModsScreen::isValidMod).toList();
        if (mods.isEmpty()) {
            return;
        }

        String modList = mods.stream().map(Path::getFileName).map(Path::toString).collect(Collectors.joining(", "));
        this.minecraft.gui.setScreen(new ConfirmScreen((value) -> {
            if (value) {
                boolean allSuccessful = true;
                for (Path path : mods) {
                    try {
                        Files.copy(path, modsDirectory.resolve(path.getFileName()));
                    } catch (IOException e) {
                        LOGGER.warn("Failed to copy mod from {} to {}", path, modsDirectory.resolve(path.getFileName()));
                        SystemToast.onPackCopyFailure(minecraft, path.toString());
                        allSuccessful = false;
                        break;
                    }
                }

                if (allSuccessful) {
                    SystemToast.add(minecraft.gui.toastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, ModMenuScreenTexts.DROP_SUCCESSFUL_LINE_1, ModMenuScreenTexts.DROP_SUCCESSFUL_LINE_2);
                }
            }
            this.minecraft.gui.setScreen(this);
        }, ModMenuScreenTexts.DROP_CONFIRM, Component.literal(modList)));
    }

    private static boolean isValidMod(Path mod) {
        try (JarFile jarFile = new JarFile(mod.toFile())) {
            var isFabricMod = jarFile.getEntry("fabric.mod.json") != null;
            if (!ModMenu.RUNNING_QUILT) {
                return isFabricMod;
            } else {
                return isFabricMod || jarFile.getEntry("quilt.mod.json") != null;
            }
        } catch (IOException e) {
            return false;
        }
    }

    private static Path getModsFolder() {
        ModContainer container = FabricLoader.getInstance().getModContainer(ModMenu.MOD_ID).orElseThrow();

        while (container.getContainingMod().isPresent()) {
            container = container.getContainingMod().get();
        }

        if (container.getOrigin().getKind() == ModOrigin.Kind.PATH) {
            return container.getOrigin().getPaths().getFirst().getParent();
        } else {
            // Fall back on the old behavior
            return FabricLoader.getInstance().getGameDir().resolve("mods");
        }
    }

    public boolean getModHasConfigScreen(String modId) {
        if (this.modScreenErrors.containsKey(modId)) {
            return false;
        } else {
            return this.modHasConfigScreen.computeIfAbsent(modId, ModMenu::hasConfigScreen);
        }
    }

    public void safelyOpenConfigScreen(String modId) {
        try {
            Screen screen = ModMenu.getConfigScreen(modId, this);
            if (screen != null) {
                this.minecraft.gui.setScreen(screen);
            }
        } catch (java.lang.NoClassDefFoundError e) {
            LOGGER.warn("The '{}' mod config screen is not available because {} is missing.", modId, e.getLocalizedMessage());
            modScreenErrors.put(modId, e);
        } catch (Throwable e) {
            LOGGER.error("Error from mod '{}'", modId, e);
            modScreenErrors.put(modId, e);
        }
    }

    @Override
    protected Component getUsageNarration() {
        return acceptSuggestionInput() && this.commandSuggestions != null && this.commandSuggestions.isVisible() ? this.commandSuggestions.getUsageNarration() : super.getUsageNarration();
    }
}
