package com.example.adminmenu;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(AdminMenuMod.MODID)
public class AdminMenuMod {
    public static final String MODID = "adminmenu";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AdminMenuMod() {
        LOGGER.info("AdminMenu initialized");
    }
}
