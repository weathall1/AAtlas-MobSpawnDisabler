package com.aatlas.antimobs.gui;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AdminMenu implements InventoryHolder {
    private final AntiMobs plugin;
    private Inventory inventory;

    private static final List<EntityType> COMMON_HOSTILE = Arrays.asList(
            EntityType.ZOMBIE, EntityType.SKELETON, EntityType.CREEPER, EntityType.SPIDER,
            EntityType.CAVE_SPIDER, EntityType.ENDERMAN, EntityType.WITCH, EntityType.PHANTOM,
            EntityType.SLIME, EntityType.MAGMA_CUBE, EntityType.GHAST, EntityType.BLAZE,
            EntityType.DROWNED, EntityType.HUSK, EntityType.STRAY, EntityType.GUARDIAN,
            EntityType.ELDER_GUARDIAN, EntityType.PILLAGER, EntityType.VINDICATOR,
            EntityType.EVOKER, EntityType.RAVAGER, EntityType.WARDEN, EntityType.BREEZE,
            EntityType.BOGGED
    );

    public AdminMenu(AntiMobs plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = plugin.getLanguageManager().getString("gui.admin_title");
        if (title == null) title = "§cAdmin: Blocked Mobs";

        inventory = Bukkit.createInventory(this, 54, title);

        List<EntityType> currentlyBlocked = plugin.getBlockedEntityTypes();

        for (int i = 0; i < COMMON_HOSTILE.size() && i < 54; i++) {
            EntityType type = COMMON_HOSTILE.get(i);
            boolean isBlocked = currentlyBlocked.contains(type);
            
            ItemStack item = getEntityItem(type, isBlocked);
            inventory.setItem(i, item);
        }

        player.openInventory(inventory);
    }

    private ItemStack getEntityItem(EntityType type, boolean isBlocked) {
        Material material = getMaterialForEntity(type);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        
        meta.setDisplayName("§e" + type.name());
        List<String> lore = new ArrayList<>();
        lore.add(isBlocked ? "§aStatus: BLOCKED" : "§7Status: ALLOWED");
        lore.add("");
        lore.add("§bClick to toggle");
        meta.setLore(lore);

        if (isBlocked) {
            meta.addEnchant(org.bukkit.enchantments.Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("unbreaking")), 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        item.setItemMeta(meta);
        return item;
    }

    private Material getMaterialForEntity(EntityType type) {
        switch (type) {
            case ZOMBIE: return Material.ZOMBIE_HEAD;
            case SKELETON: return Material.SKELETON_SKULL;
            case CREEPER: return Material.CREEPER_HEAD;
            case SPIDER: return Material.SPIDER_EYE;
            case ENDERMAN: return Material.ENDER_PEARL;
            case WITCH: return Material.POTION;
            case PHANTOM: return Material.PHANTOM_MEMBRANE;
            case SLIME: return Material.SLIME_BALL;
            case GHAST: return Material.GHAST_TEAR;
            case BLAZE: return Material.BLAZE_ROD;
            case GUARDIAN: return Material.PRISMARINE_SHARD;
            case WARDEN: return Material.ECHO_SHARD;
            default: return Material.EGG;
        }
    }

    public void handleButtonClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (slot >= 0 && slot < COMMON_HOSTILE.size()) {
            EntityType type = COMMON_HOSTILE.get(slot);
            toggleMob(type);
            open(player); // Refresh
        }
    }

    private void toggleMob(EntityType type) {
        List<EntityType> current = new ArrayList<>(plugin.getBlockedEntityTypes());
        if (current.contains(type)) {
            current.remove(type);
        } else {
            current.add(type);
        }
        
        List<String> stringList = current.stream().map(EntityType::name).collect(Collectors.toList());
        plugin.getConfigManager().updateBlockedMobs(stringList);
        plugin.reload(); // Re-sync blockedEntityTypes and other managers
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
