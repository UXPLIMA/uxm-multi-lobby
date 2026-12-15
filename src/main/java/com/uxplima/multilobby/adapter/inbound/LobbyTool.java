package com.uxplima.multilobby.adapter.inbound;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.multilobby.adapter.outbound.PluginSettings;
import com.uxplima.multilobby.application.message.Keys;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.item.Pdc;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class LobbyTool {

    private static final Material DEFAULT_MATERIAL = Material.COMPASS;

    private final NamespacedKey marker;
    private final PluginSettings settings;
    private final Messages messages;

    public LobbyTool(NamespacedKey marker, PluginSettings settings, Messages messages) {
        this.marker = Objects.requireNonNull(marker, "marker");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    public ItemStack buildFor(Player player) {
        Objects.requireNonNull(player, "player");
        PluginSettings.Tool tool = settings.current().tool();
        return ItemBuilder.of(LobbyIcons.material(tool.material(), DEFAULT_MATERIAL))
                .name(messages.render(player, Keys.TOOL_NAME))
                .lore(messages.render(player, Keys.TOOL_LORE))
                .editPersistentData(data -> Pdc.set(data, marker, PersistentDataType.BYTE, (byte) 1))
                .vanillaTooltip(false)
                .build();
    }

    public ItemStack worded(ItemStack real, Locale locale, @Nullable String viewerName) {
        Objects.requireNonNull(real, "real");
        Objects.requireNonNull(locale, "locale");
        ItemMeta drawn = ItemBuilder.of(real.getType())
                .name(messages.render(locale, viewerName, Keys.TOOL_NAME))
                .lore(messages.render(locale, viewerName, Keys.TOOL_LORE))
                .build()
                .getItemMeta();
        ItemStack shown = real.clone();
        shown.editMeta(meta -> {
            meta.displayName(drawn.displayName());
            meta.lore(drawn.lore());
        });
        return shown;
    }

    public boolean isTool(@Nullable ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        return Pdc.read(item).has(marker, PersistentDataType.BYTE);
    }
}
