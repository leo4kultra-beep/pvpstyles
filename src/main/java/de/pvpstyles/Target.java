package de.pvpstyles;

import net.minecraft.item.Item;
import java.util.List;

/** Ein umstellbares Ding (z.B. End Crystal). textures = Pfade unter assets/minecraft/textures/ ohne ".png". */
public record Target(String id, String category, String label, Item icon, List<String> textures) {}
