package com.example.adminmenu;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    // Создаем кнопку и биндим её на клавишу R по умолчанию
    public static final KeyMapping OPEN_MENU_KEY = new KeyMapping(
            "Открыть админ меню",
            GLFW.GLFW_KEY_R,
            "Управление модом"
    );

    // Регистрируем клавишу в настройках игры
    @Mod.EventBusSubscriber(modid = AdminMenuMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModBusEvents {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(OPEN_MENU_KEY);
        }
    }

    // Проверяем нажатие клавиши каждый тик игры
    @Mod.EventBusSubscriber(modid = AdminMenuMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END) {
                while (OPEN_MENU_KEY.consumeClick()) {
                    // Если R нажата - открываем наш AdminPanelScreen
                    Minecraft.getInstance().setScreen(new AdminPanelScreen());
                }
            }
        }
    }
}