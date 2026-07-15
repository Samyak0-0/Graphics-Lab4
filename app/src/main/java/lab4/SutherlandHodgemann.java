package lab4;

import static org.lwjgl.opengl.GL11.*;

public class SutherlandHodgemann {

    private int height, width;
    private final float x_min = -300, x_max = 300;
    private final float y_min = -300, y_max = 300;

    private float[] red = { 1, 0.7f, 0.7f };
    private float[] green = { 0.6f, 1f, 0.8f };

    final float[][] polygon = {
            { 400, -320 }, // bottom most and right
            { 600, -50 }, // most right
            { -100, 200 }, // inside clipping window
            { -700, 50 }, // farthest left
            { 50, -320 }, // 1st point ko left
    };

    SutherlandHodgemann(int height, int width) {
        this.height = height;
        this.width = width;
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
        glColor3f(0.8f, 0.8f, 1f);
        glBegin(GL_LINE_LOOP);
        glVertex2f(x_min, y_min);
        glVertex2f(x_max, y_min);
        glVertex2f(x_max, y_max);
        glVertex2f(x_min, y_max);
        glEnd();
    }

    private void drawPolygon(float[][] points, float[] color) {
        glColor3fv(color);
        glBegin(GL_POLYGON);
        for (int i = 0; i < points.length; i++) {
            glVertex2f(points[i][0], points[i][1]);
        }
        glEnd();

    }

    private float[][] clipForLeftEdge(float[][] points) {

    }

    private float[][] clipForRightEdge(float[][] points) {

    }

    private float[][] clipForBottomEdge(float[][] points) {

    }

    private float[][] clipForTopEdge(float[][] points) {

    }

    private void clipPolygon(float[][] points) {
        float[][] newPoints;
        newPoints = clipForLeftEdge(points);
        newPoints = clipForRightEdge(newPoints);
        newPoints = clipForTopEdge(newPoints);
        newPoints = clipForBottomEdge(newPoints);
        drawPolygon(newPoints, green);

    }

    public void main() {

        setup2DOrthoProjection();

        drawPolygon(polygon, red);
        clipPolygon(polygon);

        drawGridLines();
        drawClippingWindow();
    }

}
