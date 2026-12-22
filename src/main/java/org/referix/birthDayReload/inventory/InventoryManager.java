package org.referix.birthDayReload.inventory;

import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public class InventoryManager {

    private static final Map<String, BaseInventory> inventories = new HashMap<>();

    public static void registerInventory(BaseInventory inventory) {
        inventories.put(inventory.getTitle(), inventory);
    }

    /** Порівнюємо сам інвентар, а не назву: скриню теж можна назвати "Present". */
    public static BaseInventory getInventory(Inventory opened) {
        for (BaseInventory inventory : inventories.values()) {
            if (inventory.getInventory().equals(opened)) return inventory;
        }
        return null;
    }
}
