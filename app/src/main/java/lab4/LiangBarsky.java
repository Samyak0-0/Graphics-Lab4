package lab4;

import static org.lwjgl.opengl.GL11.*;

public class LiangBarsky {

    private int height, width;
    private final float x_min = -300, x_max = 300;
    private final float y_min = -300, y_max = 300;

    final float[][] lines = {
            { -400, 400, 400, -400 }, // diagonal
            { 150, -400, 150, 400 }, // vertical
            { -400, 150, 400, 150 }, // horizontal
            { 100, 100, -100, -100 }, // inside the clipping window
            { 600, 400, 600, -400 }, // outside the clipping window
    };

    LiangBarsky(int width, int height) {
        this.width = width;
        this.height = height;
    }

    private void setup2DOrthoProjection() {
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-width / 2, width / 2, -height / 2, height / 2, -1, 1);
        // glMatrixMode(GL_MODELVIEW);
        // glLoadIdentity();
    }

    private void drawGridLines() {
        glColor3f(0.8f, 0.8f, 0.8f);
        glBegin(GL_LINES);
        glVertex2i(-width / 2, 0);
        glVertex2i(width / 2, 0);
        glVertex2i(0, -height / 2);
        glVertex2i(0, height / 2);
        glEnd();
    }

    private void drawClippingWindow() {
        glColor3f(1f, 0.8f, 0.8f);
        glBegin(GL_LINE_LOOP);
        glVertex2f(x_min, y_min);
        glVertex2f(x_max, y_min);
        glVertex2f(x_max, y_max);
        glVertex2f(x_min, y_max);
        glEnd();
    }

    private void drawLine(float[] points) {
        glColor3f(0, 0, 0);
        glBegin(GL_LINES);
        for (int i = 0; i < 4; i += 2) {
            glVertex2f(points[i], points[i + 1]);
        }
        glEnd();
    }

    private void clipLine(float[] points) {
        float x1 = points[0], y1 = points[1], x2 = points[2], y2 = points[3];

        float[] pk = new float[5];
        float[] qk = new float[5];

        pk[1] = -(x2 - x1);
        qk[1] = x1 - x_min; // left
        pk[2] = (x2 - x1);
        qk[2] = x_max - x1; // right
        pk[3] = -(y2 - y1);
        qk[3] = y1 - y_min; // bottom
        pk[4] = (y2 - y1);
        qk[4] = y_max - y1; // top

        // NOTE: for parallel lines outside the boundary.
        if (pk[1] == 0) {
            if (qk[1] < 0) {
                return;
            }
        }
        if (pk[2] == 0) {
            if (qk[2] < 0) {
                return;
            }
        }
        if (pk[3] == 0) {
            if (qk[3] < 0) {
                return;
            }
        }
        if (pk[4] == 0) {
            if (qk[4] < 0) {
                return;
            }
        }

        float[] rk = new float[5];
        float u1 = 0;
        float u2 = 1;
        for (int i = 1; i < 5; i++) {
            rk[i] = (float) qk[i] / pk[i];
            if (pk[i] < 0) {
                u1 = Math.max(u1, rk[i]);
            } else if (pk[i] > 0) {
                u2 = Math.min(u2, rk[i]);
            }
        }

        // NOTE: Lines totally outside the boundary.
        if (u1 > u2) {
            return;
        }

        float x1_ = x1 + u1 * pk[2];
        float y1_ = y1 + u1 * pk[4];
        float x2_ = x1 + u2 * pk[2];
        float y2_ = y1 + u2 * pk[4];

        drawLine(new float[] { x1_, y1_, x2_, y2_ });
    }

    public void main() {
        setup2DOrthoProjection();
        drawGridLines();
        drawClippingWindow();

        for (int i = 0; i < lines.length; i++) {
            clipLine(lines[i]);
        }
    }

}
