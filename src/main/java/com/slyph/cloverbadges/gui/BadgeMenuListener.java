package com.slyph.cloverbadges.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BadgeMenuListener implements Listener {
    private static final long NAVIGATION_COOLDOWN_NANOS = 150_000_000L;
    private final Plugin plugin;
    private final BadgeMenuManager menuManager;
    private final Map<UUID, Long> navigationCooldowns = new HashMap<>();
    private final Map<UUID, BadgeMenuHolder> pending = new HashMap<>();

    public BadgeMenuListener(Plugin plugin, BadgeMenuManager menuManager) {
        this.plugin = plugin;
        this.menuManager = menuManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof BadgeMenuHolder holder)) {
            return;
        }
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (!(event.getWhoClicked() instanceof Player player) || slot < 0 || slot >= top.getSize()
                || !holder.playerId().equals(player.getUniqueId())) {
            return;
        }

        UUID id = player.getUniqueId();
        Long lastNavigation = navigationCooldowns.get(id);
        if (lastNavigation != null && System.nanoTime() - lastNavigation < NAVIGATION_COOLDOWN_NANOS) {
            return;
        }
        if (pending.putIfAbsent(id, holder) != null) {
            return;
        }
        ClickType click = event.getClick();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!pending.remove(id, holder) || !player.isOnline()
                    || player.getOpenInventory().getTopInventory().getHolder() != holder) {
                return;
            }
            int nicknamePage = holder.nicknameColorPage();
            int messagePage = holder.messageColorPage();
            menuManager.handleClick(player, holder, slot, click);
            var current = player.getOpenInventory().getTopInventory().getHolder();
            if (current instanceof BadgeMenuHolder && (current != holder
                    || holder.nicknameColorPage() != nicknamePage || holder.messageColorPage() != messagePage)) {
                navigationCooldowns.put(id, System.nanoTime());
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof BadgeMenuHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        pending.remove(id);
        navigationCooldowns.remove(id);
    }
}
