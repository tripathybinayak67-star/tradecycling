package dev.tradecycling;

import dev.tradecycling.network.CycleTradesPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;

public final class TradeCycling implements ModInitializer {
	public static final String MOD_ID = "tradecycling";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(CycleTradesPayload.TYPE, CycleTradesPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(CycleTradesPayload.TYPE, (payload, context) ->
				context.server().execute(() -> TradeCycler.tryCycle(context.player())));

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				TradeCycler.clearCooldown(handler.player.getUUID()));
	}
}
