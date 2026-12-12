package org.ui;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import org.logic.*;

/** Renders a board as a JavaFX grid of layered pixel sprites. */
final class BoardView extends GridPane {
    private static final int TILE = 64;
    private static final Map<Class<? extends Crate>, ParcelArt> MISSION_PARCELS = Map.of(
            FruitCrate.class, new ParcelArt("fruit", "ลังผลไม้", "เข็นได้เฉพาะซ้ายขวา"),
            SparePartsCrate.class, new ParcelArt("spares", "ลังอะไหล่", "เข็นได้เฉพาะขึ้นลง"),
            CargoCrate.class, new ParcelArt("cargo", "ลังล้อเลื่อน", "ไหลได้สูงสุด 2 ช่อง"),
            SealedCrate.class, new ParcelArt("sealed", "ลังประทับตรา", "จอดบนดาวแล้วล็อก")
    );
    private static final Map<TargetType, ParcelArt> PAD_ART = Map.of(
            TargetType.ANY, new ParcelArt("pad", "ช่องดาว", "รับพัสดุได้ทุกแบบ"),
            TargetType.CARDBOARD, new ParcelArt("pad-cardboard", "ช่องรูปกล่อง", "รับกล่องกระดาษ"),
            TargetType.ROLLING, new ParcelArt("pad-rolling", "ช่องรูปล้อ", "รับกล่องติดล้อ")
    );
    private final Map<String, Image> images = new HashMap<>();

    /**
     * Visual information shared by board tiles and the on-screen legend.
     *
     * @param sprite the asset name without its file extension
     * @param label the display name
     * @param hint the short rule shown in the legend
     */
    record ParcelArt(String sprite, String label, String hint) {}

    /**
     * Looks up the visual details of a mission parcel.
     *
     * @param crate the parcel instance
     * @return its visual details or {@code null} for a standard parcel
     */
    static ParcelArt missionCrateArt(Crate crate) {
        return MISSION_PARCELS.get(crate.getClass());
    }

    /**
     * Looks up the sprite and legend for a delivery pad.
     *
     * @param type the delivery pad type
     * @return its visual details or {@code null} for a cell without a pad
     */
    static ParcelArt targetArt(TargetType type) {
        return PAD_ART.get(type);
    }

    /** Preloads board sprites before the first draw. */
    BoardView() {
        for (String key : new String[]{"cat", "wall", "floor", "box", "cart", "briefcase", "pad-mismatch"}) {
            images.put(key, loadSprite(key, TILE));
        }
        for (ParcelArt art : MISSION_PARCELS.values()) {
            images.put(art.sprite(), loadSprite(art.sprite(), TILE));
        }
        for (ParcelArt art : PAD_ART.values()) {
            images.put(art.sprite(), loadSprite(art.sprite(), TILE));
        }
        getStyleClass().add("board");
    }

    /**
     * Creates a display node for an already loaded board sprite.
     *
     * @param key the sprite asset name
     * @param size the display size in pixels
     * @return the image view
     */
    ImageView sprite(String key, int size) {
        ImageView view = new ImageView(images.get(key));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setSmooth(false);
        return view;
    }

    /**
     * Loads the cat at an integer scale for the home and mission screens.
     *
     * @return the enlarged pixel-art image view
     */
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

    /**
     * Redraws floors, walls, delivery pads, parcels and the cat from the current board state.
     *
     * @param board the board to display
     */
    void draw(Board board) {
        getChildren().clear();
        for (int y = 0; y < board.height(); y++) {
            for (int x = 0; x < board.width(); x++) {
                Position cell = new Position(x, y);
                String ground = board.isWall(cell) ? "wall" : "floor";
                StackPane tile = new StackPane(sprite(ground, TILE));
                ParcelArt pad = targetArt(board.targetType(cell));
                if (pad != null) tile.getChildren().add(sprite(pad.sprite(), TILE));
                Crate crate = board.crateAt(cell);
                if (crate != null) {
                    tile.getChildren().add(sprite(crateArt(crate), TILE));
                    if (pad != null && !board.isDelivered(crate)) {
                        tile.getChildren().add(sprite("pad-mismatch", TILE));
                    }
                }
                if (board.player().equals(cell)) tile.getChildren().add(sprite("cat", TILE));
                add(tile, x, y);
            }
        }
    }

    private String crateArt(Crate crate) {
        ParcelArt art = missionCrateArt(crate);
        if (art != null) return art.sprite();
        if (crate instanceof Briefcase) return "briefcase";
        if (crate instanceof RollingCrate) return "cart";
        return "box";
    }
}
