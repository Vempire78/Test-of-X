package dev.xclient.hitbox;

import java.util.function.Predicate;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

/**
 * HitBox weapon filter: only show hitboxes while holding selected items.
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0).
 */
public final class HitBoxWeaponFilter {

    public record Rule(String key, String label, boolean defaultOn, Predicate<String> test) {}

    private static Rule r(String key, String label, boolean def, Predicate<String> test) {
        return new Rule(key, label, def, test);
    }

    private static Predicate<String> eq(String id) {
        return s -> s.equals("minecraft:" + id);
    }

    private static Predicate<String> has(String part) {
        return s -> s.contains(part);
    }

    public static final Rule[] RULES = {
        r("sword", "Swords", true, has("_sword")),
        r("axe", "Axes", true, has("_axe")),
        r("pickaxe", "Pickaxes", false, has("_pickaxe")),
        r("shovel", "Shovels", false, has("_shovel")),
        r("mace", "Mace", true, has("mace")),
        r("trident", "Trident", true, eq("trident")),
        r("spear", "Spears", true, has("_spear")),
        r("bow", "Bow", true, eq("bow")),
        r("crossbow", "Crossbow", true, eq("crossbow")),
        r("ender_pearl", "Ender Pearl", true, eq("ender_pearl")),
        r("wind_charge", "Wind Charge", true, has("wind_charge")),
        r("golden_apple", "Golden Apples", true, has("golden_apple")),
        r("xp_bottle", "XP Bottle", false, eq("experience_bottle")),
        r("totem", "Totem", true, eq("totem_of_undying")),
        r("firework", "Firework", false, eq("firework_rocket")),
        r("splash_potion", "Splash Potion", false, eq("splash_potion")),
        r("golden_carrot", "Golden Carrot", false, eq("golden_carrot")),
        r("elytra", "Elytra", true, eq("elytra")),
        r("end_crystal", "End Crystal", true, eq("end_crystal")),
        r("anchor", "Respawn Anchor", true, eq("respawn_anchor")),
        r("glowstone", "Glowstone", true, eq("glowstone")),
        r("cobweb", "Cobweb", true, eq("cobweb")),
        r("fishing_rod", "Fishing Rod", false, eq("fishing_rod")),
        r("steak", "Steak", false, eq("cooked_beef")),
        r("flint_and_steel", "Flint and Steel", false, eq("flint_and_steel")),
        r("armor_stand", "Armor Stand", false, eq("armor_stand")),
        r("lava_bucket", "Lava Bucket", true, eq("lava_bucket")),
        r("water_bucket", "Water Bucket", false, eq("water_bucket")),
        r("obsidian", "Obsidian", false, eq("obsidian")),
        r("other", "Modded weapons", true, s -> s.endsWith("_halberd") || s.endsWith("_katana")
            || s.endsWith("_rapier") || s.endsWith("_cutlass") || s.endsWith("_scythe")
            || s.endsWith("_dagger") || s.endsWith("_hammer") || s.endsWith("_glaive"))
    };

    private HitBoxWeaponFilter() {}

    /** Called once per frame. True when hitboxes may be drawn. */
    public static boolean allowed(ClientPlayerEntity player) {
        if (!HitBoxSettings.weaponFilterEnabled || player == null) {
            return true;
        }
        if (matches(player.getMainHandStack())) {
            return true;
        }
        return HitBoxSettings.filterOffHand && matches(player.getOffHandStack());
    }

    private static boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String id = Registries.ITEM.getId(stack.getItem()).toString();
        for (int i = 0; i < RULES.length; i++) {
            if (HitBoxSettings.weaponOn[i] && RULES[i].test().test(id)) {
                return true;
            }
        }
        return false;
    }
}
