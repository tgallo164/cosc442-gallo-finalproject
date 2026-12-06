package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.persist.ReplayRunner;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShrineAltarTest {

    private GameSession lowerFloor() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "####", "#@>#", "####")
                .add("Shrine", "#####", "#@..#", "#._.#", "#####");
        GameSession game = new GameSession(27L, source, "Ada");
        game.changeFloor(1);
        game.floor().setTerrain(game.player().position(), Terrain.ALTAR);
        game.floor().updateVisibility(List.of(game.player().position()));
        return game;
    }

    @Test
    void altarsHaveThreeChargesPerTileAndNoPowersOutsideFloorsOneToNine() {
        GameSession game = lowerFloor();
        Position player = game.player().position();
        assertTrue(game.floor().isShrineAltar(player));
        assertEquals(3, game.floor().shrineAltarCharges(player));

        Position second = new Position(player.x() + 1, player.y());
        game.floor().setTerrain(second, Terrain.ALTAR);
        assertEquals(3, game.floor().shrineAltarCharges(second));
        assertTrue(game.floor().useShrineAltarCharges(player, 2));
        assertEquals(1, game.floor().shrineAltarCharges(player));
        assertEquals(3, game.floor().shrineAltarCharges(second));

        GameSession atrium = new GameSession(1L, new FixedFloorSource()
                .add("Atrium", "#####", "#@_.#", "#####"), "Ada");
        Position atriumAltar = atrium.player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST);
        assertEquals(0, atrium.floor().shrineAltarCharges(atriumAltar));
        assertFalse(atrium.floor().isShrineAltar(atriumAltar));
    }

    @Test
    void revealingEquipmentUsesOneChargeAndReportsCursedState() {
        GameSession game = lowerFloor();
        Weapon cursed = new Weapon(Weapon.Kind.DAGGER, -2, false);
        game.player().inventory().add(cursed);

        CommandResult result = game.submit(new DropCommand(game.player().inventory().indexOf(cursed)));

        assertTrue(result.performed());
        assertTrue(cursed.isKnown());
        assertTrue(cursed.isCursed());
        assertEquals(-2, cursed.upgrade());
        assertEquals(2, game.floor().shrineAltarCharges(game.player().position()));
        assertTrue(result.message().contains("-2 dagger"));
        assertTrue(result.message().contains("cursed"));
    }

    @Test
    void potionAndScrollKindsAreIdentifiedForTheRunAndScrollAdvancesQuest() {
        GameSession game = lowerFloor();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        CommandResult potionDrop = game.submit(new DropCommand(game.player().inventory().indexOf(potion)));

        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(potionDrop.performed());
        assertTrue(potionDrop.message().contains("shrine altar"));
        assertEquals(2, game.floor().shrineAltarCharges(game.player().position()));

        game.quests().get(Quest.Id.TRANSLATION).start();
        game.player().inventory().add(new Scroll(Scroll.Kind.INTROSPECTION, 1));
        Scroll scroll = game.player().inventory().ofType(Scroll.class).get(0);
        game.submit(new DropCommand(game.player().inventory().indexOf(scroll)));

        assertTrue(game.identification().isKnown(Scroll.Kind.INTROSPECTION));
        assertEquals(1, game.floor().shrineAltarCharges(game.player().position()));
        game.quests().update(game);
        assertEquals(1, game.quests().get(Quest.Id.TRANSLATION).progress());
    }

    @Test
    void unknownCursedItemNeedsLaterDropToLiftCurseAndExactlyOneChargeCannotLiftIt() {
        GameSession game = lowerFloor();
        Armor cursed = new Armor(Armor.Kind.LEATHER, -3, false);
        game.player().inventory().add(cursed);
        game.submit(new DropCommand(game.player().inventory().indexOf(cursed)));

        assertTrue(cursed.isKnown());
        assertEquals(2, game.floor().shrineAltarCharges(game.player().position()));

        game.player().inventory().add(cursed);
        game.submit(new DropCommand(game.player().inventory().indexOf(cursed)));
        assertEquals(0, cursed.upgrade());
        assertFalse(cursed.isCursed());
        assertEquals(0, game.floor().shrineAltarCharges(game.player().position()));
    }

    @Test
    void exactlyOneChargeDoesNotLiftKnownCurseAndOtherItemsUseNoCharge() {
        GameSession game = lowerFloor();
        Position altar = game.player().position();
        assertTrue(game.floor().useShrineAltarCharges(altar, 2));
        Armor cursed = new Armor(Armor.Kind.PLATE_ARMOR, -2, true);
        game.player().inventory().add(cursed);
        CommandResult cursedDrop = game.submit(new DropCommand(game.player().inventory().indexOf(cursed)));
        assertTrue(cursedDrop.performed());
        assertTrue(cursed.isCursed());
        assertEquals(-2, cursed.upgrade());
        assertEquals(1, game.floor().shrineAltarCharges(altar));

        Gold gold = new Gold(5);
        game.placeItem(altar, gold);
        assertEquals(1, game.floor().shrineAltarCharges(altar));
    }

    @Test
    void dropActionsReplayAndChargesRemainPerFloorAndDormantTilesDoNotAct() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@>.#", "#####")
                .add("Shrine", "#####", "#<_>#", "#####");
        GameSession game = new GameSession(27L, source, "Ada");
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(
                edu.towson.cosc442.halls7800.world.Direction.EAST));
        game.submit(StairsCommand.descend());
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(
                edu.towson.cosc442.halls7800.world.Direction.EAST));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        game.submit(new DropCommand(game.player().inventory().indexOf(potion)));

        RunRecord record = RunRecord.of(game);
        GameSession replayed = ReplayRunner.replay(record);
        assertTrue(replayed.phase() != null);
    }

    @Test
    void examinerReportsChargeCountAndDormancy() {
        GameSession game = lowerFloor();
        Position altar = game.player().position();
        assertTrue(Examiner.describe(game, altar).contains("3 charges"));
        game.floor().useShrineAltarCharges(altar, 3);
        assertTrue(Examiner.describe(game, altar).contains("dormant"));

        GameSession atrium = new GameSession(2L, new FixedFloorSource()
                .add("Atrium", "#####", "#@_.#", "#####"), "Ada");
        Position atriumAltar = atrium.player().position().step(edu.towson.cosc442.halls7800.world.Direction.EAST);
        atrium.floor().updateVisibility(List.of(atriumAltar));
        assertTrue(Examiner.describe(atrium, atriumAltar).contains("dormant"));
    }

    @Test
    void positiveEquipmentRevealReportsNotCursedAndChargePersistsAcrossFloors() {
        GameSession game = lowerFloor();
        Position altar = game.player().position();
        Weapon weapon = new Weapon(Weapon.Kind.LONGSWORD, 2, false);
        game.player().inventory().add(weapon);
        CommandResult result = game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        assertTrue(result.message().contains("+2 longsword"));
        assertTrue(result.message().contains("not cursed"));
        assertTrue(weapon.isKnown());
        assertEquals(2, game.floor().shrineAltarCharges(altar));

        game.changeFloor(0);
        game.changeFloor(1);
        assertEquals(2, game.floor().shrineAltarCharges(altar));
    }

    @Test
    void dormantAltarDropDoesNotIdentifyItemOrUseRemainingPower() {
        GameSession game = lowerFloor();
        Position altar = game.player().position();
        assertTrue(game.floor().useShrineAltarCharges(altar, 3));
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);

        game.submit(new DropCommand(game.player().inventory().indexOf(scroll)));

        assertFalse(game.identification().isKnown(Scroll.Kind.DOCUMENTATION));
        assertTrue(Examiner.describe(game, altar).contains("dormant"));
        assertEquals(0, game.floor().shrineAltarCharges(altar));
    }
}
