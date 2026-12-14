package dev.tradecycling;

import dev.tradecycling.mixin.MerchantMenuAccessor;
import dev.tradecycling.mixin.VillagerAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TradeCycler {
	private static final long COOLDOWN_TICKS = 4L;
	private static final Map<UUID, Long> LAST_CYCLE = new HashMap<>();

	private TradeCycler() {
	}

	public static void tryCycle(ServerPlayer player) {
		if (!(player.containerMenu instanceof MerchantMenu menu)) {
			return;
		}
		if (!(((MerchantMenuAccessor) menu).tradecycling$getTrader() instanceof Villager villager)) {
			return;
		}
		if (!canCycle(player, villager)) {
			return;
		}

		ServerLevel level = player.level();
		long now = level.getGameTime();
		Long previous = LAST_CYCLE.get(player.getUUID());
		if (previous != null && now - previous < COOLDOWN_TICKS) {
			return;
		}
		LAST_CYCLE.put(player.getUUID(), now);

		villager.setOffers(new MerchantOffers());
		((VillagerAccessor) villager).tradecycling$updateTrades(level);
		menu.updateSellItem();

		VillagerData data = villager.getVillagerData();
		player.sendMerchantOffers(
				menu.containerId,
				villager.getOffers(),
				data.level(),
				villager.getVillagerXp(),
				villager.showProgressBar(),
				villager.canRestock()
		);
		villager.playWorkSound();
	}

	private static boolean canCycle(ServerPlayer player, Villager villager) {
		if (!villager.isAlive() || villager.getTradingPlayer() != player) {
			return false;
		}
		if (villager.getVillagerXp() > 0) {
			return false;
		}

		VillagerData data = villager.getVillagerData();
		if (data.level() > VillagerData.MIN_VILLAGER_LEVEL) {
			return false;
		}

		return !data.profession().is(VillagerProfession.NONE)
				&& !data.profession().is(VillagerProfession.NITWIT);
	}

	public static void clearCooldown(UUID playerId) {
		LAST_CYCLE.remove(playerId);
	}
}
