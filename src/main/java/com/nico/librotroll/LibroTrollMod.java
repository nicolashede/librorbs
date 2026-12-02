package com.nico.librotroll;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class LibroTrollMod implements ModInitializer {
    public static final String MOD_ID = "libro_troll";

    public static final Item LIBRO_TROLL = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "libro_troll"),
            new LibroTrollItem(new Item.Settings().maxCount(1))
    );

    @Override
    public void onInitialize() {
        // Aparece en la pestaña de herramientas del modo creativo.
        // También se puede conseguir con: /give @s libro_troll:libro_troll
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(LIBRO_TROLL));
    }
}
