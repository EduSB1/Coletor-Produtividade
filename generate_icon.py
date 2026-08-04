#!/usr/bin/env python3
"""
Gera os ícones PNG do app Coletor de Produtividade em todos os tamanhos de mipmap.
Usa Pillow para renderizar o conceito: fundo gradiente azul + código de barras + scanner + check.
"""

from PIL import Image, ImageDraw, ImageFont
import math
import os

# Tamanhos padrão Android mipmap
MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

# Tamanho interno de renderização (alta resolução, depois reduz)
RENDER_SIZE = 512

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
RES_DIR = os.path.join(BASE_DIR, "app", "src", "main", "res")


def lerp_color(c1, c2, t):
    """Interpola linearmente entre duas cores RGB."""
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def draw_icon(size):
    """Desenha o ícone no tamanho especificado."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # --- Background: gradiente diagonal azul escuro → índigo ---
    color_start = (26, 35, 126)    # #1A237E
    color_mid = (13, 71, 161)      # #0D47A1
    color_end = (21, 101, 192)     # #1565C0

    for y in range(size):
        t = y / size
        if t < 0.5:
            c = lerp_color(color_start, color_mid, t * 2)
        else:
            c = lerp_color(color_mid, color_end, (t - 0.5) * 2)
        draw.line([(0, y), (size, y)], fill=c)

    # Proporções relativas ao tamanho
    s = size / 108.0  # escala baseada no viewport do vector (108dp)

    # Padding para adaptive icon (safe zone = 66dp no centro de 108dp)
    # O conteúdo principal fica entre ~21dp e ~87dp

    # --- Barras do código de barras ---
    bars = [
        (30, 2),   # x_start, width
        (34, 4),
        (40, 2),
        (44, 3),
        (49, 2),
        (53, 4),
        (59, 2),
        (63, 3),
        (68, 2),
    ]

    bar_top = 36 * s
    bar_bottom = 62 * s
    bar_color = (255, 255, 255, 230)

    for bx, bw in bars:
        x1 = bx * s
        x2 = (bx + bw) * s
        draw.rectangle([x1, bar_top, x2, bar_bottom], fill=bar_color)

    # --- Linha do scanner (laser vermelho) ---
    laser_y = 48.5 * s
    laser_x1 = 27 * s
    laser_x2 = 73 * s

    # Glow do laser
    for i in range(3):
        alpha = 40 - i * 12
        draw.rectangle(
            [laser_x1, laser_y - (2 + i) * s / 2, laser_x2, laser_y + (2 + i) * s / 2],
            fill=(255, 82, 82, max(alpha, 0))
        )

    # Linha principal do laser
    draw.rectangle(
        [laser_x1, laser_y - 0.5 * s, laser_x2, laser_y + 0.5 * s],
        fill=(255, 82, 82, 220)
    )

    # --- Badge de check (círculo verde com ✓) ---
    badge_cx = 67 * s
    badge_cy = 62 * s
    badge_r = 9 * s

    # Sombra do badge
    draw.ellipse(
        [badge_cx - badge_r + s, badge_cy - badge_r + s,
         badge_cx + badge_r + s, badge_cy + badge_r + s],
        fill=(0, 0, 0, 40)
    )

    # Círculo verde
    draw.ellipse(
        [badge_cx - badge_r, badge_cy - badge_r,
         badge_cx + badge_r, badge_cy + badge_r],
        fill=(76, 175, 80, 255)
    )

    # Borda branca sutil no badge
    draw.ellipse(
        [badge_cx - badge_r, badge_cy - badge_r,
         badge_cx + badge_r, badge_cy + badge_r],
        outline=(255, 255, 255, 60),
        width=max(1, int(s))
    )

    # Checkmark (✓)
    check_points = [
        (63.5 * s, 62 * s),
        (66 * s, 64.5 * s),
        (71 * s, 59.5 * s),
    ]
    check_width = max(2, int(2 * s))
    draw.line([check_points[0], check_points[1]], fill=(255, 255, 255, 255), width=check_width)
    draw.line([check_points[1], check_points[2]], fill=(255, 255, 255, 255), width=check_width)

    return img


def draw_round_icon(size):
    """Desenha o ícone redondo (com máscara circular)."""
    icon = draw_icon(size)

    # Criar máscara circular
    mask = Image.new("L", (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    mask_draw.ellipse([0, 0, size, size], fill=255)

    # Aplicar máscara
    result = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    result.paste(icon, (0, 0), mask)

    return result


def main():
    print("🎨 Gerando ícones do Coletor de Produtividade...")
    print()

    # Renderizar em alta resolução primeiro
    icon_hr = draw_icon(RENDER_SIZE)
    round_hr = draw_round_icon(RENDER_SIZE)

    for mipmap_dir, target_size in MIPMAP_SIZES.items():
        dir_path = os.path.join(RES_DIR, mipmap_dir)
        os.makedirs(dir_path, exist_ok=True)

        # Redimensionar com alta qualidade
        icon_resized = icon_hr.resize((target_size, target_size), Image.LANCZOS)
        round_resized = round_hr.resize((target_size, target_size), Image.LANCZOS)

        # Salvar como WebP (formato padrão do Android Studio moderno)
        icon_path = os.path.join(dir_path, "ic_launcher.webp")
        round_path = os.path.join(dir_path, "ic_launcher_round.webp")

        icon_resized.save(icon_path, "WEBP", quality=95)
        round_resized.save(round_path, "WEBP", quality=95)

        print(f"  ✅ {mipmap_dir}: {target_size}x{target_size}px")

    # Preview grande
    preview_path = os.path.join(BASE_DIR, "icon_preview.png")
    icon_hr.save(preview_path, "PNG")
    print(f"\n  📱 Preview salvo em: {preview_path}")

    print("\n✨ Ícones gerados com sucesso!")


if __name__ == "__main__":
    main()
