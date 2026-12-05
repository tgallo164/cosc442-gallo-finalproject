package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CommandCoverageTest {

    private GameSession room() {
        return new GameSession(11L, new FixedFloorSource().add("Room",
                "########",
                "#@.....#",
                "#..+...#",
                "#......#",
                "########"), "Tester");
    }

    @Test
    void moveOpenDoorWaitAndBoundsBehavior() {
        GameSession game = room();

        assertFalse(game.submit(new MoveCommand(Direction.NORTH)).performed());
        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertTrue(game.submit(new MoveCommand(Direction.WEST)).performed());
        assertEquals(new Position(1, 1), game.player().position());
        assertTrue(game.submit(new WaitCommand()).performed());
        assertTrue(game.turn() >= 1);
    }

    @Test
    void dropAndSearchCommandsUpdateWorldAndMessages() {
        GameSession game = room();
        Food food = new Food(Food.Kind.ENERGY_BAR, 1);
        game.player().inventory().add(food);
        Food packFood = null;
        for (Food candidate : game.player().inventory().ofType(Food.class)) {
            if (candidate.kind() == Food.Kind.ENERGY_BAR) {
                packFood = candidate;
                break;
            }
        }

        CommandResult dropped = game.submit(new DropCommand(game.player().inventory().indexOf(packFood)));

        assertTrue(dropped.performed());
        assertFalse(game.player().inventory().contains(food));
        assertTrue(game.itemsAt(game.player().position()).contains(packFood));
        assertTrue(game.submit(new SearchCommand()).performed());
    }

    @Test
    void throwCommandRejectsMissingAndNonMissileItems() {
        GameSession game = room();
        assertFalse(game.submit(new ThrowCommand(99)).performed());

        Food food = new Food(Food.Kind.MYSTERY_MEAT, 1);
        game.player().inventory().add(food);
        assertFalse(game.submit(new ThrowCommand(game.player().inventory().indexOf(food))).performed());
    }

    @Test
    void wandKindsZapAVisibleMonster() {
        for (Wand.Kind kind : Wand.Kind.values()) {
            GameSession game = room();
            Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);
            game.addMonster(rat);
            Wand wand = new Wand(kind, 3);
            game.player().inventory().add(wand);

            CommandResult result = game.submit(new UseItemCommand(game.player().inventory().indexOf(wand)));

            assertTrue(result.performed(), kind + " should zap");
            assertTrue(wand.charges() < 3);
        }
    }

    @Test
    void monsterAttackAndMessageCommandsUseReasonableState() {
        GameSession game = room();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);
        game.addMonster(rat);

        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));

        assertTrue(game.monsters().contains(rat) || !rat.isAlive());
        assertEquals(game.floor(), game.currentFloor());
    }
}
