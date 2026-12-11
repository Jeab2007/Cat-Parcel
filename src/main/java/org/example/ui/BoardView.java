package org.example.ui;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import org.example.logic.*;

final class BoardView extends GridPane {
    private static final int TILE = 64;
    private final Map<String, Image> images = new HashMap<>();

    BoardView() {
        for (String key : new String[]{"cat", "wall", "floor", "pad", "box", "cart"}) {
            images.put(key, loadSprite(key, TILE));
        }
        getStyleClass().add("board");
    }

    ImageView sprite(String key, int size) {
        ImageView view = new ImageView(images.get(key));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setSmooth(false);
        return view;
    }

    ImageView homeCat() {
        // Decode at an integer multiple of the 32 px sprite, before JavaFX lays it out.
        ImageView view = new ImageView(loadSprite("cat", 160));
        view.setSmooth(false);
        return view;
    }

    private Image loadSprite(String key, int size) {
        return new Image(getClass().getResource("/art/" + key + ".png").toExternalForm(),
                size, size, true, false);
    }

    void draw(Board board) {
        getChildren().clear();
        for (int y = 0; y < board.height(); y++) {
            for (int x = 0; x < board.width(); x++) {
                Position cell = new Position(x, y);
                String ground = board.isWall(cell) ? "wall" : "floor";
                StackPane tile = new StackPane(sprite(ground, TILE));
                if (board.isTarget(cell)) tile.getChildren().add(sprite("pad", TILE));
                Crate crate = board.crateAt(cell);
                if (crate != null) {
                    String art = crate instanceof RollingCrate ? "cart" : "box";
                    tile.getChildren().add(sprite(art, TILE));
                }
                if (board.player().equals(cell)) tile.getChildren().add(sprite("cat", TILE));
                add(tile, x, y);
            }
        }
    }
}
