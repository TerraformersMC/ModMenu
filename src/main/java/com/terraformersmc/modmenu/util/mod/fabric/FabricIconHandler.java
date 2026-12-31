package com.terraformersmc.modmenu.util.mod.fabric;

import com.mojang.blaze3d.platform.NativeImage;
import com.terraformersmc.modmenu.ModMenu;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class FabricIconHandler implements Closeable {
    private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | FabricIconHandler");

    private final Map<Path, DynamicTexture> modIconCache = new HashMap<>();

    public @Nullable DynamicTexture createIcon(ModContainer iconSource, String iconPath) {
        try {
            Path path = iconSource.getPath(iconPath);
            DynamicTexture cachedIcon = getCachedModIcon(path);

            if (cachedIcon != null) {
                return cachedIcon;
            }

            try (InputStream inputStream = Files.newInputStream(path)) {
                NativeImage image = NativeImage.read(Objects.requireNonNull(inputStream));
                try {
                    Validate.validState(image.getHeight() == image.getWidth(), "Must be square icon");
                    DynamicTexture tex = new DynamicTexture(() -> Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, iconPath).toString(), image);
                    cacheModIcon(path, tex);

                    return tex;
                } catch (Throwable t) {
                    image.close();
                    throw t;
                }
            }
        } catch (IllegalStateException e) {
            if ("Must be square icon".equals(e.getMessage())) {
                LOGGER.error("Mod icon must be a square for icon source {}: {}",
                        iconSource.getMetadata().getId(),
                        iconPath
                );
            }

            return null;
        } catch (Throwable t) {
            if (!iconPath.equals("assets/" + iconSource.getMetadata().getId() + "/icon.png")) {
                LOGGER.error("Invalid mod icon for icon source {}: {}", iconSource.getMetadata().getId(), iconPath);
            }

            return null;
        }
    }

    @Override
    public void close() {
        for (DynamicTexture tex : modIconCache.values()) {
            tex.close();
        }
    }

    @Nullable DynamicTexture getCachedModIcon(Path path) {
        return modIconCache.get(path);
    }

    void cacheModIcon(Path path, DynamicTexture tex) {
        modIconCache.put(path, tex);
    }
}
