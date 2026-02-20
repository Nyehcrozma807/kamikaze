package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "modid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final String TARGET_ELYTRA_NAME = "ゼロ";
	private static final int TNT_COUNT = 10;

	@Override
	public void onInitialize() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (!(entity instanceof Player player) || blocked || !isElytraCrash(source)) {
				return;
			}

			if (!isWearingNamedElytra(player)) {
				return;
			}

			for (int i = 0; i < TNT_COUNT; i++) {
				PrimedTnt tnt = new PrimedTnt(player.level(), player.getX(), player.getY() + 0.5D, player.getZ(), player);
				tnt.setDeltaMovement(player.getRandom().triangle(0.0D, 0.1D), player.getRandom().triangle(0.1D, 0.1D), player.getRandom().triangle(0.0D, 0.1D));
				tnt.setFuse(0);
				player.level().addFreshEntity(tnt);
			}

			LOGGER.info("Triggered instant TNT for {} after named-elytra crash.", player.getName().getString());
		});
	}

	private static boolean isElytraCrash(DamageSource source) {
		return source.is(DamageTypes.FLY_INTO_WALL);
	}

	private static boolean isWearingNamedElytra(Player player) {
		ItemStack chestItem = player.getItemBySlot(EquipmentSlot.CHEST);
		if (!chestItem.is(Items.ELYTRA) || !chestItem.has(DataComponents.CUSTOM_NAME)) {
			return false;
		}

		Component customName = chestItem.getHoverName();
		return TARGET_ELYTRA_NAME.equals(customName.getString());
	}
}
