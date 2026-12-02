# Libro Troll (mod de Minecraft, Fabric 1.21.1)

Un ítem que, al hacer click derecho, abre una pantalla de lectura con las páginas del libro.
Flechas / A-D / rueda del mouse para pasar de página, Re Pág / Av Pág para saltar de a 10,
Inicio / Fin para ir a la primera o última. Recuerda por dónde ibas (archivo `config/libro_troll_pagina.txt`).

## 1. Preparar las páginas

Necesitás el libro en PDF (o imágenes) y Python:

```
pip install pymupdf pillow
python tools/convertir_paginas.py "ruta/al/libro.pdf"
```

Eso crea `pagina_001.png` ... `pagina_187.png` y `paginas.json` dentro de
`src/main/resources/assets/libro_troll/`.

- `--alto 1000` cambia la resolución (default 1000 px de alto).
- `--paleta` reduce a 256 colores: los PNG pesan bastante menos y el mod queda más liviano.
- Si ya tenés las páginas como imágenes, renombralas a `pagina_001.png`, `pagina_002.png`, ...
  (todas del mismo tamaño), ponelas en `textures/gui/paginas/` y creá a mano `paginas.json`:
  `{"total": 187, "ancho": 700, "alto": 1000}`

## 2. Compilar

Necesitás JDK 21 y Gradle. Esta carpeta no trae el `gradlew` (el wrapper), así que la primera vez
generalo con Gradle instalado (o bajá cualquier template de https://fabricmc.net/develop/template
y copiá de ahí `gradlew`, `gradlew.bat` y la carpeta `gradle/`):

```
gradle wrapper --gradle-version 8.10.2
./gradlew build          (en Windows:  gradlew.bat build)
```

También podés abrir la carpeta con IntelliJ IDEA, que importa el proyecto solo.

El mod queda en `build/libs/libro-troll-1.0.0.jar`. Va en la carpeta `mods` junto con Fabric API.

Para probarlo sin instalar nada: `./gradlew runClient`

## 3. Conseguir el ítem

- Modo creativo: pestaña de herramientas.
- Comando: `/give @s libro_troll:libro_troll`

(Si después querés que se consiga de otra forma, crafteo, loot, etc., se agrega aparte.)

## Ojo con el copyright

Las páginas del libro tienen derechos de autor. No publiques el `.jar` con las páginas adentro
(ni lo subas a CurseForge/Modrinth). Para usarlo en un video, mostrar fragmentos mientras
comentás es mucho más seguro que dejar el libro entero en pantalla.
