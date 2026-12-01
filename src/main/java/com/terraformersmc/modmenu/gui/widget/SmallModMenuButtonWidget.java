package com.terraformersmc.modmenu.gui.widget;


import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class SmallModMenuButtonWidget extends SpriteIconButton.CenteredIcon {
    public static final ResourceLocation MODS_SPRITE_ENABLED = ResourceLocation.fromNamespaceAndPath(ModMenu.MOD_ID, "mods/enabled");
    public static final ResourceLocation MODS_SPRITE_DISABLED = ResourceLocation.fromNamespaceAndPath(ModMenu.MOD_ID, "mods/disabled");
    public static final ResourceLocation MODS_SPRITE_FOCUSED = ResourceLocation.fromNamespaceAndPath(ModMenu.MOD_ID, "mods/focused");

    public SmallModMenuButtonWidget(
            int x,
            int y,
            int width,
            int height,
            Component message,
            int spriteWidth,
            int spriteHeight,
            WidgetSprites sprite,
            OnPress onPress,
            @Nullable Component tooltip,
            @Nullable CreateNarration narration) {
        super(width, height, message, spriteWidth, spriteHeight, sprite, onPress, tooltip, narration);
        this.setPosition(x, y);
    }

    @Override
    public void renderWidget(GuiGraphics drawContext, int mouseX, int mouseY, float delta) {
        super.renderWidget(drawContext, mouseX, mouseY, delta);
        if (ModMenuConfig.BUTTON_UPDATE_BADGE.getValue() && ModMenu.areModUpdatesAvailable() && alpha >= 1.0f) {
            UpdateAvailableBadge.renderBadge(drawContext, this.getX() + this.width - 5, this.getY() - 3);
        }
    }
}
