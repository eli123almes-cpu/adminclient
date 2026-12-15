package com.example.adminclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PlayerActionScreen extends Screen {
    private final String target;
    private EditBox reason;
    private String confirming;

    public PlayerActionScreen(String target) {
        super(Component.literal("Manage " + target));
        this.target = target;
    }

    private void action(String label, int col, int row, String command) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> AdminClient.run(command))
                .bounds(width / 2 - 155 + col * 160, 60 + row * 24, 150, 20).build());
    }

    /** Dangerous action: first click arms the button, second click runs it. */
    private void dangerous(String label, int col, int row, String verb) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            if (!verb.equals(confirming)) {
                confirming = verb;
                b.setMessage(Component.literal("§cClick again to " + verb));
                return;
            }
            String why = reason.getValue().trim();
            AdminClient.run(verb + " " + target + (why.isEmpty() ? "" : " " + why));
            Minecraft.getInstance().setScreen(new PlayerListScreen());
        }).bounds(width / 2 - 155 + col * 160, 60 + row * 24, 150, 20).build());
    }

    @Override protected void init() {
        reason = new EditBox(font, width / 2 - 155, 32, 310, 20, Component.literal("Reason"));
        reason.setHint(Component.literal("Reason for kick / ban (optional)"));
        reason.setMaxLength(100);
        addRenderableWidget(reason);

        action("Teleport to them", 0, 0, "tp @s " + target);
        action("Bring them to me", 1, 0, "tp " + target + " @s");
        action("Heal", 0, 1, "effect give " + target + " minecraft:instant_health 1 10 true");
        action("Feed", 1, 1, "effect give " + target + " minecraft:saturation 1 10 true");
        action("Survival", 0, 2, "gamemode survival " + target);
        action("Creative", 1, 2, "gamemode creative " + target);
        action("Spectator", 0, 3, "gamemode spectator " + target);
        action("Adventure", 1, 3, "gamemode adventure " + target);
        action("Give op", 0, 4, "op " + target);
        action("Remove op", 1, 4, "deop " + target);
        dangerous("§6Kick", 0, 5, "kick");
        dangerous("§cBan", 1, 5, "ban");
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> Minecraft.getInstance().setScreen(new PlayerListScreen()))
                .bounds(width / 2 - 75, 60 + 6 * 24 + 6, 150, 20).build());
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFFFF);
    }

    @Override public boolean isPauseScreen() { return false; }
}
