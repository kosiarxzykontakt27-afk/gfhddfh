package pl.fsairstuck;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import pl.fsairstuck.gui.AirStuckScreen;

public class FsAirStuckClient implements ClientModInitializer {

    public static KeyBinding toggleKey;
    public static KeyBinding guiKey;

    private static boolean active = false;
    private static Vec3d savedVel = Vec3d.ZERO;

    public static boolean isActive() {
        return active;
    }

    public static void setActive(boolean v) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) {
            active = false;
            return;
        }
        if (v == active) return;

        if (v) {
            savedVel = p.getVelocity();
            active = true;
            p.setVelocity(Vec3d.ZERO);
        } else {
            active = false;
            p.setVelocity(AirStuckConfig.INSTANCE.keepMomentum ? savedVel : Vec3d.ZERO);
        }
        p.fallDistance = 0;
        p.sendMessage(Text.literal(v ? "§aAirStuck §7włączony" : "§cAirStuck §7wyłączony"), true);
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fsairstuck.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.fsairstuck"));
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fsairstuck.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.fsairstuck"));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (toggleKey.wasPressed()) {
                if (mc.player != null && mc.currentScreen == null) setActive(!active);
            }
            while (guiKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new AirStuckScreen());
            }
            if (active) {
                if (mc.player == null) {
                    active = false;
                    return;
                }
                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.fallDistance = 0;
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> active = false);

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!active || !AirStuckConfig.INSTANCE.hud || mc.player == null || mc.options.hudHidden) return;

            String text = "AirStuck";
            int tw = mc.textRenderer.getWidth(text);
            int w = tw + 30, h = 18;
            int x = (ctx.getScaledWindowWidth() - w) / 2;
            int y = 8;
            AirStuckScreen.round(ctx, x, y, w, h, 8, 0xCC15151C);
            AirStuckScreen.round(ctx, x + 7, y + 6, 6, 6, 3, 0xFF4ADE80);
            ctx.drawText(mc.textRenderer, text, x + 18, y + 5, 0xFFFFFFFF, true);
        });
    }
}
