package com.nico.librotroll.client;

import com.nico.librotroll.LibroTrollItem;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;

public class LibroTrollClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LibroTrollItem.abrirPantalla = () -> MinecraftClient.getInstance().setScreen(new LibroScreen());
    }
}
