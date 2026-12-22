package org.referix.birthDayReload;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.referix.birthDayReload.inventory.PresentInventory;
import org.referix.birthDayReload.playerdata.PlayerManager;
import org.referix.birthDayReload.utils.luckperm.LuckPerm;

public class MainListener implements Listener {

    private final BirthDayReload plugin;
    private final PlayerManager playerManager;
    private final PresentInventory presentInventory;
    private final LuckPerm luckPerm; // null, якщо LuckPerms не встановлено

    public MainListener(BirthDayReload plugin, PresentInventory presentInventory, LuckPerm luckPerm) {
        this.plugin = plugin;
        this.playerManager = plugin.getPlayerManager();
        this.presentInventory = presentInventory;
        this.luckPerm = luckPerm;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getBirthdayService().celebrate(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        playerManager.unload(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item.getType() != Material.PLAYER_HEAD || !item.hasItemMeta()) return;

        String texture = item.getItemMeta().getPersistentDataContainer().get(plugin.getTextureKey(), PersistentDataType.STRING);
        if (texture != null && event.getBlockPlaced().getState() instanceof Skull skull) {
            skull.getPersistentDataContainer().set(plugin.getTextureKey(), PersistentDataType.STRING, texture);
            skull.update();
        }
    }

    // ignoreCancelled: якщо приват заборонив ламати блок, подарунок не видаємо
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!isPresent(block)) return;

        Player player = event.getPlayer();
        event.setDropItems(false);
        for (ItemStack item : presentInventory.getInventory().getContents()) {
            if (item != null) BirthdayService.giveOrDrop(player, item);
        }
        if (luckPerm != null && luckPerm.applyLuckPermGroup(player)) {
            player.sendMessage(plugin.getMessageManager().BIRTHDAY_LUCKPERMS_MESSAGE);
        }

        Location center = block.getLocation().add(0.5, 0.5, 0.5);
        launchFireworks(center);
        launchFireworks(center.clone().add(1, 0, 0));
        launchFireworks(center.clone().add(-1, 0, 0));
        launchFireworks(center.clone().add(0, 0, 1));
        launchFireworks(center.clone().add(0, 0, -1));
    }

    // Вибух або вода знищили б поставлений подарунок разом із вмістом

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(this::isPresent);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(this::isPresent);
    }

    @EventHandler(ignoreCancelled = true)
    public void onLiquidFlow(BlockFromToEvent event) {
        if (isPresent(event.getToBlock())) event.setCancelled(true);
    }

    private boolean isPresent(Block block) {
        Material type = block.getType();
        return (type == Material.PLAYER_HEAD || type == Material.PLAYER_WALL_HEAD)
                && block.getState() instanceof Skull skull
                && skull.getPersistentDataContainer().has(plugin.getTextureKey(), PersistentDataType.STRING);
    }

    private void launchFireworks(Location loc) {
        Firework firework = loc.getWorld().spawn(loc, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .withColor(Color.RED, Color.ORANGE, Color.YELLOW)
                .withFade(Color.BLUE)
                .with(FireworkEffect.Type.BALL_LARGE)
                .trail(true)
                .flicker(true)
                .build());
        meta.setPower(2);
        firework.setFireworkMeta(meta);
    }
}
