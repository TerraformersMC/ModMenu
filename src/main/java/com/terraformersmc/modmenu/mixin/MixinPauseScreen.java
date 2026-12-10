package com.terraformersmc.modmenu.mixin;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.event.ModMenuEventHandler;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.ModMenuButtonWidget;
import com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.WidgetSprites;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget.*;

@Mixin(PauseScreen.class)
public abstract class MixinPauseScreen extends Screen {
    protected MixinPauseScreen(Component title) {
        super(title);
    }

    @Accessor
    private static Tooltip getCUSTOM_OPTIONS_TOOLTIP() {
        throw new AssertionError();
    }

    @Inject(method = "createPauseMenu", at = @At("TAIL"))
    private void onCreatePauseMenu(CallbackInfo ci) {
        List<AbstractWidget> buttons = Screens.getButtons(this);

        if (ModMenuConfig.MODIFY_GAME_MENU.getValue()) {
            int modsButtonIndex = -1;
            final int spacing = 24;
            int buttonsY = this.height / 4 + 8;
            ModMenuConfig.GameMenuButtonStyle style = ModMenuConfig.GAME_MENU_BUTTON_STYLE.getValue();
            int vanillaButtonsY = this.height / 4 + 72 - 16 + 1;
            final int fullWidthButton = 204;
            for (int i = 0; i < buttons.size(); i++) {
                LayoutElement widget = buttons.get(i);
                if (style == ModMenuConfig.GameMenuButtonStyle.INSERT) {
                    if (!(widget instanceof AbstractWidget button) || button.visible) {
                        ModMenuEventHandler.shiftButtons(widget, modsButtonIndex == -1 || ModMenuEventHandler.buttonHasText(widget, "menu.reportBugs", "menu.server_links") || ModMenuEventHandler.buttonHasTooltip(widget, getCUSTOM_OPTIONS_TOOLTIP()), spacing);
                        if (modsButtonIndex == -1) {
                            buttonsY = widget.getY();
                        }
                    }
                }

                boolean isShortFeedback = ModMenuEventHandler.buttonHasText(widget, "menu.feedback");
                boolean isLongFeedback = ModMenuEventHandler.buttonHasText(widget, "menu.sendFeedback");
                if (isShortFeedback || isLongFeedback) {
                    modsButtonIndex = i + 1;
                    vanillaButtonsY = widget.getY();
                    if (style == ModMenuConfig.GameMenuButtonStyle.REPLACE) {
                        buttons.set(i, new ModMenuButtonWidget(
                                widget.getX(),
                                widget.getY(),
                                isShortFeedback ? widget.getWidth() : fullWidthButton,
                                widget.getHeight(),
                                ModMenu.createModsButtonText(false),
                                this
                        ));
                        buttons.stream()
                                .filter(w -> ModMenuEventHandler.buttonHasText(w, "menu.reportBugs"))
                                .forEach(w -> {
                                    if (w instanceof AbstractWidget cw) {
                                        cw.visible = false;
                                        cw.active = false;
                                    }
                                });
                    } else {
                        modsButtonIndex = i + 1;
                        if (!(widget instanceof AbstractWidget button) || button.visible) {
                            buttonsY = widget.getY();
                        }
                    }
                }
            }

            if (modsButtonIndex != -1) {
                if (style == ModMenuConfig.GameMenuButtonStyle.INSERT) {
                    buttons.add(modsButtonIndex, new ModMenuButtonWidget(
                            this.width / 2 - 102,
                            buttonsY + spacing,
                            fullWidthButton,
                            20,
                            ModMenu.createModsButtonText(false),
                            this
                    ));
                } else if (style == ModMenuConfig.GameMenuButtonStyle.ICON) {
                    buttons.add(modsButtonIndex, new SmallModMenuButtonWidget(
                            this.width / 2 + 4 + 100 + 2,
                            vanillaButtonsY,
                            20,
                            20,
                            ModMenu.createModsButtonText(false),
                            20,
                            20,
                            new WidgetSprites(
                                    MODS_SPRITE_ENABLED,
                                    MODS_SPRITE_DISABLED,
                                    MODS_SPRITE_FOCUSED
                            ),
                            button -> Minecraft.getInstance().setScreen(new ModsScreen(this)),
                            ModMenu.createModsButtonText(false, true),
                            null
                    ));
                }
            }
        }
    }
}
