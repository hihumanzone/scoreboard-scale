package com.sidebar;

import com.sidebar.config.SidebarConfig;
import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint for the Sidebar mod.
 */
public final class SidebarMod implements ClientModInitializer {
    public static final String MOD_ID = "sidebar";

    @Override
    public void onInitializeClient() {
        SidebarConfig.load();
    }
}
