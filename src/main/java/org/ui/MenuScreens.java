package org.ui;

import java.util.function.IntConsumer;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.logic.Level;

/** Builds the home page, mission introductions and level selection map. */
final class MenuScreens {
    private static final int MAP_WIDTH = 810;
    private static final int ROW_HEIGHT = 158;
    private static final int PER_ROW = 5;

    private MenuScreens() {}

    /**
     * Builds the first screen shown to the player.
     *
     * @param cat the cat illustration
     * @param openMap the action for the play button
     * @return the home screen root
     */
    static Parent home(ImageView cat, Runnable openMap) {
        Label title = label("CAT\nPARCEL", "home-title");
        Label subtitle = label("ไปรษณีย์แมวแห่งเมืองท่า", "home-subtitle");
        Label introduction = label("เข็นพัสดุให้ถึงจุดส่ง แล้วเปิดเส้นทาง\nผ่านโกดังทั้ง 25 ด่าน", "home-intro");
        Button play = button("เริ่มเล่น  →", "start-button", openMap);
        VBox copy = new VBox(8, title, subtitle, introduction, play);
        copy.getStyleClass().add("home-copy");

        StackPane illustration = new StackPane(MenuArtwork.home(), cat);
        cat.setTranslateY(48);
        HBox card = new HBox(copy, illustration);
        card.getStyleClass().add("home-card");
        StackPane page = new StackPane(card);
        page.getStyleClass().add("home-page");
        return page;
    }

    /**
     * Builds a mission screen with a background and a dialogue box.
     *
     * @param levelNumber the one-based number printed on the mission ticket
     * @param request the text, hint and artwork for the mission
     * @param cat the cat illustration
     * @param startLevel the action for the start button
     * @param goBack the action for returning to the map
     * @return the mission screen root
     */
    static Parent missionIntro(int levelNumber, MissionRequest request, ImageView cat,
                               Runnable startLevel, Runnable goBack) {
        Label ticket = label("ใบส่งของ  %02d".formatted(levelNumber), "mission-ticket");
        Label speaker = label(request.speaker(), "mission-speaker");
        Label dialogue = label(request.dialogue(), "mission-dialogue");
        dialogue.setWrapText(true);

        Button start = button("เริ่มภารกิจ  →", "start-button", startLevel);
        Button back = button("กลับแผนที่", "mission-back", goBack);
        HBox actions = new HBox(12, start, back);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox message = new VBox(12, ticket, speaker, dialogue);
        if (!request.hint().isBlank()) {
            Label hint = label(request.hint(), "mission-hint");
            hint.setWrapText(true);
            message.getChildren().add(hint);
        }
        message.getStyleClass().add("mission-dialogue-box");

        VBox card = new VBox(10, MenuArtwork.missionScene(request.artwork(), cat), message, actions);
        card.getStyleClass().add("mission-scene-card");
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane page = new StackPane(card);
        page.getStyleClass().add("mission-scene-page");
        return page;
    }

    /**
     * Builds a scrollable campaign map from level data and saved progress.
     *
     * @param progress the current campaign progress
     * @param openLevel action receiving the selected level index
     * @param goHome action for the home button
     * @return the level selection screen root
     */
    static Parent levelMap(CampaignProgress progress, IntConsumer openLevel, Runnable goHome) {
        int total = Level.CAMPAIGN.size();
        Point2D[] route = new Point2D[total];
        for (int index = 0; index < total; index++) route[index] = stop(index);

        int height = ((total + PER_ROW - 1) / PER_ROW) * ROW_HEIGHT + 35;
        Pane map = new Pane(MenuArtwork.route(MAP_WIDTH, height, route));
        map.setPrefSize(MAP_WIDTH, height);
        for (int index = 0; index < total; index++) {
            int level = index;
            String name = Level.CAMPAIGN.get(index).name();
            Button stop = button(String.format("%02d", index + 1), "route-stop", () -> openLevel.accept(level));
            boolean unlocked = progress.canPlay(index);
            if (index < progress.completed()) stop.getStyleClass().add("visited-stop");
            else if (unlocked) stop.getStyleClass().add("current-stop");
            else {
                stop.getStyleClass().add("locked-stop");
                stop.setGraphic(MenuArtwork.lock());
                stop.setContentDisplay(ContentDisplay.TOP);
                stop.setGraphicTextGap(2);
            }
            boolean special = MissionRequest.forLevel(index + 1) != null;
            String description = special ? name + " · ภารกิจพิเศษ" : name;
            stop.setTooltip(new Tooltip(description));
            stop.setAccessibleText("ด่าน " + (index + 1) + " " + description + (unlocked ? "" : " ยังล็อกอยู่"));
            stop.setDisable(!unlocked);
            stop.resizeRelocate(route[index].getX() - 30, route[index].getY() - 30, 60, 60);
            map.getChildren().add(stop);
            if (special) {
                Canvas flag = MenuArtwork.missionFlag();
                flag.relocate(route[index].getX() + 15, route[index].getY() - 36);
                map.getChildren().add(flag);
            }
        }

        ScrollPane scroll = new ScrollPane(new StackPane(map));
        scroll.getStyleClass().add("route-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scroll.setFitToWidth(true);
        int next = Math.min(progress.completed(), total - 1);
        scroll.viewportBoundsProperty().addListener((observable, previous, current) -> {
            if (previous.getHeight() > 0 || current.getHeight() <= 0) return;
            double range = Math.max(1, height - current.getHeight());
            scroll.setVvalue(Math.max(0, Math.min(1, (route[next].getY() - current.getHeight() / 2) / range)));
        });

        Label title = label("เส้นทางส่งพัสดุ", "map-title");
        Label count = label("ผ่านแล้ว " + progress.completed() + " / " + total + " ด่าน", "map-count");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox header = new HBox(18, button("← หน้าโฮม", "map-back", goHome), title, space, count);
        header.getStyleClass().add("map-header");
        header.setAlignment(Pos.CENTER_LEFT);

        VBox page = new VBox(header, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        page.getStyleClass().add("map-page");
        return page;
    }

    // Each row travels in the opposite direction, leaving space to turn at either edge.
    private static Point2D stop(int index) {
        int row = index / PER_ROW;
        int column = index % PER_ROW;
        if (row % 2 != 0) column = PER_ROW - 1 - column;
        int x = 94 + column * 154;
        int y = 90 + row * ROW_HEIGHT + (column % 2 == 0 ? 0 : 36);
        return new Point2D(x, y);
    }

    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private static Button button(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setOnAction(event -> action.run());
        return button;
    }
}
