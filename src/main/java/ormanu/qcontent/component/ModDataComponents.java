package ormanu.qcontent.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import ormanu.qcontent.QContent;

public class ModDataComponents {

    public static final DataComponentType<Long> STORM_COOLDOWN_END = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(QContent.MOD_ID, "storm_cooldown_end"),
            DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build()
    );

    public static void initialize() {
        // Ensures static fields are registered during mod initialization
    }
}