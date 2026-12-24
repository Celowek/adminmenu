package com.example.adminmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class AdminPanelScreen extends Screen {

    /** {p} - выбранный игрок, {r} - причина. */
    private record Cmd(String name, String command, boolean needsPlayer, boolean needsReason, boolean confirm) {}

    private static final String[] TABS = {"Модерация", "Игрок", "Сервер", "Очистка"};

    private static final Cmd[][] COMMANDS = {
        {
            new Cmd("Кик", "kick {p} {r}", true, true, false),
            new Cmd("Бан", "ban {p} {r}", true, true, true),
            new Cmd("Бан по IP", "ban-ip {p} {r}", true, true, true),
            new Cmd("Разбан", "pardon {p}", true, false, false),
            new Cmd("Список банов", "banlist", false, false, false)
        },
        {
            new Cmd("ТП к игроку", "tp @s {p}", true, false, false),
            new Cmd("ТП игрока к себе", "tp {p} @s", true, false, false),
            new Cmd("Выживание", "gamemode survival {p}", true, false, false),
            new Cmd("Творческий", "gamemode creative {p}", true, false, false),
            new Cmd("Наблюдатель", "gamemode spectator {p}", true, false, false),
            new Cmd("Вылечить", "effect give {p} instant_health 1 10", true, false, false),
            new Cmd("Выдать OP", "op {p}", true, false, true),
            new Cmd("Снять OP", "deop {p}", true, false, true)
        },
        {
            new Cmd("День", "time set day", false, false, false),
            new Cmd("Ночь", "time set night", false, false, false),
            new Cmd("Ясно", "weather clear", false, false, false),
            new Cmd("Дождь", "weather rain", false, false, false),
            new Cmd("Мирная сложность", "difficulty peaceful", false, false, false),
            new Cmd("Нормальная сложность", "difficulty normal", false, false, false),
            new Cmd("Сложная сложность", "difficulty hard", false, false, false),
            new Cmd("Сохранить мир", "save-all", false, false, false)
        },
        {
            new Cmd("Зомби", "kill @e[type=zombie]", false, false, true),
            new Cmd("Скелеты", "kill @e[type=skeleton]", false, false, true),
            new Cmd("Криперы", "kill @e[type=creeper]", false, false, true),
            new Cmd("Пауки", "kill @e[type=spider]", false, false, true),
            new Cmd("Эндермены", "kill @e[type=enderman]", false, false, true),
            new Cmd("Фантомы", "kill @e[type=phantom]", false, false, true),
            new Cmd("Выпавшие предметы", "kill @e[type=item]", false, false, true)
        }
    };

    private static final int BG = 0xFF1E1F22, PANEL = 0xFF18191C, HEADER = 0xFF141517;
    private static final int ROW = 0xFF2A2C31, HOVER = 0xFF383B42, ACCENT = 0xFF2F6FDB, DANGER = 0xFFB33A3A;
    private static final int W = 420, H = 230, ROWS = 10;

    private int tab = 0;
    private Cmd selected = null;
    private String player = "";
    private String reason = "";
    private boolean confirming = false;
    private int scroll = 0;

    private int left, top;

    public AdminPanelScreen() {
        super(Component.literal("Admin Panel"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        addRenderableWidget(new Flat(left + W - 20, top + 3, 16, 16, "✕", false, ROW, this::onClose));

        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addRenderableWidget(new Flat(left + 96 + i * 68, top + 3, 66, 16, TABS[i], tab == i, ACCENT, () -> {
                tab = t;
                selected = null;
                confirming = false;
                rebuildWidgets();
            }));
        }

        List<String> names = playerNames();
        scroll = Math.max(0, Math.min(scroll, names.size() - ROWS));
        for (int i = 0; i < ROWS && scroll + i < names.size(); i++) {
            String name = names.get(scroll + i);
            addRenderableWidget(new Flat(left + 4, top + 38 + i * 18, 104, 16, name, name.equals(player), ACCENT, () -> {
                player = name;
                confirming = false;
                rebuildWidgets();
            }));
        }

        Cmd[] list = COMMANDS[tab];
        for (int i = 0; i < list.length; i++) {
            Cmd cmd = list[i];
            addRenderableWidget(new Flat(left + 116, top + 38 + i * 18, 132, 16, cmd.name(), cmd == selected, ACCENT, () -> {
                selected = cmd;
                confirming = false;
                rebuildWidgets();
            }));
        }

        if (selected == null) return;

        int x = left + 258, argW = 154;
        if (selected.needsPlayer()) {
            EditBox playerBox = new EditBox(font, x, top + 66, argW, 16, Component.literal("Ник"));
            playerBox.setMaxLength(16);
            playerBox.setValue(player);
            playerBox.setResponder(v -> {
                player = v.trim();
                confirming = false;
            });
            addRenderableWidget(playerBox);
        }
        if (selected.needsReason()) {
            EditBox reasonBox = new EditBox(font, x, top + 102, argW, 16, Component.literal("Причина"));
            reasonBox.setMaxLength(100);
            reasonBox.setValue(reason);
            reasonBox.setResponder(v -> reason = v);
            addRenderableWidget(reasonBox);
        }
        addRenderableWidget(new Flat(x, top + H - 28, argW, 20,
                confirming ? "Точно? Нажми ещё раз" : "Выполнить",
                true, confirming ? DANGER : ACCENT, this::run));
    }

    private List<String> playerNames() {
        List<String> names = new ArrayList<>();
        if (minecraft.getConnection() != null) {
            for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
                names.add(info.getProfile().getName());
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private void run() {
        if (selected == null || minecraft.player == null) return;
        // Только обычный ник, без селекторов вроде @a
        if (selected.needsPlayer() && !player.matches("[A-Za-z0-9_]{1,16}")) return;
        if (selected.confirm() && !confirming) {
            confirming = true;
            rebuildWidgets();
            return;
        }
        String command = selected.command().replace("{p}", player).replace("{r}", reason).trim();
        minecraft.player.connection.sendCommand(command);
        confirming = false;
        rebuildWidgets();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX >= left && mouseX < left + 112) {
            scroll -= (int) Math.signum(delta);
            rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        g.fill(left - 1, top - 1, left + W + 1, top + H + 1, 0xFF3C3F41);
        g.fill(left, top, left + W, top + H, BG);
        g.fill(left, top, left + W, top + 22, HEADER);
        g.fill(left, top + 22, left + 112, top + H, PANEL);
        g.fill(left + 252, top + 22, left + 253, top + H, 0xFF3C3F41);

        g.drawString(font, "ADMIN PANEL", left + 8, top + 7, 0xFFFFFF);
        g.drawString(font, "Игроки", left + 6, top + 27, 0x8A8F98);
        g.drawString(font, "Команды", left + 116, top + 27, 0x8A8F98);

        int x = left + 258;
        if (selected == null) {
            g.drawString(font, "Выбери команду", x, top + 27, 0x8A8F98);
        } else {
            g.drawString(font, selected.name(), x, top + 27, 0xFFFFFF);
            if (selected.needsPlayer()) g.drawString(font, "Игрок", x, top + 54, 0x8A8F98);
            if (selected.needsReason()) g.drawString(font, "Причина", x, top + 90, 0x8A8F98);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Плоская кнопка. */
    private static class Flat extends AbstractButton {
        private final boolean highlighted;
        private final int color;
        private final Runnable action;

        Flat(int x, int y, int w, int h, String text, boolean highlighted, int color, Runnable action) {
            super(x, y, w, h, Component.literal(text));
            this.highlighted = highlighted;
            this.color = color;
            this.action = action;
        }

        @Override
        public void onPress() {
            action.run();
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int fill = highlighted ? color : (isHoveredOrFocused() ? HOVER : ROW);
            g.fill(getX(), getY(), getX() + width, getY() + height, fill);
            g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, getMessage(),
                    getX() + width / 2, getY() + (height - 8) / 2, 0xFFFFFF);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
