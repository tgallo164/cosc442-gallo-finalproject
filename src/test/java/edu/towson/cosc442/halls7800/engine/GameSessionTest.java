package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#######",
                        "#@.+.>#",
                        "#######")
                .add("Below",
                        "#####",
                        "#<..#",
                        "#####");
        game = new GameSession(1L, source, "Tester");
    }

    @Test
    void movingIntoOpenFloorTakesATurn() {
        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(new Position(2, 1), game.player().position());
        assertEquals(1, game.turn());
    }

    @Test
    void walkingIntoAClosedDoorOpensIt() {
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(new Position(3, 1)));
        assertEquals(new Position(2, 1), game.player().position());
    }

    @Test
    void sessionSupportsCompanionFloorAndGoldState() {
        assertTrue(game.recruitCompanion());
        assertTrue(game.companion() != null);
        assertFalse(game.recruitCompanion());

        Position goldPosition = new Position(2, 1);
        game.placeItem(goldPosition, new Gold(25));
        assertTrue(game.itemsAt(goldPosition).get(0) instanceof Gold);
        game.submit(new MoveCommand(Direction.EAST));
        assertEquals(25, game.player().gold());

        game.changeFloor(1);
        assertEquals(1, game.depth());
        assertTrue(game.visitedDepths().contains(1));
        assertTrue(game.deepestReached() >= 1);
    }

    @Test
    void sessionPublishesAndEndsRunsWithoutChangingBehavior() {
        game.setSightRadius(5);
        assertEquals(5, game.sightRadius());
        assertThrows(IllegalArgumentException.class, () -> game.setSightRadius(-1));

        game.setRng(RandomStream.EFFECTS, new SplitMixRng(123L));
        game.message("Test message");
        assertEquals("Test message", game.messages().lastText());
        game.signal(GameEvent.Type.TURN_ENDED, game.player().position());

        game.endGame(GamePhase.VICTORY, "Victory");
        assertEquals(GamePhase.VICTORY, game.phase());
        assertFalse(game.submit(new WaitCommand()).performed());
    }

    @Test
    void stunnedTurnAttemptsAreRecordedForReplay() {
        Position snarePosition = new Position(2, 1);
        game.contents().addTrap(snarePosition, new Trap(Trap.Type.SNARE, false));

        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertTrue(game.player().effects().has(EffectType.STUNNED));

        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertFalse(game.player().effects().has(EffectType.STUNNED));

        game.floor().setTerrain(new Position(3, 1), Terrain.FLOOR);
        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertEquals(new Position(3, 1), game.player().position());
        assertEquals(List.of("M:EAST", "M:EAST", "M:EAST"), game.recording());
    }
}
