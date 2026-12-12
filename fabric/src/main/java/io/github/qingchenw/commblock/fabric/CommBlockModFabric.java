package io.github.qingchenw.commblock.fabric;

import io.github.qingchenw.commblock.CommBlockMod;
import io.github.qingchenw.commblock.client.CommBlockClientMod;
import io.github.qingchenw.commblock.server.CommBlockServerMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public final class CommBlockModFabric implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        CommBlockMod.init();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CommBlockServerMod.registerCommands(dispatcher);
        });
    }

    @Override
    public void onInitializeClient() {
        CommBlockClientMod.clientInit();
    }
}
