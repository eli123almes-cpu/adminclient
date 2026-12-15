package com.example.adminclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

public class PlayerListScreen extends Screen {
    private static final int PER_PAGE = 12;
    private int page;

    public PlayerListScreen() { super(Component.literal("Admin Panel")); }

    @Override protected void init() {
        Minecraft mc = Minecraft.getInstance();
        String me = mc.player.getName().getString();
        List<String> names = mc.getConnection().getOnlinePlayers().stream()
                .map(info -> info.getProfile().name())
                .filter(n -> !n.equals(me))
                .sorted(String.CASE_INSENSITIVE_ORDER).toList();
        page = Math.max(0, Math.min(page, Math.max(0, (names.size() - 1) / PER_PAGE)));

        int left = width / 2 - 155;
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= names.size()) break;
            String name = names.get(index);
            addRenderableWidget(Button.builder(Component.literal(name), b -> mc.setScreen(new PlayerActionScreen(name)))
                    .bounds(left + (i % 2) * 160, 35 + (i / 2) * 24, 150, 20).build());
        }
        int y = 35 + 6 * 24 + 6;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); })
                .bounds(left, y, 20, 20).build()).active = page > 0;
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); })
                .bounds(left + 290, y, 20, 20).build()).active = (page + 1) * PER_PAGE < names.size();

        // server tools
        int ty = y + 28;
        addRenderableWidget(Button.builder(Component.literal("Day"), b -> AdminClient.run("time set day")).bounds(left, ty, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Night"), b -> AdminClient.run("time set night")).bounds(left + 80, ty, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear weather"), b -> AdminClient.run("weather clear")).bounds(left + 160, ty, 150, 20).build());
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFFFF);
    }

    @Override public boolean isPauseScreen() { return false; }
}
