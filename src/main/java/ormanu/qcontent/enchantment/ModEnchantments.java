package ormanu.qcontent.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import ormanu.qcontent.QContent;

public class ModEnchantments {

    public static final ResourceKey<Enchantment> DEEP_POCKETS = key("deep_pockets");
    public static final ResourceKey<Enchantment> SKYBURST = key("skyburst");

    private static ResourceKey<Enchantment> key(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(QContent.MOD_ID, path);
        return ResourceKey.create(Registries.ENCHANTMENT, id);
    }

    public static boolean hasSkyburst(ItemStack stack, RegistryAccess registries) {
        if (stack.isEmpty() || registries == null) {
            return false;
        }
        Holder<Enchantment> holder = registries.lookupOrThrow(Registries.ENCHANTMENT)
                .get(SKYBURST)
                .orElse(null);
        return holder != null && EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0;
    }
}