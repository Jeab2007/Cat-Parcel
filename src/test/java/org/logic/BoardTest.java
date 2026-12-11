package org.logic;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board sample(LevelGoal goal, String... rows) {
        return new Board(new Level("test", "", List.of(rows), goal));
    }

    @Test
    void movingChangesOnlyPlayerAndUndoRestoresIt() {
        Board board = new Board(Level.CAMPAIGN.get(0));
        Position start = board.player();
        assertFalse(board.undo());
        assertTrue(board.move(Direction.RIGHT));
        assertEquals(new Position(3, 4), board.player());
        assertEquals(1, board.steps());
        assertTrue(board.undo());
        assertEquals(start, board.player());
        assertEquals(0, board.steps());
    }

    @Test
    void pushingCardboardMovesItExactlyOneCell() {
        Board board = sample(new AllCratesGoal(), "@C  .");
        assertTrue(board.move(Direction.RIGHT));
        assertInstanceOf(CardboardCrate.class, board.crateAt(new Position(2, 0)));
        assertFalse(board.isComplete());
    }

    @Test
    void rollingCratePassesPadAndStopsBeforeWall() {
        Board board = sample(new RollingCrateGoal(), "@R . #");
        assertTrue(board.move(Direction.RIGHT));
        assertInstanceOf(RollingCrate.class, board.crateAt(new Position(4, 0)));
        assertFalse(board.isComplete());
    }

    @Test
    void cardboardBrakesWheelsAndUndoReopensCompletedOrder() {
        Board board = sample(new RollingCrateGoal(), "@R .C#");
        assertTrue(board.move(Direction.RIGHT));
        assertTrue(board.isComplete());
        assertFalse(board.move(Direction.RIGHT));
        assertTrue(board.undo());
        assertFalse(board.isComplete());
        assertEquals(new Position(0, 0), board.player());
        assertInstanceOf(RollingCrate.class, board.crateAt(new Position(1, 0)));
        assertInstanceOf(CardboardCrate.class, board.crateAt(new Position(4, 0)));
    }

    @ParameterizedTest
    @CsvSource({"@C#", "@R#", "@CR", "@RC", "@C", "@R", "@#C"})
    void blockedPushOrWalkDoesNotCountAsMove(String map) {
        Board board = sample(new AllCratesGoal(), map);
        List<Position> before = board.crates().stream().map(Crate::position).toList();
        assertFalse(board.move(Direction.RIGHT));
        assertEquals(before, board.crates().stream().map(Crate::position).toList());
        assertEquals(new Position(0, 0), board.player());
        assertEquals(0, board.steps());
    }

    @Test
    void outsideGridIsBlocked() {
        Board board = sample(new AllCratesGoal(), "@ C.");
        assertFalse(board.move(Direction.UP));
        assertFalse(board.move(Direction.LEFT));
        assertFalse(board.isTarget(new Position(-1, 0)));
    }

    @Test
    void allCratesGoalNeedsBothParcels() {
        Board board = sample(new AllCratesGoal(), "@R .C#");
        assertTrue(board.move(Direction.RIGHT));
        assertFalse(board.isComplete());
    }

    @Test
    void briefcaseMovesTwoCellsAndUndoReversesTheWholePush() {
        Board board = sample(new AllCratesGoal(), "@B .");
        assertTrue(board.move(Direction.RIGHT));
        assertInstanceOf(Briefcase.class, board.crateAt(new Position(3, 0)));
        assertEquals(1, board.steps());
        assertTrue(board.isComplete());

        assertTrue(board.undo());
        assertEquals(new Position(0, 0), board.player());
        assertInstanceOf(Briefcase.class, board.crateAt(new Position(1, 0)));
        assertEquals(0, board.steps());
        assertFalse(board.isComplete());
    }

    @ParameterizedTest
    @CsvSource({"@B#  .", "@BC  .", "@B # .", "@B C .", "'@B '"})
    void briefcaseStaysPutWhenEitherCellIsBlocked(String map) {
        Board board = sample(new AllCratesGoal(), map);
        assertFalse(board.move(Direction.RIGHT));
        assertEquals(new Position(0, 0), board.player());
        assertInstanceOf(Briefcase.class, board.crateAt(new Position(1, 0)));
        assertEquals(0, board.steps());
    }

    @Test
    void fruitCrateMovesSidewaysOnly() {
        Board horizontal = sample(new AllCratesGoal(), "@F .");
        assertTrue(horizontal.move(Direction.RIGHT));
        assertInstanceOf(FruitCrate.class, horizontal.crateAt(new Position(2, 0)));

        Board vertical = sample(new AllCratesGoal(), "@  ", "F .", "   ");
        assertFalse(vertical.move(Direction.DOWN));
        assertEquals(0, vertical.steps());
    }

    @Test
    void sparePartsCrateMovesUpAndDownOnly() {
        Board horizontal = sample(new AllCratesGoal(), "@T .");
        assertFalse(horizontal.move(Direction.RIGHT));
        assertEquals(0, horizontal.steps());

        Board vertical = sample(new AllCratesGoal(), "@ ", "T ", ". ");
        assertTrue(vertical.move(Direction.DOWN));
        assertInstanceOf(SparePartsCrate.class, vertical.crateAt(new Position(0, 2)));
        assertTrue(vertical.isComplete());
    }

    @ParameterizedTest
    @CsvSource({"@H  ., 3", "@H #., 2"})
    void cargoSlidesUpToTwoCells(String map, int stopX) {
        Board board = sample(new AllCratesGoal(), map);
        assertTrue(board.move(Direction.RIGHT));
        assertInstanceOf(CargoCrate.class, board.crateAt(new Position(stopX, 0)));
        assertEquals(1, board.steps());
    }

    @Test
    void sealedCrateStaysOnThePadUntilUndo() {
        Board board = sample(new AllCratesGoal(), "@M. C.");
        assertTrue(board.move(Direction.RIGHT));
        assertTrue(board.isTarget(new Position(2, 0)));
        assertFalse(board.isComplete());
        assertFalse(board.move(Direction.RIGHT));
        assertTrue(board.undo());
        assertInstanceOf(SealedCrate.class, board.crateAt(new Position(1, 0)));
        assertTrue(board.move(Direction.RIGHT));
    }

    @ParameterizedTest
    @CsvSource({"@Cr, false", "@Rc, false", "@Cc, true", "@Rr, true"})
    void typedPadOnlyAcceptsTheMatchingCrate(String map, boolean delivered) {
        Board board = sample(new AllCratesGoal(), map);
        assertTrue(board.move(Direction.RIGHT));
        Position pad = new Position(2, 0);
        Crate crate = board.crateAt(pad);
        assertNotNull(crate);
        assertTrue(board.isTarget(pad));
        assertEquals(delivered, board.isDelivered(crate));
        assertEquals(delivered, board.isComplete());
    }

    @Test
    void cardboardGoalOnlyNeedsTheCardboardCrate() {
        Board board = sample(new CardboardCrateGoal(), "@Cc R");
        assertTrue(board.move(Direction.RIGHT));
        assertTrue(board.isComplete());
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/campaign-solutions.csv", numLinesToSkip = 1)
    void eachPublishedLevelIsSolvableAndFullyReversible(int levelNumber, String route) {
        Board board = new Board(Level.CAMPAIGN.get(levelNumber - 1));
        Position start = board.player();
        List<Position> parcels = board.crates().stream().map(Crate::position).toList();
        for (char key : route.toCharArray()) {
            Direction direction = switch (key) {
                case 'U' -> Direction.UP;
                case 'D' -> Direction.DOWN;
                case 'R' -> Direction.RIGHT;
                case 'L' -> Direction.LEFT;
                default -> throw new IllegalArgumentException("Unknown move " + key);
            };
            assertFalse(board.isComplete());
            assertTrue(board.move(direction));
        }
        assertTrue(board.isComplete());
        assertEquals(route.length(), board.steps());
        for (int step = 0; step < route.length(); step++) assertTrue(board.undo());
        assertFalse(board.isComplete());
        assertEquals(start, board.player());
        assertEquals(parcels, board.crates().stream().map(Crate::position).toList());
    }
}
