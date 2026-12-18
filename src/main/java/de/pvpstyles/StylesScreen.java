package de.pvpstyles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.*;

/** Modern, larger selection screen. Texture choices still use the real PNG files supplied by own packs. */
public class StylesScreen extends Screen {
    private static final int BACKDROP = 0xB9080B14;
    private static final int PANEL = 0xFF111827;
    private static final int PANEL_ALT = 0xFF1B2638;
    private static final int TILE = 0xFF202D42;
    private static final int TILE_HOVER = 0xFF2A3A54;
    private static final int ACCENT = 0xFF8B72FF;
    private static final int MUTED = 0xFF9AA9C0;
    private static final int WHITE = 0xFFF4F6FF;
    private static final int GREEN = 0xFF55D6A0;

    private record Tile(int x, int y, int w, int h, Style style) {}
    private int cat = 0, page = 0;
    private Target target;
    private final Map<String, String> pending = new HashMap<>(Config.applied);
    private final List<Tile> tiles = new ArrayList<>();
    private int left, top, panelW, panelH;

    public StylesScreen() { super(Text.literal("PvP Styles")); }

    @Override protected void init() {
        tiles.clear();
        panelW = Math.min(width - 28, 900);
        panelH = Math.min(height - 24, 560);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;

        int catY = top + 48;
        int catGap = 5;
        int catW = (panelW - 28 - catGap * (Targets.CATS.length - 1)) / Targets.CATS.length;
        for (int i = 0; i < Targets.CATS.length; i++) {
            final int idx = i;
            String symbol = switch (i) {
                case 0 -> "✧  "; case 1 -> "⚒  "; case 2 -> "⚔  ";
                case 3 -> "♜  "; case 4 -> "♥  "; default -> "▦  ";
            };
            Text label = Text.literal(symbol + Targets.CATS[i]);
            if (i == cat) label = label.copy().formatted(Formatting.WHITE, Formatting.BOLD);
            addDrawableChild(ButtonWidget.builder(label, b -> { cat = idx; target = null; page = 0; clearAndInit(); })
                    .dimensions(left + 14 + i * (catW + catGap), catY, catW, 24).build());
        }

        List<Target> list = Targets.in(cat);
        if (list.isEmpty()) return;
        if (target == null || !list.contains(target)) target = list.get(0);

        int sideX = left + 14;
        int sideY = top + 82;
        int sideW = 166;
        for (int i = 0; i < list.size(); i++) {
            final Target t = list.get(i);
            String prefix = t == target ? "◆  " : "◇  ";
            addDrawableChild(ButtonWidget.builder(Text.literal(prefix + t.label()), b -> { target = t; page = 0; clearAndInit(); })
                    .dimensions(sideX, sideY + i * 25, sideW, 22).build());
        }

        int previewW = 174;
        int gridX = left + sideW + 28;
        int gridY = top + 84;
        int gridW = panelW - sideW - previewW - 58;
        int gridH = panelH - 144;
        int tileW = Math.max(100, Math.min(148, (gridW - 18) / 3));
        int tileH = 76;
        int cols = Math.max(1, gridW / (tileW + 7));
        int rows = Math.max(1, gridH / (tileH + 8));
        List<Style> styles = Styles.forTarget(target);
        int perPage = cols * rows;
        int pages = Math.max(1, (styles.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        for (int i = 0; i < perPage && page * perPage + i < styles.size(); i++) {
            Style s = styles.get(page * perPage + i);
            int x = gridX + (i % cols) * (tileW + 7);
            int y = gridY + (i / cols) * (tileH + 8);
            tiles.add(new Tile(x, y, tileW, tileH, s));
            addDrawableChild(ButtonWidget.builder(Text.literal(s.name), b -> pending.put(target.id(), s.id))
                    .dimensions(x, y, tileW, tileH).build());
        }

        int previewX = left + panelW - previewW - 14;
        int actionY = top + panelH - 54;
        addDrawableChild(ButtonWidget.builder(Text.literal("‹"), b -> { if (page > 0) { page--; clearAndInit(); } })
                .dimensions(gridX, actionY + 2, 24, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("›"), b -> { if (page < pages - 1) { page++; clearAndInit(); } })
                .dimensions(gridX + 30, actionY + 2, 24, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Auswahl anwenden"), b -> {
            Map<String, String> m = new HashMap<>(Config.applied);
            m.put(target.id(), pending.getOrDefault(target.id(), "vanilla"));
            PackWriter.apply(m);
        }).dimensions(previewX, actionY - 2, previewW, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Alle anwenden"), b -> PackWriter.apply(pending))
                .dimensions(previewX, actionY + 22, previewW, 20).build());
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, BACKDROP);
        c.fill(left, top, left + panelW, top + panelH, PANEL);
        c.fill(left, top, left + panelW, top + 3, ACCENT);
        c.fill(left + 10, top + 10, left + panelW - 10, top + 39, PANEL_ALT);
        c.fill(left + 10, top + 78, left + 190, top + panelH - 12, 0xFF151F30);
        c.fill(left + panelW - 190, top + 78, left + panelW - 10, top + panelH - 12, 0xFF151F30);
        c.fill(left + 202, top + 78, left + panelW - 202, top + panelH - 12, 0x661D2940);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawTextWithShadow(textRenderer, Text.literal("✦  PvP STYLES").formatted(Formatting.BOLD), left + 20, top + 19, WHITE);
        c.drawTextWithShadow(textRenderer, Text.literal("CUSTOM TEXTURES  •  RESOURCE PACKS  •  PVP"), left + 170, top + 20, MUTED);

        if (target == null) return;
        String selected = pending.getOrDefault(target.id(), "vanilla");
        String active = Config.applied.getOrDefault(target.id(), "vanilla");
        for (Tile t : tiles) {
            boolean chosen = t.style.id.equals(selected);
            boolean enabled = t.style.id.equals(active);
            c.fill(t.x, t.y, t.x + t.w, t.y + t.h, chosen ? 0xFF342D59 : TILE);
            c.fill(t.x + 7, t.y + 7, t.x + t.w - 7, t.y + 8, t.style.accent);
            c.drawItem(new ItemStack(target.icon()), t.x + 9, t.y + 23);
            c.drawTextWithShadow(textRenderer, Text.literal(t.style.name), t.x + 34, t.y + 27, WHITE);
            c.drawTextWithShadow(textRenderer, Text.literal(t.style.isOwn() ? "CUSTOM PACK" : (t.style.isVanilla() ? "STANDARD" : "STYLE")),
                    t.x + 34, t.y + 42, MUTED);
            if (chosen) {
                c.fill(t.x, t.y, t.x + t.w, t.y + 1, ACCENT);
                c.fill(t.x, t.y + t.h - 1, t.x + t.w, t.y + t.h, ACCENT);
                c.fill(t.x, t.y, t.x + 1, t.y + t.h, ACCENT);
                c.fill(t.x + t.w - 1, t.y, t.x + t.w, t.y + t.h, ACCENT);
            }
            if (enabled) c.drawTextWithShadow(textRenderer, Text.literal("✓ AKTIV").formatted(Formatting.GREEN), t.x + 8, t.y + 59, GREEN);
        }

        int rx = left + panelW - 190;
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("VORSCHAU"), rx + 90, top + 91, MUTED);
        c.fill(rx + 15, top + 112, rx + 165, top + 264, PANEL_ALT);
        c.drawItem(new ItemStack(target.icon()), rx + 73, top + 145);
        Style s = Styles.byId(selected);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(target.label()), rx + 90, top + 194, WHITE);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(s.name), rx + 90, top + 211, 0xFFC9BEFF);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(s.isOwn() ? "Eigene Textur" : (s.isVanilla() ? "Minecraft Original" : "Farb-Style")),
                rx + 90, top + 229, MUTED);
        boolean applied = selected.equals(active);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(applied ? "Bereits aktiv" : "Noch nicht angewendet"),
                rx + 90, top + 249, applied ? GREEN : 0xFFFFC56B);
        c.drawTextWithShadow(textRenderer, Text.literal("Seite " + (page + 1)), left + 270, top + panelH - 47, MUTED);
        c.drawTextWithShadow(textRenderer, Text.literal("P  •  PvP Styles"), left + 18, top + panelH - 23, MUTED);
    }

    @Override public boolean shouldPause() { return false; }
}
