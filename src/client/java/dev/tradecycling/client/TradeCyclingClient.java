package dev.tradecycling.client;

import dev.tradecycling.TradeCycling;
import dev.tradecycling.client.mixin.AbstractContainerScreenAccessor;
import dev.tradecycling.network.CycleTradesPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;

public final class TradeCyclingClient implements ClientModInitializer {
	private static final int BUTTON_X_OFFSET = 107;
	private static final int BUTTON_Y_OFFSET = 36;
	private static final int BUTTON_SIZE = 20;

	private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
			TradeCycling.id("widget/cycle_button"),
			TradeCycling.id("widget/cycle_button_disabled"),
			TradeCycling.id("widget/cycle_button_highlighted")
	);

	private static final Component LABEL = Component.translatable("gui.tradecycling.cycle");
	private static final Tooltip READY_TOOLTIP = Tooltip.create(Component.translatable("gui.tradecycling.cycle.tooltip"));
	private static final Tooltip LOCKED_TOOLTIP = Tooltip.create(Component.translatable("gui.tradecycling.cycle.locked"));

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof MerchantScreen merchantScreen)) {
				return;
			}
			if (!ClientPlayNetworking.canSend(CycleTradesPayload.TYPE)) {
				return;
			}

			MerchantMenu menu = merchantScreen.getMenu();
			if (!menu.showProgressBar()) {
				return;
			}

			AbstractContainerScreenAccessor pos = (AbstractContainerScreenAccessor) merchantScreen;
			ImageButton button = new ImageButton(
					pos.tradecycling$getLeftPos() + BUTTON_X_OFFSET,
					pos.tradecycling$getTopPos() + BUTTON_Y_OFFSET,
					BUTTON_SIZE,
					BUTTON_SIZE,
					BUTTON_SPRITES,
					btn -> ClientPlayNetworking.send(CycleTradesPayload.INSTANCE),
					LABEL
			);

			syncButtonState(button, menu);
			Screens.getWidgets(merchantScreen).add(button);

			ScreenEvents.afterTick(merchantScreen).register(ticked -> {
				button.setPosition(
						pos.tradecycling$getLeftPos() + BUTTON_X_OFFSET,
						pos.tradecycling$getTopPos() + BUTTON_Y_OFFSET
				);
				syncButtonState(button, menu);
			});
		});
	}

	private static void syncButtonState(ImageButton button, MerchantMenu menu) {
		boolean unlocked = menu.getTraderXp() <= 0 && menu.getTraderLevel() <= 1;
		button.active = unlocked;
		button.setTooltip(unlocked ? READY_TOOLTIP : LOCKED_TOOLTIP);
	}
}
