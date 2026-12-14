package ormanu.qcontent.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import ormanu.qcontent.QContent;
import ormanu.qcontent.advancement.ModCriteria;
import ormanu.qcontent.items.ModItems;

public class QAdvancementProvider extends FabricAdvancementProvider {

    public QAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider wrapperLookup, Consumer<AdvancementHolder> consumer) {
        // ROOT: Wait, This Isn't Vanilla
        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(
                        ModItems.Refined_Ingot,
                        Component.translatable("advancements.qcontent.root.title"),
                        Component.translatable("advancements.qcontent.root.description"),
                        Identifier.withDefaultNamespace("gui/advancements/backgrounds/stone"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("has_refined_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.Refined_Ingot))
                .save(consumer, key("root"));

        // 1. SKYBURST ROCKET JUMP: Who Needs an Elytra?
        Advancement.Builder.advancement()
                .parent(root)
                .display(
                        Items.FIREWORK_ROCKET,
                        Component.translatable("advancements.qcontent.rocket_jump.title"),
                        Component.translatable("advancements.qcontent.rocket_jump.description"),
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion("rocket_jumped", ModCriteria.ROCKET_JUMP.create())
                .save(consumer, key("rocket_jump"));

        // 2. FULL REFINED ARMOR: Netherite Who?
        Advancement.Builder.advancement()
                .parent(root)
                .display(
                        ModItems.REFINED_CHESTPLATE,
                        Component.translatable("advancements.qcontent.full_refined_armor.title"),
                        Component.translatable("advancements.qcontent.full_refined_armor.description"),
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .addCriterion("has_all_refined_armor", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.REFINED_HELMET,
                        ModItems.REFINED_CHESTPLATE,
                        ModItems.REFINED_LEGGINGS,
                        ModItems.REFINED_BOOTS
                ))
                .save(consumer, key("full_refined_armor"));

        // 3. TRAINING DUMMY: Emotional Support Target
        AdvancementHolder trainingDummy = Advancement.Builder.advancement()
                .parent(root)
                .display(
                        ModItems.TRAINING_DUMMY_SPAWN_EGG,
                        Component.translatable("advancements.qcontent.training_dummy.title"),
                        Component.translatable("advancements.qcontent.training_dummy.description"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("hit_training_dummy", ModCriteria.HIT_TRAINING_DUMMY.create())
                .save(consumer, key("training_dummy"));

        // 4. TAME A CROW: Ca-Caw!
        Advancement.Builder.advancement()
                .parent(trainingDummy)
                .display(
                        ModItems.CROW_SPAWN_EGG,
                        Component.translatable("advancements.qcontent.tame_crow.title"),
                        Component.translatable("advancements.qcontent.tame_crow.description"),
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion("tamed_crow", ModCriteria.TAME_CROW.create())
                .save(consumer, key("tame_crow"));

        // 5. DEEP POCKETS III POUCH: Bottomless Pockets (Hidden Challenge)
        Advancement.Builder.advancement()
                .parent(root)
                .display(
                        ModItems.POUCH,
                        Component.translatable("advancements.qcontent.bottomless_pockets.title"),
                        Component.translatable("advancements.qcontent.bottomless_pockets.description"),
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        true
                )
                .addCriterion("has_deep_pockets_3", ModCriteria.MAX_POUCH.create())
                .save(consumer, key("bottomless_pockets"));

        // 6. SANTA HAT: Wrong Season, Right Vibe (Hidden Task)
        Advancement.Builder.advancement()
                .parent(root)
                .display(
                        ModItems.SANTA_HAT,
                        Component.translatable("advancements.qcontent.santa_hat.title"),
                        Component.translatable("advancements.qcontent.santa_hat.description"),
                        AdvancementType.TASK,
                        true,
                        true,
                        true
                )
                .addCriterion("has_santa_hat", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SANTA_HAT))
                .save(consumer, key("santa_hat"));
    }

    private static Identifier key(String path) {
        return Identifier.fromNamespaceAndPath(QContent.MOD_ID, path);
    }
}