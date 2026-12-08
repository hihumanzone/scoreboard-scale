package com.sidebar;

import com.sidebar.config.SidebarConfig;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint for the Scoreboard Scale mod.
 */
public final class SidebarMod implements ClientModInitializer {
    public static final String MOD_ID = "scoreboard-scale";

    @Override
    public void onInitializeClient() {
        SidebarConfig.load();
    }
}
