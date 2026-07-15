package lab4;

import static org.lwjgl.opengl.GL11.*;

import java.util.Arrays;

public class SutherlandHodgemann {

    private int height, width;
    private final float x_min = -300, x_max = 300;
    private final float y_min = -300, y_max = 300;

    private float[] red = { 1, 0.7f, 0.7f };
    private float[] green = { 0.6f, 1f, 0.8f };

    final float[][] polygon = {
            { 400, -320 }, // bottom most and right
            { 600, -50 }, // most right
            { -150, 350 }, // top most vertex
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

    private float[] findVerticalIntersection(float[] p, float slope, String edge) {
        float x1 = p[0], y1 = p[1];
        float x = x1, y = y1;
        if (edge.equals("left")) {
            x = x_min;
        } else {
            x = x_max;
        }
        y = y1 + slope * (x - x1);
        return new float[] { x, y };
    }

    private float[] findHorizontalIntersection(float[] p, float slope, String edge) {
        float x1 = p[0], y1 = p[1];
        float x = x1, y = y1;
        if (edge.equals("bottom")) {
            y = y_min;
        } else {
            y = y_max;
        }
        x = (float) (y - y1) / slope;
        x += x1;
        return new float[] { x, y };
    }

    private float[][] clipForLeftEdge(float[][] points) {
        float[][] output = new float[points.length * 2][2];
        int idx = 0;

        for (int i = 0; i < points.length; i++) {
            float[] p1 = points[i];
            int next = (i + 1) % points.length;
            float[] p2 = points[next];
            float m = (float) (p2[1] - p1[1]) / (p2[0] - p1[0]);

            // outside to inside
            if (p1[0] < x_min && p2[0] > x_min) {
                float[] intersection = findVerticalIntersection(p1, m, "left");
                output[idx] = intersection;
                idx++;
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to inside
            if (p1[0] > x_min && p2[0] > x_min) {
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to outside
            if (p1[0] > x_min && p2[0] < x_min) {
                float[] intersection = findVerticalIntersection(p1, m, "left");
                output[idx] = intersection;
                idx++;
                continue;
            }

            // outside to outside
            // ignore the point
        }
        float[][] result = new float[idx][2];
        System.arraycopy(output, 0, result, 0, idx);

        return result;
    }

    private float[][] clipForRightEdge(float[][] points) {
        float[][] output = new float[points.length * 2][2];
        int idx = 0;

        for (int i = 0; i < points.length; i++) {
            float[] p1 = points[i];
            int next = (i + 1) % points.length;
            float[] p2 = points[next];
            float m = (float) (p2[1] - p1[1]) / (p2[0] - p1[0]);

            // outside to inside
            if (p1[0] > x_max && p2[0] < x_max) {
                float[] intersection = findVerticalIntersection(p1, m, "right");
                output[idx] = intersection;
                idx++;
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to inside
            if (p1[0] < x_max && p2[0] < x_max) {
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to outside
            if (p1[0] < x_max && p2[0] > x_max) {
                float[] intersection = findVerticalIntersection(p1, m, "right");
                output[idx] = intersection;
                idx++;
                continue;
            }
        }
        float[][] result = new float[idx][2];
        System.arraycopy(output, 0, result, 0, idx);

        return result;
    }

    private float[][] clipForBottomEdge(float[][] points) {
        float[][] output = new float[points.length * 2][2];
        int idx = 0;

        for (int i = 0; i < points.length; i++) {
            float[] p1 = points[i];
            int next = (i + 1) % points.length;
            float[] p2 = points[next];
            float m = (float) (p2[1] - p1[1]) / (p2[0] - p1[0]);

            // outside to inside
            if (p1[1] < y_min && p2[1] > y_min) {
                float[] intersection = findHorizontalIntersection(p1, m, "bottom");
                output[idx] = intersection;
                idx++;
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to inside
            if (p1[1] > y_min && p2[1] > y_min) {
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to outside
            if (p1[1] > y_min && p2[1] < y_min) {
                float[] intersection = findHorizontalIntersection(p1, m, "bottom");
                output[idx] = intersection;
                idx++;
                continue;
            }

            // outside to outside
            // ignore the point
        }
        float[][] result = new float[idx][2];
        System.arraycopy(output, 0, result, 0, idx);

        // for (float[] point : result) {
        // System.out.println(Arrays.toString(point));
        // }
        return result;
    }

    private float[][] clipForTopEdge(float[][] points) {
        float[][] output = new float[points.length * 2][2];
        int idx = 0;

        for (int i = 0; i < points.length; i++) {
            float[] p1 = points[i];
            int next = (i + 1) % points.length;
            float[] p2 = points[next];
            float m = (float) (p2[1] - p1[1]) / (p2[0] - p1[0]);

            // outside to inside
            if (p1[1] > y_max && p2[1] < y_max) {
                float[] intersection = findHorizontalIntersection(p1, m, "top");
                output[idx] = intersection;
                idx++;
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to inside
            if (p1[1] < y_max && p2[1] < y_max) {
                output[idx] = p2;
                idx++;
                continue;
            }
            // inside to outside
            if (p1[1] < y_max && p2[1] > y_max) {
                float[] intersection = findHorizontalIntersection(p1, m, "top");
                output[idx] = intersection;
                idx++;
                continue;
            }

            // outside to outside
            // ignore the point
        }
        float[][] result = new float[idx][2];
        System.arraycopy(output, 0, result, 0, idx);

        // for (float[] point : result) {
        // System.out.println(Arrays.toString(point));
        // }
        return result;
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
