package lab4;

import static org.lwjgl.opengl.GL11.*;

public class CohenSutherland {
    int height, width;
    final float[][] lines = {
            { -400, -400, 400, 400 }, // diagonal
            { -150, -400, -150, 400 }, // vertical
            { -400, 150, 400, 150 }, // horizontal
            { 100, -100, -100, 100 }, // inside the clipping window
            { 600, 400, 600, -400 }, // outside the clipping window
    };

    private final float x_min = -300;
    private final float x_max = 300;
    private final float y_min = -300;
    private final float y_max = 300;

    CohenSutherland(int width, int height) {
        this.width = width;
        this.height = height;
    }

    private void setup2DOrthoProjection(int width, int height) {
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-width / 2, width / 2, -height / 2, height / 2, -1, 1);
        // GL11.glMatrixMode(GL11.GL_MODELVIEW);
        // GL11.glLoadIdentity();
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
        glColor3f(0f, 0f, 0f);
        glBegin(GL_LINES);
        for (int i = 0; i < 4; i += 2) {
            glVertex2f(points[i], points[i + 1]);
        }
        glEnd();
    }

    private int getCode(float x, float y) {
        int out = 0000;
        if (x < x_min) {
            out |= 1;
        }
        if (x > x_max) {
            out |= 2;
        }
        if (y < y_min) {
            out |= 4;
        }
        if (y > y_max) {
            out |= 8;
        }
        return out;
    }

    private float[] findVerticalClippedPoint(int code, float x1, float y1, float m) {

        // vertical boundary ie left ra right check
        float x = x1, y = y1;
        if ((code & 1) != 0 || (code & 2) != 0) {
            if ((code & 1) != 0) {
                x = x_min;
            } else {
                x = x_max;
            }
            y = y1 + m * (x - x1);
        }
        return new float[] { x, y };
    }

    private float[] findHorizontalClippedPoint(int code, float x1, float y1, float m) {

        // horizontal boundary ie top ra bottom check
        float x = x1, y = y1;
        if ((code & 4) != 0 || (code & 8) != 0) {
            if ((code & 4) != 0) {
                y = y_min;
            } else {
                y = y_max;
            }
            x = (float) (y - y1) / m;
            x += x1;
        }
        return new float[] { x, y };
    }

    private void clipLine(float[] points) { // x1, y1, x2, y2
        int p1 = getCode(points[0], points[1]);
        int p2 = getCode(points[2], points[3]);

        // Java automatically handles infinity floating point arithmetic
        // (i.e slope = Float.POSITIVE_INFINITY)
        float slope = (float) (points[3] - points[1]) / (points[2] - points[0]);

        float[] a1 = { points[0], points[1] };
        float[] b1 = { points[2], points[3] };

        if (p1 == 0 && p2 == 0) {
            drawLine(points);
            return;
        }

        if ((p1 & p2) != 0) {
            return;
        }

        if (p1 != 0) {
            a1 = findVerticalClippedPoint(p1, points[0], points[1], slope);
            a1 = findHorizontalClippedPoint(p1, a1[0], a1[1], slope);
        }

        if (p2 != 0) {
            b1 = findVerticalClippedPoint(p2, points[2], points[3], slope);
            b1 = findHorizontalClippedPoint(p2, b1[0], b1[1], slope);
        }

        clipLine(new float[] { a1[0], a1[1], b1[0], b1[1] });
    }

    public void main() {
        setup2DOrthoProjection(width, height);
        drawGridLines();
        drawClippingWindow();

        for (int i = 0; i < lines.length; i++) {
            clipLine(lines[i]);
        }
    }
}
