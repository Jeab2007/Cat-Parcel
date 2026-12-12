package org.ui;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

/** Supplies pixel-art backgrounds and draws the route, flags and lock icons. */
final class MenuArtwork {
    private MenuArtwork() {}

    /**
     * Loads the harbor illustration.
     *
     * @return the home screen background
     */
    static ImageView home() {
        return new ImageView(load("port-home", 452, 500));
    }

    /**
     * Overlays the cat on the mission illustration.
     *
     * @param artwork the mission background asset name
     * @param cat the cat image view
     * @return the combined scene
     */
    static Pane missionScene(String artwork, ImageView cat) {
        ImageView backdrop = new ImageView(load(artwork, 736, 0));
        cat.setFitWidth(96);
        cat.setFitHeight(96);
        cat.relocate(279, 177);
        return new Pane(backdrop, cat);
    }

    /**
     * Draws a continuous route through the same coordinates used to place the level buttons.
     *
     * @param width the width in pixels
     * @param height the height in pixels
     * @param stops the button centers in campaign order
     * @return the rendered map canvas
     */
    static Canvas route(int width, int height, Point2D[] stops) {
        // Paint at half resolution so the road and the decorations share the same pixel size.
        Canvas small = new Canvas(width / 2, (height + 1) / 2);
        GraphicsContext g = small.getGraphicsContext2D();
        g.drawImage(load("port-map", 0, 0), 0, 0);
        road(g, stops, 18, "#716751");
        road(g, stops, 14, "#dca766");
        road(g, stops, 10, "#f2cf89");
        road(g, stops, 1, "#fff1bd", 4, 5);

        Canvas map = new Canvas(width, height);
        GraphicsContext output = map.getGraphicsContext2D();
        output.setImageSmoothing(false);
        output.drawImage(small.snapshot(null, null), 0, 0, width, small.getHeight() * 2);
        return map;
    }

    /**
     * Draws the lock marker for a level that is still unavailable.
     *
     * @return the lock icon
     */
    static Canvas lock() {
        Canvas canvas = new Canvas(14, 12);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#ded7b6"));
        g.fillRect(4, 0, 6, 2);
        g.fillRect(2, 2, 2, 4);
        g.fillRect(10, 2, 2, 4);
        g.fillRect(2, 6, 10, 6);
        g.setFill(Color.web("#3f5553"));
        g.fillRect(6, 8, 2, 3);
        return canvas;
    }

    /**
     * Draws the flag marker for a level with a mission request.
     *
     * @return the mission flag icon
     */
    static Canvas missionFlag() {
        Canvas flag = new Canvas(18, 21);
        flag.setMouseTransparent(true);
        flag.getStyleClass().add("mission-flag");
        GraphicsContext g = flag.getGraphicsContext2D();
        g.setFill(Color.web("#282633"));
        g.fillRect(1, 1, 4, 19);
        g.fillPolygon(new double[]{3, 17, 14, 17, 3}, new double[]{1, 1, 6, 12, 12}, 5);
        g.setFill(Color.web("#f5d89b"));
        g.fillRect(2, 2, 2, 17);
        g.setFill(Color.web("#f2b84b"));
        g.fillPolygon(new double[]{4, 15, 12, 15, 4}, new double[]{2, 2, 6, 11, 11}, 5);
        g.setFill(Color.web("#ffe2a3"));
        g.fillRect(4, 2, 10, 2);
        return flag;
    }

    private static Image load(String name, int width, int height) {
        return new Image(MenuArtwork.class.getResource("/art/" + name + ".png").toExternalForm(),
                width, height, true, false);
    }

    private static void road(GraphicsContext g, Point2D[] stops, int width, String color, double... dashes) {
        g.setStroke(Color.web(color));
        g.setLineWidth(width);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineDashes(dashes);
        g.beginPath();
        g.moveTo(stops[0].getX() / 2, stops[0].getY() / 2);
        for (int i = 1; i < stops.length; i++) {
            Point2D a = stops[i - 1].multiply(0.5);
            Point2D b = stops[i].multiply(0.5);
            double middle = (a.getX() + b.getX()) / 2;
            if (a.getX() == b.getX()) {
                double bend = a.getX() < 100 ? a.getX() - 34 : a.getX() + 34;
                g.bezierCurveTo(bend, a.getY() + 14, bend, b.getY() - 14, b.getX(), b.getY());
            } else {
                g.bezierCurveTo(middle, a.getY(), middle, b.getY(), b.getX(), b.getY());
            }
        }
        g.stroke();
    }
}
