package de.pvpstyles;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Ein Style = Farbfilter auf die Vanilla-Textur ODER ein eigener Ordner mit fertigen Texturen (Own). */
public final class Style {
    public final String id, name;
    public final int accent;          // Farbe fuers Vorschau-Kaestchen
    final int tint; final float tintAmt, bri, sat; final boolean invert, gray;
    final Path ownRoot;               // nur bei "Own"-Styles

    Style(String id, String name, int tint, float tintAmt, float bri, float sat, boolean invert, boolean gray, Path ownRoot) {
        this.id = id; this.name = name; this.accent = 0xFF000000 | tint; this.tint = tint; this.tintAmt = tintAmt;
        this.bri = bri; this.sat = sat; this.invert = invert; this.gray = gray; this.ownRoot = ownRoot;
    }

    public boolean isVanilla() { return id.equals("vanilla"); }
    public boolean isOwn() { return ownRoot != null; }

    /** Liefert die fertige Textur fuer "textures/<tex>.png" oder null, wenn es sie nicht gibt. */
    public BufferedImage render(String tex) {
        try {
            if (isOwn()) {
                Path f = ownRoot.resolve("assets/minecraft/textures/" + tex + ".png");
                return Files.exists(f) ? ImageIO.read(f.toFile()) : null;
            }
            BufferedImage src = PackWriter.vanilla(tex);
            if (src == null) return null;
            BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
            int tr = tint >> 16 & 255, tg = tint >> 8 & 255, tb = tint & 255;
            float[] hsb = new float[3];
            for (int y = 0; y < src.getHeight(); y++) for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y); int a = p >>> 24;
                if (a == 0) { out.setRGB(x, y, p); continue; }
                int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
                if (invert) { r = 255 - r; g = 255 - g; b = 255 - b; }
                Color.RGBtoHSB(r, g, b, hsb);
                hsb[1] = gray ? 0 : Math.min(1, hsb[1] * sat);
                hsb[2] = Math.min(1, hsb[2] * bri);
                int c = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                r = c >> 16 & 255; g = c >> 8 & 255; b = c & 255;
                if (tintAmt > 0) {
                    float luma = Math.min(1f, (0.3f * r + 0.59f * g + 0.11f * b) / 255f * 1.6f);
                    r = (int) (r * (1 - tintAmt) + tr * luma * tintAmt);
                    g = (int) (g * (1 - tintAmt) + tg * luma * tintAmt);
                    b = (int) (b * (1 - tintAmt) + tb * luma * tintAmt);
                }
                out.setRGB(x, y, a << 24 | clamp(r) << 16 | clamp(g) << 8 | clamp(b));
            }
            return out;
        } catch (Exception e) { return null; }
    }
    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
