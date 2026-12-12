package com.terraformersmc.modmenu.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

public class ModIconSource implements SpriteSource {
    private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | FabricIconHandler");

    public static final Identifier MOD_ICONS = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "mod_icons");
    public static final Identifier MOD_ICONS_SHEET = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "textures/atlas/mod_icons.png");
    public static final AtlasManager.AtlasConfig MOD_ICONS_ATLAS_CONFIG = new AtlasManager.AtlasConfig(MOD_ICONS_SHEET, MOD_ICONS, false);
    private static final ModIconSource INSTANCE = new ModIconSource();
    public static final MapCodec<ModIconSource> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public void run(ResourceManager resourceManager, Output output) {
        for (Map.Entry<String, Mod> stringModEntry : ModMenu.MODS.entrySet()) {
            Path icon = stringModEntry.getValue().getIcon(512/*64 * Minecraft.getInstance().options.guiScale().get()*/);
            Identifier id = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, stringModEntry.getKey());
            output.add(id, new ModIconSpriteSource(icon, stringModEntry.getKey(), stringModEntry.getValue(), id));
        }
    }

    @Override
    public MapCodec<ModIconSource> codec() {
        return CODEC;
    }

    record ModIconSpriteSource(Path iconPath, String id, Mod mod, Identifier spriteId) implements DiscardableLoader {
        @Override
        public SpriteContents get(SpriteResourceLoader loader) {
            NativeImage icon = createIcon(iconPath);
            if (icon == null) {
                LOGGER.warn("Warning! Mod {} has a broken icon, loading default icon", id());
                return missing(spriteId);
            }
            return new SpriteContents(spriteId, new FrameSize(icon.getWidth(), icon.getHeight()), icon);
        }

        // Fake parent mods never have a null id, as FabricDummyParentMod fills it in if it's not
        private SpriteContents missing(Identifier id) {
            ModContainer modmenu = FabricLoader.getInstance().getModContainer(ModMenu.MOD_ID).orElseThrow();
            NativeImage unknownIcon = createIcon(modmenu.findPath("assets/" + ModMenu.MOD_ID + "/unknown_icon.png").orElseThrow());
            if (unknownIcon == null) {
                LOGGER.info("Missing the missing texture?");
                return MissingTextureAtlasSprite.create();
            }
            return new SpriteContents(id, new FrameSize(unknownIcon.getWidth(), unknownIcon.getHeight()), unknownIcon);
        }

        private @Nullable NativeImage createIcon(Path path) {
            try {
                try (InputStream inputStream = Files.newInputStream(path)) {
                    NativeImage image = NativeImage.read(Objects.requireNonNull(inputStream));
                    Validate.validState(image.getHeight() == image.getWidth(), "Must be square icon");
                    return image;
                }
            } catch (Exception e) {
                if (!iconPath().toString().equals("/assets/" + id() + "/icon.png")) {
                    LOGGER.error("Invalid mod icon for icon source {}: {}", id(), iconPath(), e);
                }

                return null;
            }

        }
    }
}
