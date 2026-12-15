package com.uxplima.multilobby.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.multilobby.adapter.inbound.LobbyTool;
import com.uxplima.multilobby.adapter.inbound.gui.LobbyMenu;
import com.uxplima.multilobby.adapter.outbound.PluginSettings;
import com.uxplima.multilobby.application.LobbyToolPolicy;
import com.uxplima.uxmlib.common.PlayerCooldowns;
import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class LobbyToolListener implements Listener {

    private final LobbyTool tool;
    private final LobbyMenu menu;
    private final LobbyToolPolicy policy;
    private final PluginSettings settings;
    private final PlayerCooldowns cooldowns;
    private final Scheduler scheduler;

    public LobbyToolListener(
            LobbyTool tool,
            LobbyMenu menu,
            LobbyToolPolicy policy,
            PluginSettings settings,
            PlayerCooldowns cooldowns,
            Scheduler scheduler) {
        this.tool = Objects.requireNonNull(tool, "tool");
        this.menu = Objects.requireNonNull(menu, "menu");
        this.policy = Objects.requireNonNull(policy, "policy");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (settings.current().tool().giveOnJoin()) {
            apply(event.getPlayer());
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        if (settings.current().tool().giveOnWorldChange()) {
            apply(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cooldowns.clear(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL || !tool.isTool(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        menu.open(event.getPlayer());
    }

    private void apply(Player player) {
        boolean wanted =
                policy.shouldHold(player.getUniqueId(), player.getWorld().getName());
        scheduler.entity(player, () -> {
            if (wanted) {
                place(player);
            } else {
                remove(player);
            }
        });
    }

    private void place(Player player) {
        HeldItems.place(player.getInventory(), settings.current().tool().slot(), tool.buildFor(player), tool::isTool);
    }

    private void remove(Player player) {
        HeldItems.takeBack(player.getInventory(), tool::isTool);
    }
}
