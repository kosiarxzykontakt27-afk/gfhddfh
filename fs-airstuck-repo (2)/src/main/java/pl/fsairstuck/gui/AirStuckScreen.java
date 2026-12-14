package pl.fsairstuck.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.fsairstuck.AirStuckConfig;
import pl.fsairstuck.FsAirStuckClient;

public class AirStuckScreen extends Screen {

    private static final int W = 340;
    private static final int H = 262;

    private static final int ACCENT = 0xFF7C5CFF;
    private static final int RED = 0xFFE5484D;
    private static final int GREEN = 0xFF4ADE80;
    private static final int OFF = 0xFF3A3A48;
    private static final int MUTED = 0xFF8C8CA3;

    private static final String[] LABELS = {
        "Brak obrażeń od upadku",
        "Zachowaj pęd po wyłączeniu",
        "Wskaźnik na ekranie"
    };
    private static final String[] DESCS = {
        "Spadek z dowolnej wysokości nie boli",
        "Po wyłączeniu lecisz dalej z dawną prędkością",
        "Pokazuje znacznik AirStuck u góry ekranu"
    };

    private final float[] anim = new float[3];
    private boolean waitingKey = false;

    public AirStuckScreen() {
        super(Text.literal("Fs-AirStuck"));
        for (int i = 0; i < 3; i++) anim[i] = opt(i) ? 1f : 0f;
    }

    private static boolean opt(int i) {
        AirStuckConfig c = AirStuckConfig.INSTANCE;
        return switch (i) {
            case 0 -> c.noFall;
            case 1 -> c.keepMomentum;
            default -> c.hud;
        };
    }

    private static void toggleOpt(int i) {
        AirStuckConfig c = AirStuckConfig.INSTANCE;
        switch (i) {
            case 0 -> c.noFall = !c.noFall;
            case 1 -> c.keepMomentum = !c.keepMomentum;
            default -> c.hud = !c.hud;
        }
        AirStuckConfig.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // celowo puste: tlo rysujemy sami w render()
    }

    public static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawSwitch(DrawContext c, int sx, int sy, float t) {
        round(c, sx, sy, 30, 16, 8, lerpColor(OFF, ACCENT, t));
        int kx = sx + 2 + Math.round(14 * t);
        round(c, kx, sy + 2, 12, 12, 6, 0xFFFFFFFF);
    }

    private void centered(DrawContext c, String s, int x, int y, int w, int h, int color) {
        int tw = textRenderer.getWidth(s);
        c.drawText(textRenderer, s, x + (w - tw) / 2, y + (h - 8) / 2, color, true);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xA0000000);

        int x = (width - W) / 2;
        int y = (height - H) / 2;
        boolean active = FsAirStuckClient.isActive();

        round(c, x - 3, y - 3, W + 6, H + 6, 11, 0x40000000);
        round(c, x, y, W, H, 9, 0xFF2A2A38);
        round(c, x + 1, y + 1, W - 2, H - 2, 8, 0xFF15151C);
        c.fillGradient(x + 8, y + 2, x + W - 8, y + 52, 0xFF2B2060, 0xFF15151C);
        c.fill(x + 10, y + 1, x + W - 10, y + 3, ACCENT);

        // tytul
        c.getMatrices().push();
        c.getMatrices().scale(1.6f, 1.6f, 1f);
        c.drawText(textRenderer, "Fs-AirStuck", (int) ((x + 18) / 1.6f), (int) ((y + 14) / 1.6f), 0xFFFFFFFF, true);
        c.getMatrices().pop();
        c.drawText(textRenderer, "Lewituj w powietrzu bez cofania", x + 18, y + 36, MUTED, false);

        // status
        String st = active ? "AKTYWNY" : "WYŁĄCZONY";
        int sw = textRenderer.getWidth(st) + 24;
        int sx = x + W - 18 - sw;
        round(c, sx, y + 16, sw, 18, 9, active ? 0xFF1E3A2A : 0xFF26262F);
        round(c, sx + 8, y + 22, 6, 6, 3, active ? GREEN : 0xFF6B6B7D);
        c.drawText(textRenderer, st, sx + 18, y + 21, active ? GREEN : MUTED, false);

        // przycisk glowny
        int bx = x + 18, by = y + 58, bw = W - 36, bh = 30;
        boolean hov = in(mx, my, bx, by, bw, bh);
        int base = active ? RED : ACCENT;
        round(c, bx, by, bw, bh, 8, hov ? lerpColor(base, 0xFFFFFFFF, 0.15f) : base);
        centered(c, active ? "WYŁĄCZ AIRSTUCK" : "WŁĄCZ AIRSTUCK", bx, by, bw, bh, 0xFFFFFFFF);

        // opcje
        for (int i = 0; i < 3; i++) {
            int ry = y + 98 + i * 36;
            int rx = x + 18;
            boolean h2 = in(mx, my, rx, ry, W - 36, 32);
            round(c, rx, ry, W - 36, 32, 7, h2 ? 0xFF24242F : 0xFF1D1D27);
            c.drawText(textRenderer, LABELS[i], rx + 12, ry + 6, 0xFFFFFFFF, false);
            c.drawText(textRenderer, DESCS[i], rx + 12, ry + 18, MUTED, false);

            float target = opt(i) ? 1f : 0f;
            anim[i] += (target - anim[i]) * 0.3f;
            drawSwitch(c, rx + W - 36 - 12 - 30, ry + 8, anim[i]);
        }

        // klawisz
        int ky = y + 206;
        round(c, x + 18, ky, W - 36, 32, 7, 0xFF1D1D27);
        c.drawText(textRenderer, "Klawisz AirStuck", x + 30, ky + 6, 0xFFFFFFFF, false);
        c.drawText(textRenderer, "Kliknij i naciśnij nowy klawisz", x + 30, ky + 18, MUTED, false);

        int kbw = 96, kbh = 20;
        int kbx = x + W - 18 - 12 - kbw, kby = ky + 6;
        boolean kh = in(mx, my, kbx, kby, kbw, kbh);
        int kc = waitingKey ? ACCENT : (kh ? 0xFF34344A : 0xFF2A2A3A);
        round(c, kbx, kby, kbw, kbh, 6, kc);
        String keyName = waitingKey ? "Naciśnij..." : FsAirStuckClient.toggleKey.getBoundKeyLocalizedText().getString();
        centered(c, keyName, kbx, kby, kbw, kbh, 0xFFFFFFFF);

        // stopka
        String hint = "Prawy Shift – otwórz to menu  •  ESC – zamknij";
        c.drawText(textRenderer, hint, x + (W - textRenderer.getWidth(hint)) / 2, y + H - 14, 0xFF5E5E73, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = (width - W) / 2;
        int y = (height - H) / 2;

        if (waitingKey) {
            waitingKey = false;
            return true;
        }
        if (button != 0) return super.mouseClicked(mx, my, button);

        if (in(mx, my, x + 18, y + 58, W - 36, 30)) {
            FsAirStuckClient.setActive(!FsAirStuckClient.isActive());
            return true;
        }
        for (int i = 0; i < 3; i++) {
            if (in(mx, my, x + 18, y + 98 + i * 36, W - 36, 32)) {
                toggleOpt(i);
                return true;
            }
        }
        if (in(mx, my, x + W - 18 - 12 - 96, y + 206 + 6, 96, 20)) {
            waitingKey = true;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingKey) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                InputUtil.Key key = InputUtil.fromKeyCode(keyCode, scanCode);
                FsAirStuckClient.toggleKey.setBoundKey(key);
                KeyBinding.updateKeysByCode();
                client.options.write();
            }
            waitingKey = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
