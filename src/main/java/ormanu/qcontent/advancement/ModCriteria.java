package ormanu.qcontent.advancement;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ormanu.qcontent.QContent;

public class ModCriteria {

    public static final SimpleModTrigger ROCKET_JUMP = register("rocket_jump");
    public static final SimpleModTrigger HIT_TRAINING_DUMMY = register("hit_training_dummy");
    public static final SimpleModTrigger TAME_CROW = register("tame_crow");
    public static final SimpleModTrigger MAX_POUCH = register("max_pouch");

    private static SimpleModTrigger register(String name) {
        return Registry.register(
                BuiltInRegistries.TRIGGER_TYPES,
                Identifier.fromNamespaceAndPath(QContent.MOD_ID, name),
                new SimpleModTrigger()
        );
    }

    public static void initialize() {
        QContent.LOGGER.info("Registering Advancement Criteria for " + QContent.MOD_ID);
    }
}