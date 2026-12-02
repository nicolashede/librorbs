package com.nico.librotroll.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nico.librotroll.LibroTrollMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Pantalla de lectura: muestra una página (imagen PNG) por vez.
 * Las imágenes viven en assets/libro_troll/textures/gui/paginas/pagina_001.png ...
 * y el script tools/convertir_paginas.py las genera junto con paginas.json.
 */
public class LibroScreen extends Screen {

    // Valores por defecto si no se encuentra paginas.json
    private int totalPaginas = 187;
    private int texAncho = 700;
    private int texAlto = 1000;

    private int pagina; // empieza en 1
    private boolean paginaExiste = true;
    private final Set<Integer> cargadas = new HashSet<>();

    private ButtonWidget botonAnterior;
    private ButtonWidget botonSiguiente;

    public LibroScreen() {
        super(Text.translatable("item.libro_troll.libro_troll"));
    }

    // ---------------------------------------------------------------- init

    @Override
    protected void init() {
        leerInfo();
        if (pagina == 0) {
            pagina = clamp(leerUltimaPagina(), 1, totalPaginas);
        }

        int y = this.height - 28;
        botonAnterior = ButtonWidget.builder(Text.literal("< Anterior"), b -> cambiarPagina(-1))
                .dimensions(this.width / 2 - 130, y, 80, 20).build();
        botonSiguiente = ButtonWidget.builder(Text.literal("Siguiente >"), b -> cambiarPagina(1))
                .dimensions(this.width / 2 + 50, y, 80, 20).build();
        addDrawableChild(botonAnterior);
        addDrawableChild(botonSiguiente);

        actualizarPagina();
    }

    private void leerInfo() {
        MinecraftClient client = MinecraftClient.getInstance();
        Identifier id = Identifier.of(LibroTrollMod.MOD_ID, "paginas.json");
        try {
            var recurso = client.getResourceManager().getResource(id);
            if (recurso.isEmpty()) return;
            try (Reader r = new InputStreamReader(recurso.get().getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(r).getAsJsonObject();
                totalPaginas = json.get("total").getAsInt();
                texAncho = json.get("ancho").getAsInt();
                texAlto = json.get("alto").getAsInt();
            }
        } catch (Exception e) {
            // Si falla, nos quedamos con los valores por defecto.
        }
    }

    // ------------------------------------------------------------- páginas

    private Identifier idPagina(int n) {
        return Identifier.of(LibroTrollMod.MOD_ID, String.format("textures/gui/paginas/pagina_%03d.png", n));
    }

    private void cambiarPagina(int delta) {
        irAPagina(pagina + delta);
    }

    private void irAPagina(int n) {
        int nueva = clamp(n, 1, totalPaginas);
        if (nueva == pagina) return;
        pagina = nueva;
        actualizarPagina();
    }

    private void actualizarPagina() {
        MinecraftClient client = MinecraftClient.getInstance();
        paginaExiste = client.getResourceManager().getResource(idPagina(pagina)).isPresent();
        cargadas.add(pagina);

        // Liberamos la memoria de gráficos de las páginas que quedaron lejos.
        Iterator<Integer> it = cargadas.iterator();
        while (it.hasNext()) {
            int p = it.next();
            if (Math.abs(p - pagina) > 2) {
                client.getTextureManager().destroyTexture(idPagina(p));
                it.remove();
            }
        }

        if (botonAnterior != null) botonAnterior.active = pagina > 1;
        if (botonSiguiente != null) botonSiguiente.active = pagina < totalPaginas;
    }

    // ------------------------------------------------------------- dibujo

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        dibujarPagina(ctx);
    }

    private void dibujarPagina(DrawContext ctx) {
        int disponibleAlto = this.height - 40;
        int disponibleAncho = this.width - 20;
        double aspecto = (double) texAncho / texAlto;

        int h = disponibleAlto;
        int w = (int) Math.round(h * aspecto);
        if (w > disponibleAncho) {
            w = disponibleAncho;
            h = (int) Math.round(w / aspecto);
        }
        int x = (this.width - w) / 2;
        int y = 8 + (disponibleAlto - h) / 2;

        // marco oscuro detrás de la página
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF000000);

        if (paginaExiste) {
            ctx.drawTexture(idPagina(pagina), x, y, w, h, 0f, 0f, texAncho, texAlto, texAncho, texAlto);
        } else {
            ctx.fill(x, y, x + w, y + h, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Falta la página " + pagina), this.width / 2, y + h / 2 - 8, 0xFFAA0000);
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(String.format("pagina_%03d.png", pagina)), this.width / 2, y + h / 2 + 4, 0xFF555555);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal(pagina + " / " + totalPaginas), this.width / 2, this.height - 22, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------- input

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_SPACE -> cambiarPagina(1);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> cambiarPagina(-1);
            case GLFW.GLFW_KEY_PAGE_DOWN -> cambiarPagina(10);
            case GLFW.GLFW_KEY_PAGE_UP -> cambiarPagina(-10);
            case GLFW.GLFW_KEY_HOME -> irAPagina(1);
            case GLFW.GLFW_KEY_END -> irAPagina(totalPaginas);
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0) cambiarPagina(1);
        else if (verticalAmount > 0) cambiarPagina(-1);
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ------------------------------------------------- recordar la página

    private static Path archivoProgreso() {
        return FabricLoader.getInstance().getConfigDir().resolve("libro_troll_pagina.txt");
    }

    private int leerUltimaPagina() {
        try {
            Path f = archivoProgreso();
            if (Files.exists(f)) {
                return Integer.parseInt(Files.readString(f).trim());
            }
        } catch (Exception ignored) {
        }
        return 1;
    }

    private void guardarUltimaPagina() {
        try {
            Files.writeString(archivoProgreso(), Integer.toString(pagina));
        } catch (Exception ignored) {
        }
    }

    @Override
    public void removed() {
        guardarUltimaPagina();
        MinecraftClient client = MinecraftClient.getInstance();
        for (int p : cargadas) {
            client.getTextureManager().destroyTexture(idPagina(p));
        }
        cargadas.clear();
        super.removed();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
