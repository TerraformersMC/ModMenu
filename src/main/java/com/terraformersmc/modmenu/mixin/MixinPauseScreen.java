package com.terraformersmc.modmenu.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.ModMenuButtonWidget;
import com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget.MODS_SPRITE_DISABLED;
import static com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget.MODS_SPRITE_ENABLED;
import static com.terraformersmc.modmenu.gui.widget.SmallModMenuButtonWidget.MODS_SPRITE_FOCUSED;


@Mixin(PauseScreen.class)
public abstract class MixinPauseScreen extends Screen {
    protected MixinPauseScreen(Component title) {
        super(title);
    }

    @Definition(id = "helper", local = @Local(type = GridLayout.RowHelper.class, name = "helper"))
    @Definition(id = "addChild", method = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;ILnet/minecraft/client/gui/layouts/LayoutSettings;)Lnet/minecraft/client/gui/layouts/LayoutElement;")
    @Definition(id = "iconButtonRow", local = @Local(type = LinearLayout.class, name = "iconButtonRow"))
    @Expression("helper.addChild(iconButtonRow, 2, ?)")
    @Inject(method = "createPauseMenu", at = @At("MIXINEXTRAS:EXPRESSION"))
    private void insertModMenuIconButton(CallbackInfo ci, @Local(name = "iconButtonRow") LinearLayout iconButtonRow) {
        if (!ModMenuConfig.MODIFY_GAME_MENU.getValue()) return;
        ModMenuConfig.GameMenuButtonStyle style = ModMenuConfig.GAME_MENU_BUTTON_STYLE.getValue();
        if (style == ModMenuConfig.GameMenuButtonStyle.ICON) {
            iconButtonRow.addChild(new SmallModMenuButtonWidget(
                    0,
                    0,
                    20,
                    20,
                    ModMenu.createModsButtonText(false),
                    20,
                    20,
                    0,
                    0,
                    new WidgetSprites(
                            MODS_SPRITE_ENABLED,
                            MODS_SPRITE_DISABLED,
                            MODS_SPRITE_FOCUSED
                    ),
                    _ -> Minecraft.getInstance().gui.setScreen(new ModsScreen(this)),
                    ModMenu.createModsButtonText(false, true),
                    _ -> ModMenu.createModsButtonText(false).copy(),
                    false

            ));
        }

    }

    @Inject(method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;ILnet/minecraft/client/gui/layouts/LayoutSettings;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 1, shift = At.Shift.AFTER))
    private void insertModMenuFullButton(CallbackInfo ci, @Local(name = "helper") GridLayout.RowHelper helper) {
        if (!ModMenuConfig.MODIFY_GAME_MENU.getValue()) return;
        ModMenuConfig.GameMenuButtonStyle style = ModMenuConfig.GAME_MENU_BUTTON_STYLE.getValue();
        if (style == ModMenuConfig.GameMenuButtonStyle.INSERT) {
            final int fullWidthButton = 204; // PauseScreen.BUTTON_WIDTH_FULL
            helper.addChild(new ModMenuButtonWidget(
                    0,
                    0,
                    fullWidthButton,
                    20,
                    ModMenu.createModsButtonText(false),
                    this
            ), 2);
        }
    }
}
