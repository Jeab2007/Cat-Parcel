package org.ui;

import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.text.Font;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.logic.*;

/**
 * JavaFX application coordinating navigation, input, sound and board updates.
 *
 * @see Board
 */
public final class CatParcelApp extends Application {
    private final BoardView boardView = new BoardView();
    private final HBox cardboardLegend = legend("box", "กล่องกระดาษ", "ขยับครั้งละ 1 ช่อง");
    private final HBox briefcaseLegend = legend("briefcase", "กระเป๋านักธุรกิจ", "ขยับครั้งละ 2 ช่อง");
    private final HBox rollingLegend = legend("cart", "กล่องติดล้อ", "ไหลจนเจอสิ่งกีดขวาง");
    private final VBox specialLegend = new VBox();
    private final VBox targetLegend = new VBox(9);
    private final Region orderSpacer = new Region();
    private final GameSound sound = new GameSound();
    private final Label title = label("", "level-title");
    private final Label brief = label("", "brief");
    private final Label ticket = label("", "eyebrow");
    private final Label progress = label("", "progress");
    private final Label status = label("", "status");
    private final Button undo = button("ย้อนก้าว  Z", this::undo);
    private final Button reset = button("เริ่มด่านใหม่  R", this::reset);
    private final Button next = button("", this::advance);
    private final Button audio = button("เสียงเปิด ♪", this::toggleSound);
    private final CampaignProgress campaign = new CampaignProgress(
            Path.of(System.getProperty("user.home"), ".cat-parcel-progress"), Level.CAMPAIGN.size());
    private Scene scene;
    private Parent gameScreen;
    private int levelIndex;
    private Board board;

