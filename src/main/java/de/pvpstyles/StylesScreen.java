package de.pvpstyles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.*;

public class StylesScreen extends Screen {
    private static final int BG = 0xE6101018, PANEL = 0xFF1A1A26, ACCENT = 0xFF7C5CFF, OK = 0xFF3DDC84;
    private record Tile(int x, int y, int w, int h, Style s, Target target) {}

    private int cat = 0, page = 0;
    private Target target;
    private final Map<String, String> pending = new HashMap<>(Config.applied);
    private final List<Tile> tiles = new ArrayList<>();
    private int L, T, W, H;

    public StylesScreen() { super(Text.literal("PvP Styles")); }

    @Override protected void init() {
        tiles.clear();
        W = Math.min(width - 20, 760); H = Math.min(height - 20, 440);
        L = (width - W) / 2; T = (height - H) / 2;

        int tw = (W - 16) / Targets.CATS.length;
        for (int i = 0; i < Targets.CATS.length; i++) {
            final int idx = i;
            Text label = Text.literal(Targets.CATS[i]);
            if (i == cat) label = label.copy().formatted(Formatting.GREEN, Formatting.BOLD);
            addDrawableChild(ButtonWidget.builder(label, b -> { cat = idx; target = null; page = 0; clearAndInit(); })
                    .dimensions(L + 8 + i * tw, T + 10, tw - 2, 24).build());
        }

        List<Target> list = Targets.in(cat);
        if (target == null || !list.contains(target)) target = list.get(0);
        for (int i = 0; i < list.size(); i++) {
            final Target t = list.get(i);
            Text label = Text.literal((t == target ? "▸ " : "") + t.label());
            addDrawableChild(ButtonWidget.builder(label, b -> { target = t; page = 0; clearAndInit(); })
                    .dimensions(L + 8, T + 48 + i * 25, 142, 22).build());
        }

        int gx = L + 158, gy = T + 50, gw = W - 158 - 150 - 18, th = 72, tileW = 92;
        int cols = Math.max(1, gw / (tileW + 4)), rows = Math.max(1, (H - 94) / (th + 6));
        List<Style> styles = Styles.forTarget(target);
        int per = cols * rows, pages = Math.max(1, (styles.size() + per - 1) / per);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < per && page * per + i < styles.size(); i++) {
            Style s = styles.get(page * per + i);
            int x = gx + (i % cols) * (tileW + 4), y = gy + (i / cols) * (th + 4);
            tiles.add(new Tile(x, y, tileW, th, s, target));
            addDrawableChild(ButtonWidget.builder(Text.literal(s.name), b -> { pending.put(target.id(), s.id); clearAndInit(); })
                    .dimensions(x, y, tileW, th).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("◀"), b -> { if (page > 0) { page--; clearAndInit(); } })
                .dimensions(gx, T + H - 30, 24, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("▶"), b -> { if (page < pages - 1) { page++; clearAndInit(); } })
                .dimensions(gx + 30, T + H - 30, 24, 20).build());

        int rx = L + W - 146;
        addDrawableChild(ButtonWidget.builder(Text.literal("Anwenden"), b -> {
            Map<String, String> m = new HashMap<>(Config.applied);
            m.put(target.id(), pending.getOrDefault(target.id(), "vanilla"));
            PackWriter.apply(m);
        }).dimensions(rx, T + H - 94, 136, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Alle anwenden"), b -> PackWriter.apply(pending))
                .dimensions(rx, T + H - 64, 136, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Alles zurücksetzen"), b -> {
            pending.clear(); PackWriter.apply(new HashMap<>());
        }).dimensions(rx, T + H - 34, 136, 24).build());
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        c.fill(0, 0, width, height, BG);
        c.fill(L, T, L + W, T + H, PANEL);
        c.fill(L, T, L + W, T + 2, ACCENT);
        c.fill(L + W - 150, T + 48, L + W - 8, T + H - 108, 0xFF11111A); // Vorschau-Box
        c.drawTextWithShadow(textRenderer, Text.literal("PvP STYLES  /  TEXTURE PACKS"), L + 12, T + 36, 0xFFB8A7FF);
    }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        super.render(c, mx, my, d);
        String sel = pending.getOrDefault(target.id(), "vanilla");
        String act = Config.applied.getOrDefault(target.id(), "vanilla");
        for (Tile t : tiles) {
            c.fill(t.x + 3, t.y + 3, t.x + t.w - 3, t.y + 5, t.s.accent);
            c.drawItem(new ItemStack(t.target.icon()), t.x + 8, t.y + 17);
            c.drawTextWithShadow(textRenderer, Text.literal(t.s.name), t.x + 30, t.y + 27, 0xFFFFFFFF);
            if (t.s.id.equals(sel)) {
                c.fill(t.x, t.y, t.x + t.w, t.y + 1, ACCENT);
                c.fill(t.x, t.y + t.h - 1, t.x + t.w, t.y + t.h, ACCENT);
                c.fill(t.x, t.y, t.x + 1, t.y + t.h, ACCENT);
                c.fill(t.x + t.w - 1, t.y, t.x + t.w, t.y + t.h, ACCENT);
            }
            if (t.s.id.equals(act)) c.fill(t.x + t.w - 8, t.y + t.h - 8, t.x + t.w - 3, t.y + t.h - 3, OK);
        }
        int rx = L + W - 150;
        Style s = Styles.byId(sel);
        c.drawItem(new ItemStack(target.icon()), rx + 62, T + 68);
        c.fill(rx + 12, T + 102, rx + 130, T + 110, s.accent);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(target.label()), rx + 71, T + 122, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(s.name), rx + 71, T + 140, 0xFFAAAAFF);
        boolean applied = sel.equals(act);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(applied ? "aktiv" : "noch nicht angewendet"),
                rx + 71, T + 158, applied ? OK : 0xFFFFB84D);
        c.drawTextWithShadow(textRenderer, Text.literal("Seite " + (page + 1)), L + 158 + 65, T + H - 25, 0xFF888899);
    }

    @Override public boolean shouldPause() { return false; }
}
