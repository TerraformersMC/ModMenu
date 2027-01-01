package com.terraformersmc.modmenu.util.mod.fabric;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class FabricDummyParentMod implements Mod {
    private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | FabricDummyParentMod");

    private final String id;
    private final FabricMod host;
    private boolean defaultIconWarning = true;
    private boolean childHasUpdate;

    public FabricDummyParentMod(FabricMod host, String id) {
        this.host = host;
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        FabricMod.ModMenuData.DummyParentData parentData = host.getModMenuData().getDummyParentData();
        if (parentData != null) {
            return parentData.getName().orElseGet(parentData::getId);
        }
        if (id.equals("fabric-api")) {
            return "Fabric API";
        }
        return id;
    }

    @Override
    public DynamicTexture getIcon(FabricIconHandler iconHandler, int i) {
        FabricMod.ModMenuData.DummyParentData parentData = host.getModMenuData().getDummyParentData();
        String iconPath = null;
        if (parentData != null) {
            iconPath = parentData.getIcon().orElse(null);
        }
        if ("inherit".equals(iconPath)) {
            return host.getIcon(iconHandler, i);
        }

        DynamicTexture icon = null;
        if (iconPath != null) {
            String iconSourceId = host.getId();
            ModContainer iconSource = FabricLoader.getInstance()
                    .getModContainer(iconSourceId)
                    .orElseThrow(() -> new RuntimeException("Cannot get ModContainer for Fabric mod with id " + iconSourceId));
            icon = iconHandler.createIcon(iconSource, iconPath);
            if (icon == null && defaultIconWarning) {
                LOGGER.warn("Warning! Dummy parent mod {} has a broken icon, loading default icon", getId());
                defaultIconWarning = false;
            }
        }

        if (icon == null) {
            String defaultIconPath = id.equals("fabric-api")
                    ? "assets/" + ModMenu.MOD_ID + "/fabric.png"
                    : "assets/" + ModMenu.MOD_ID + "/unknown_parent.png";
            ModContainer modMenuContainer = FabricLoader.getInstance()
                    .getModContainer(ModMenu.MOD_ID)
                    .orElseThrow(() -> new RuntimeException("Cannot get ModContainer for Fabric mod with id " + ModMenu.MOD_ID));
            icon = iconHandler.createIcon(modMenuContainer, defaultIconPath);
        }

        return Objects.requireNonNull(
                icon,
                "Mod icon for " + getId() + " is null somehow (should be filled with default in this case)"
        );
    }

    @Override
    public String getDescription() {
        FabricMod.ModMenuData.DummyParentData parentData = host.getModMenuData().getDummyParentData();
        if (parentData != null) {
            return parentData.getDescription().orElse("");
        }
        return "";
    }

    @Override
    public String getVersion() {
        return "";
    }

    @Override
    public String getPrefixedVersion() {
        return "";
    }

    @Override
    public List<String> getAuthors() {
        return new ArrayList<>();
    }

    @Override
    public @Nullable ContactInformation getContact(String author) {
        return null;
    }

    @Override
    public Map<String, Collection<String>> getContributors() {
        return Map.of();
    }

    @Override
    public SortedMap<String, Set<String>> getCredits() {
        return new TreeMap<>();
    }

    @Override
    public Set<Badge> getBadges() {
        FabricMod.ModMenuData.DummyParentData parentData = host.getModMenuData().getDummyParentData();
        if (parentData != null) {
            return parentData.getBadges();
        }
        var badges = new HashSet<Badge>();
        if (id.equals("fabric-api")) {
            badges.add(Badge.LIBRARY);
        }

        boolean modpackChildren = true;
        for (Mod mod : ModMenu.PARENT_MAP.get(this)) {
            if (!mod.getBadges().contains(Badge.MODPACK)) {
                modpackChildren = false;
            }
        }
        if (modpackChildren) {
            badges.add(Badge.MODPACK);
        }

        return badges;
    }

    @Override
    public @Nullable String getWebsite() {
        return null;
    }

    @Override
    public @Nullable String getIssueTracker() {
        return null;
    }

    @Override
    public @Nullable String getSource() {
        return null;
    }

    @Override
    public @Nullable String getParent() {
        return null;
    }

    @Override
    public Set<String> getLicense() {
        return new HashSet<>();
    }

    @Override
    public Map<String, String> getLinks() {
        return new HashMap<>();
    }

    @Override
    public boolean isReal() {
        return false;
    }

    @Override
    public boolean allowsUpdateChecks() {
        return false;
    }

    @Override
    public @Nullable UpdateChecker getUpdateChecker() {
        return null;
    }

    @Override
    public void setUpdateChecker(@Nullable UpdateChecker updateChecker) {

    }

    @Override
    public @Nullable UpdateInfo getUpdateInfo() {
        return null;
    }

    @Override
    public void setUpdateInfo(@Nullable UpdateInfo updateInfo) {

    }

    @Override
    public boolean getChildHasUpdate() {
        return childHasUpdate;
    }

    @Override
    public void setChildHasUpdate() {
        this.childHasUpdate = true;
    }

    @Override
    public boolean isHidden() {
        return ModMenuConfig.HIDDEN_MODS.getValue().contains(this.getId());
    }
}
