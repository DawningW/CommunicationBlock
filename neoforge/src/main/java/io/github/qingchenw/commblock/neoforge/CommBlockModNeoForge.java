package io.github.qingchenw.commblock.neoforge;

import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import io.github.qingchenw.commblock.CommBlockMod;
import io.github.qingchenw.commblock.client.CommBlockClientMod;
import io.github.qingchenw.commblock.server.CommBlockServerMod;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(CommBlockMod.MOD_ID)
public final class CommBlockModNeoForge {
    public CommBlockModNeoForge() {
        NeoForge.EVENT_BUS.addListener(this::commandRegister);

        CommBlockMod.init();
        EnvExecutor.runInEnv(Env.CLIENT, () -> CommBlockClientMod::clientInit);
    }

    public void commandRegister(RegisterCommandsEvent event) {
        CommBlockServerMod.registerCommands(event.getDispatcher());
    }
}
