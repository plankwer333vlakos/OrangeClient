package ru.orange.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ClickGui extends Screen {
    private static final int BG = 0xFF0D0D0D;
    private static final int PANEL = 0xFF151515;
    private static final int ROW = 0xFF1B1B1B;
    private static final int ORANGE = 0xFFFF6A00;
    private static final int WHITE = 0xFFF4F4F4;
    private static final int MUTED = 0xFF929292;

    private int category = 1;

    public ClickGui() {
        super(Component.literal("Orange Client"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 250;
        int top = height / 2 - 155;
        int right = left + 500;
        int bottom = top + 310;

        g.fill(0, 0, width, height, 0x99000000);
        g.fill(left, top, right, bottom, BG);
        g.fill(left, top, right, top + 3, ORANGE);
        g.fill(left, top + 3, left + 128, bottom, PANEL);

        g.drawString(font, "ORANGE CLIENT", left + 16, top + 18, ORANGE);
        g.drawString(font, "FABRIC  /  26.4", left + 16, top + 36, MUTED);

        String[] tabs = {"Combat", "Visuals", "Player", "World", "Settings"};
        for (int i = 0; i < tabs.length; i++) {
            int yy = top + 75 + i * 33;
            if (category == i) {
                g.fill(left + 7, yy - 6, left + 120, yy + 18, 0xFF292019);
                g.fill(left + 7, yy - 6, left + 10, yy + 18, ORANGE);
            }
            g.drawString(font, tabs[i], left + 20, yy, category == i ? ORANGE : MUTED);
        }

        int cx = left + 148;
        g.drawString(font, category == 1 ? "VISUAL MODULES" : tabs[category].toUpperCase(), cx, top + 20, WHITE);
        g.fill(cx, top + 40, right - 18, top + 41, 0xFF333333);

        if (category == 1) {
            toggleRow(g, cx, top + 54, "TargetESP", "Подсветка ближайшего игрока", ClientConfig.targetEspEnabled);
            toggleRow(g, cx, top + 99, "Target Highlight", "Штатный контур Minecraft", ClientConfig.targetHighlight);

            g.fill(cx, top + 197, right - 18, top + 249, ROW);
            g.drawString(font, "Render distance", cx + 10, top + 207, WHITE);
            g.drawString(font, String.format("%.0f blocks", ClientConfig.range), right - 112, top + 207, ORANGE);
            int bx = cx + 10, by = top + 232, bw = right - cx - 40;
            g.fill(bx, by, bx + bw, by + 4, 0xFF393939);
            g.fill(bx, by, bx + (int)(bw * ClientConfig.range / 64.0), by + 4, ORANGE);

            g.drawString(font, "Target", cx + 10, top + 269, MUTED);
            String name = TargetManager.getTarget() == null
                    ? "No player in range"
                    : TargetManager.getTarget().getName().getString();
            g.drawString(font, name, cx + 70, top + 269, WHITE);
        } else {
            g.drawString(font, "Эта категория пока не содержит модулей.", cx, top + 70, MUTED);
        }

        g.fill(left + 12, bottom - 25, right - 12, bottom - 24, ORANGE);
        g.drawString(font, "ORANGE CLIENT", left + 16, bottom - 16, MUTED);
        g.drawString(font, "RIGHT SHIFT  /  CLOSE", right - 155, bottom - 16, ORANGE);
        super.render(g, mouseX, mouseY, delta);
    }

    private void toggleRow(GuiGraphics g, int x, int y, String title, String subtitle, boolean enabled) {
        g.fill(x, y, width / 2 + 230, y + 39, ROW);
        g.drawString(font, title, x + 10, y + 6, WHITE);
        g.drawString(font, subtitle, x + 10, y + 22, MUTED);
        int tx = width / 2 + 190;
        g.fill(tx, y + 11, tx + 28, y + 25, enabled ? ORANGE : 0xFF444444);
        g.fill(tx + (enabled ? 15 : 2), y + 13, tx + (enabled ? 26 : 13), y + 23, WHITE);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(mx, my, button);

        int left = width / 2 - 250;
        int top = height / 2 - 155;

        if (mx >= left + 7 && mx <= left + 124) {
            int selected = (int)((my - (top + 69)) / 33);
            if (selected >= 0 && selected < 5) category = selected;
            return true;
        }

        if (category == 1) {
            int toggleX = width / 2 + 185;
            if (mx >= toggleX && mx <= toggleX + 48) {
                if (my >= top + 54 && my <= top + 93) {
                    ClientConfig.targetEspEnabled = !ClientConfig.targetEspEnabled;
                    if (!ClientConfig.targetEspEnabled) TargetManager.clear();
                    return true;
                }
                if (my >= top + 99 && my <= top + 138) {
                    ClientConfig.targetHighlight = !ClientConfig.targetHighlight;
                    return true;
                }
            }

            if (my >= top + 224 && my <= top + 245) {
                ClientConfig.range = Math.clamp((mx - (left + 158)) / 320.0 * 64.0, 4.0, 64.0);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        int left = width / 2 - 250;
        int top = height / 2 - 155;
        if (category == 1 && my >= top + 224 && my <= top + 245) {
            ClientConfig.range = Math.clamp((mx - (left + 158)) / 320.0 * 64.0, 4.0, 64.0);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
