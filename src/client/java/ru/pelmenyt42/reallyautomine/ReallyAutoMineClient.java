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
    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reallyautomine.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.reallyautomine"
        ));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reallyautomine.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.reallyautomine"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                setEnabled(!enabled, client);
            }
            while (menuKey.wasPressed()) {
                client.setScreen(new StatusScreen());
            }
        });
    }

    private static void setEnabled(boolean value, MinecraftClient client) {
        enabled = value;
        if (client.player != null) {
            client.player.sendMessage(Text.literal("ReallyAutoMine: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    private static class StatusScreen extends Screen {
        protected StatusScreen() {
            super(Text.literal("ReallyAutoMine"));
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int centerY = this.height / 2;

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(enabled ? "Статус: ВКЛ" : "Статус: ВЫКЛ"),
                    button -> {
                        setEnabled(!enabled, MinecraftClient.getInstance());
                        button.setMessage(Text.literal(enabled ? "Статус: ВКЛ" : "Статус: ВЫКЛ"));
                    }
            ).dimensions(centerX - 100, centerY - 10, 200, 20).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Закрыть"),
                    button -> this.close()
            ).dimensions(centerX - 100, centerY + 20, 200, 20).build());
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(this.textRenderer, "ReallyAutoMine", this.width / 2, this.height / 2 - 45, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    "R — переключить  |  O — открыть меню",
                    this.width / 2, this.height / 2 + 55, 0xAAAAAA);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
