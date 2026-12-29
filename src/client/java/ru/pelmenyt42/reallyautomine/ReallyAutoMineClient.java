package ru.pelmenyt42.reallyautomine;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ReallyAutoMineClient implements ClientModInitializer {
    private static boolean enabled = false;
    private static boolean visualsEnabled = true;
    private static int visualMode = 0;
    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;

    private static final String[] MODES = {"Pulse Visuals", "Really Visuals"};

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reallyautomine.toggle", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R, "category.reallyautomine"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reallyautomine.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O, "category.reallyautomine"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) setEnabled(!enabled, client);
            while (menuKey.wasPressed()) client.setScreen(new StatusScreen());
        });
    }

    private static void setEnabled(boolean value, MinecraftClient client) {
        enabled = value;
        if (client.player != null) {
            client.player.sendMessage(Text.literal("ReallyAutoMine visuals: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    private static class StatusScreen extends Screen {
        protected StatusScreen() { super(Text.literal("ReallyAutoMine Visuals")); }

        @Override
        protected void init() {
            int x = this.width / 2;
            int y = this.height / 2;

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(enabled ? "Визуалы: ВКЛ" : "Визуалы: ВЫКЛ"),
                    button -> {
                        setEnabled(!enabled, MinecraftClient.getInstance());
                        button.setMessage(Text.literal(enabled ? "Визуалы: ВКЛ" : "Визуалы: ВЫКЛ"));
                    }).dimensions(x - 100, y - 35, 200, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Стиль: " + MODES[visualMode]),
                    button -> {
                        visualMode = (visualMode + 1) % MODES.length;
                        button.setMessage(Text.literal("Стиль: " + MODES[visualMode]));
                    }).dimensions(x - 100, y - 8, 200, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(visualsEnabled ? "Эффекты: ВКЛ" : "Эффекты: ВЫКЛ"),
                    button -> {
                        visualsEnabled = !visualsEnabled;
                        button.setMessage(Text.literal(visualsEnabled ? "Эффекты: ВКЛ" : "Эффекты: ВЫКЛ"));
                    }).dimensions(x - 100, y + 19, 200, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Закрыть"), button -> this.close()
            ).dimensions(x - 100, y + 49, 200, 20).build());
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            int cx = this.width / 2;
            int cy = this.height / 2;
            long now = System.currentTimeMillis();
            double wave = (Math.sin(now / 260.0) + 1.0) / 2.0;
            int alpha = visualsEnabled ? (int)(35 + wave * 85) : 25;
            int color = visualMode == 0
                    ? (alpha << 24) | 0x673AB7
                    : (alpha << 24) | 0x19A7A0;

            context.fill(cx - 116, cy - 65, cx + 116, cy + 83, 0xCC10131D);
            if (visualsEnabled) {
                context.fill(cx - 120, cy - 69, cx + 120, cy - 65, color);
                context.fill(cx - 120, cy + 83, cx + 120, cy + 87, color);
                context.fill(cx - 120, cy - 69, cx - 116, cy + 87, color);
                context.fill(cx + 116, cy - 69, cx + 120, cy + 87, color);
            }
            context.drawCenteredTextWithShadow(this.textRenderer, "ReallyAutoMine", cx, cy - 57, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    "R — включить/выключить  •  O — меню",
                    cx, cy + 94, 0xAAAAAA);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}
