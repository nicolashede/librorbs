#!/usr/bin/env python3
"""
Convierte un PDF en las páginas que lee el mod.

Uso:
    pip install pymupdf pillow
    python tools/convertir_paginas.py "libro.pdf"

Genera, dentro de src/main/resources/assets/libro_troll/:
    textures/gui/paginas/pagina_001.png, pagina_002.png, ...
    paginas.json   (cantidad de páginas y tamaño de las imágenes)

Opciones útiles:
    --alto 1000     alto en píxeles de cada página (el ancho se calcula solo)
    --paleta        reduce a 256 colores: los PNG pesan mucho menos
    --salida RUTA   otra carpeta de assets distinta a la del proyecto
"""
import argparse
import json
import sys
from pathlib import Path

try:
    import pymupdf as fitz  # PyMuPDF (nombre nuevo)
except ImportError:
    try:
        import fitz  # PyMuPDF (nombre viejo)
    except ImportError:
        sys.exit("Falta PyMuPDF. Instalalo con:  pip install pymupdf pillow")

from PIL import Image

RAIZ = Path(__file__).resolve().parent.parent
ASSETS_POR_DEFECTO = RAIZ / "src" / "main" / "resources" / "assets" / "libro_troll"


def main():
    ap = argparse.ArgumentParser(description="PDF -> páginas PNG para el mod Libro Troll")
    ap.add_argument("pdf", help="ruta al PDF del libro")
    ap.add_argument("--alto", type=int, default=1000, help="alto de cada página en px (default 1000)")
    ap.add_argument("--paleta", action="store_true", help="reducir a 256 colores para que pese menos")
    ap.add_argument("--salida", default=str(ASSETS_POR_DEFECTO), help="carpeta assets/libro_troll")
    args = ap.parse_args()

    pdf = fitz.open(args.pdf)
    total = len(pdf)
    if total == 0:
        sys.exit("El PDF no tiene páginas.")

    salida = Path(args.salida)
    carpeta = salida / "textures" / "gui" / "paginas"
    carpeta.mkdir(parents=True, exist_ok=True)

    # Todas las páginas se guardan con el mismo tamaño (el de la primera),
    # así la pantalla del mod no se descuadra si alguna página mide distinto.
    primera = pdf[0].rect
    alto = args.alto
    ancho = round(alto * primera.width / primera.height)

    for i, pagina in enumerate(pdf, start=1):
        zoom = alto / pagina.rect.height
        pix = pagina.get_pixmap(matrix=fitz.Matrix(zoom, zoom), alpha=False)
        img = Image.frombytes("RGB", (pix.width, pix.height), pix.samples)

        if img.size != (ancho, alto):
            # Ajustamos manteniendo proporción y rellenando con blanco.
            img.thumbnail((ancho, alto), Image.LANCZOS)
            lienzo = Image.new("RGB", (ancho, alto), "white")
            lienzo.paste(img, ((ancho - img.width) // 2, (alto - img.height) // 2))
            img = lienzo

        if args.paleta:
            img = img.quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG)

        img.save(carpeta / f"pagina_{i:03d}.png", optimize=True)
        print(f"\rPágina {i}/{total}", end="", flush=True)

    with open(salida / "paginas.json", "w", encoding="utf-8") as f:
        json.dump({"total": total, "ancho": ancho, "alto": alto}, f)

    print(f"\nListo: {total} páginas de {ancho}x{alto} en {carpeta}")


if __name__ == "__main__":
    main()
