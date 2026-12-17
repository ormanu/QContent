package ormanu.qcontent;

import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ormanu.qcontent.advancement.ModCriteria;
import ormanu.qcontent.blocks.ModBlocks;
import ormanu.qcontent.component.ModDataComponents;
import ormanu.qcontent.config.QConfig;
import ormanu.qcontent.entity.ModEntityTypes;
import ormanu.qcontent.event.ModLootTweaks;
import ormanu.qcontent.network.ModNetworks;
import ormanu.qcontent.spawner.ModSpawns;
import ormanu.qcontent.items.ModItems;
import ormanu.qcontent.sound.ModSounds;

public class QContent implements ModInitializer {
	public static final String MOD_ID = "qcontent";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final SimpleParticleType SCULK_SWEEP = FabricParticleTypes.simple();
	public static final SimpleParticleType SCYTHE_SWEEP = FabricParticleTypes.simple();

	@Override
	public void onInitialize() {

		MidnightConfig.register("qcontent", QConfig.class);
		ModItems.initialize();
		ModSounds.initialize();
		ModBlocks.initialize();
		ModSpawns.initialize();
		ModNetworks.initialize();
		ModCriteria.initialize();
		ModDataComponents.initialize();

		ModLootTweaks.register();
		ModEntityTypes.registerModEntityTypes();
		ModEntityTypes.registerAttributes();

		LOGGER.info("QContent Main Class Init");

		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "sculk_sweep"), SCULK_SWEEP);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "scythe_sweep"), SCYTHE_SWEEP);
	}

}