    /**
     * Loads game assets and opens the home screen.
     *
     * @param stage the primary JavaFX window
     */
    @Override
    public void start(Stage stage) {
        for (String name : new String[]{"IBMPlexSansThai-Regular", "IBMPlexSansThai-SemiBold", "PressStart2P-Regular"}) {
            Font.loadFont(getClass().getResource("/font/" + name + ".ttf").toExternalForm(), 15);
        }
        gameScreen = createGameScreen();
        scene = new Scene(createHomeScreen(), 866, 657);
        scene.getStylesheets().addAll(getClass().getResource("/parcel.css").toExternalForm(),
                getClass().getResource("/menu.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        stage.setTitle("Cat Parcel · โกดังแมวส่งด่วน");
        stage.getIcons().add(boardView.sprite("cat", 32).getImage());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private Parent createHomeScreen() {
        return MenuScreens.home(boardView.homeCat(), this::showLevelMap);
    }

    private void showLevelMap() {
        scene.setRoot(MenuScreens.levelMap(campaign, this::openLevel,
                () -> scene.setRoot(createHomeScreen())));
    }

    private void openLevel(int index) {
        if (!campaign.canPlay(index)) return;
        MissionRequest request = MissionRequest.forLevel(index + 1);
        if (request == null) {
            startLevel(index);
        } else {
            scene.setRoot(MenuScreens.missionIntro(index + 1, request, boardView.homeCat(),
                    () -> startLevel(index), this::showLevelMap));
        }
    }

    private void startLevel(int index) {
        levelIndex = index;
        reset();
        scene.setRoot(gameScreen);
        boardView.requestFocus();
    }

    private Parent createGameScreen() {
        Label brand = label("CAT PARCEL", "brand");
        Label subtitle = label("โกดังแมวส่งด่วน", "subtitle");
        HBox header = row(12, boardView.sprite("cat", 56), new VBox(brand, subtitle), spacer(),
                button("เลือกด่าน", this::showLevelMap), audio);
        header.getStyleClass().add("header");

        VBox order = new VBox(9, ticket, progress, title, brief, orderSpacer,
                label("คู่มือพัสดุ", "legend-title"),
                cardboardLegend, briefcaseLegend, specialLegend, rollingLegend, targetLegend);
        order.getStyleClass().add("order");
        order.setPrefWidth(228);
        brief.setWrapText(true);
        HBox play = new HBox(16, boardView, order);
        play.setAlignment(Pos.CENTER);

        next.getStyleClass().add("primary");
        HBox actions = row(8, undo, reset, spacer(), status, next);
        actions.getStyleClass().add("game-actions");
        VBox main = new VBox(12, play, actions);
        main.getStyleClass().add("main");
        return new VBox(header, main);
    }

    private HBox legend(String art, String name, String note) {
        return row(8, boardView.sprite(art, 36),
                new VBox(label(name, "legend-name"), label(note, "legend-note")));
    }

    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private static HBox row(double gap, javafx.scene.Node... nodes) {
        HBox row = new HBox(gap, nodes);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Region spacer() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void keyPressed(KeyEvent event) {
        if (scene.getRoot() != gameScreen) return;
        if (event.isMetaDown() || event.isControlDown() || event.isAltDown()) return;
        switch (event.getCode()) {
            case UP, W -> move(Direction.UP);
            case DOWN, S -> move(Direction.DOWN);
            case LEFT, A -> move(Direction.LEFT);
            case RIGHT, D -> move(Direction.RIGHT);
            case Z -> undo();
            case R -> reset();
            default -> { return; }
        }
        event.consume();
    }

    private void move(Direction direction) {
        if (board.isComplete()) return;
        Position nextCell = board.player().step(direction);
        boolean pushing = board.crateAt(nextCell) != null;
        if (board.move(direction)) {
            boolean won = board.isComplete();
            if (won) campaign.finish(levelIndex);
            if (pushing) sound.playPush(won);
            refresh("");
        } else {
            refresh("ทางนี้ติด ลองเข้าจากอีกด้าน");
        }
    }

    private void undo() {
        if (board.undo()) refresh("ย้อนหนึ่งก้าวแล้ว");
    }

    private void reset() {
        Level level = Level.CAMPAIGN.get(levelIndex);
        board = new Board(level);
        updateLegends();
        ticket.setText("ใบส่งของ   %02d / %02d".formatted(levelIndex + 1, Level.CAMPAIGN.size()));
        title.setText(level.name());
        brief.setText(level.order());
        refresh("");
    }

    private void updateLegends() {
        boolean hasBriefcase = board.crates().stream().anyMatch(Briefcase.class::isInstance);
        BoardView.ParcelArt special = board.crates().stream()
                .map(BoardView::missionCrateArt)
                .filter(art -> art != null)
                .findFirst().orElse(null);

        boolean hasCardboard = board.crates().stream().anyMatch(CardboardCrate.class::isInstance);
        boolean hasRolling = board.crates().stream().anyMatch(RollingCrate.class::isInstance);
        showLegend(cardboardLegend, hasCardboard);
        showLegend(briefcaseLegend, hasBriefcase);
        showLegend(rollingLegend, hasRolling);
        var targets = board.targetTypes();
        showLegend(orderSpacer, special == null && targets.size() <= 1);
        targetLegend.getChildren().clear();
        for (TargetType type : targets) {
            BoardView.ParcelArt art = BoardView.targetArt(type);
            targetLegend.getChildren().add(legend(art.sprite(), art.label(), art.hint()));
        }
        showLegend(specialLegend, special != null);
        specialLegend.getChildren().clear();
        if (special != null) {
            specialLegend.getChildren().add(legend(special.sprite(), special.label(), special.hint()));
        }
    }

    private void showLegend(Region legend, boolean show) {
        legend.setVisible(show);
        legend.setManaged(show);
    }

    private void advance() {
        if (!board.isComplete()) return;
        if (levelIndex + 1 == Level.CAMPAIGN.size()) showLevelMap();
        else openLevel(levelIndex + 1);
    }

    private void toggleSound() {
        sound.toggle();
        audio.setText(sound.enabled() ? "เสียงเปิด ♪" : "เสียงปิด");
    }

    private void refresh(String message) {
        boardView.draw(board);
        boolean won = board.isComplete();
        boolean last = levelIndex == Level.CAMPAIGN.size() - 1;
        progress.setText("เดิน " + board.steps() + " ก้าว");
        undo.setDisable(board.steps() == 0);
        next.setText(last ? "กลับหน้าเลือกด่าน" : "ด่านถัดไป →");
        next.setVisible(won);
        next.setManaged(won);
        if (won) {
            message = last
                    ? "ส่งครบ " + Level.CAMPAIGN.size() + " ด่าน · ใช้ " + board.steps() + " ก้าว"
                    : "ส่งสำเร็จ · ใช้ " + board.steps() + " ก้าว";
        }
        status.setText(message.isEmpty() ? "เดินด้วยปุ่มลูกศร หรือ W A S D" : message);
        status.getStyleClass().remove("success");
        if (won) status.getStyleClass().add("success");
    }

    /** Releases audio resources when the application stops. */
    @Override
    public void stop() { sound.close(); }
}
