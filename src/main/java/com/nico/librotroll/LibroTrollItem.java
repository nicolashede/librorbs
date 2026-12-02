package com.nico.librotroll;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class LibroTrollItem extends Item {

    /**
     * Lo asigna el cliente al arrancar (LibroTrollClient). Se hace así para que esta
     * clase no toque código de cliente y el mod no se rompa en un servidor dedicado.
     */
    public static Runnable abrirPantalla = null;

    public LibroTrollItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient && abrirPantalla != null) {
            abrirPantalla.run();
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
