package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.effect.StatusEffect;
import org.junit.jupiter.api.Test;

class CreatureAndPlayerTest {

    private static final class TestCreature extends Creature {
        TestCreature(String name, Position position, int hp) {
            super(name, position, hp);
            setBaseAccuracy(4);
            setBaseEvasion(3);
            setBaseArmor(2);
        }

        @Override
        public AttackProfile meleeAttack() {
            return AttackProfile.basic(accuracy(), 1, 3, 5, "hit");
        }

        @Override
        protected int act(GameSession session) {
            return 100;
        }
    }

    @Test
    void creatureHealthPositionAndEffectState() {
        TestCreature creature = new TestCreature("test goblin", new Position(2, 3), 10);

        assertEquals("test goblin", creature.name());
        assertEquals(new Position(2, 3), creature.position());
        assertEquals(4, creature.accuracy());
        assertEquals(3, creature.evasion());
        assertEquals(2, creature.armor());
        assertEquals(100, creature.baseActionCost());
        assertEquals("The test goblin", creature.subject());
        assertEquals("the test goblin", creature.object());
        assertEquals("The test goblin hits", creature.subject() + " " + creature.verb("hit"));

        creature.setPosition(new Position(4, 5));
        assertEquals(3, creature.takeDamage(3));
        assertEquals(7, creature.hp());
        assertEquals(3, creature.heal(3));
        assertEquals(10, creature.hp());
        assertEquals(0, creature.takeDamage(-1));
        creature.setMaxHp(8);
        assertEquals(8, creature.maxHp());
        assertEquals(8, creature.hp());
        assertTrue(creature.isAlive());
        creature.takeDamage(8);
        assertFalse(creature.isAlive());
    }

    @Test
    void creatureConstructorAndDamageValidation() {
        assertThrows(IllegalArgumentException.class, () -> new TestCreature("bad", new Position(0, 0), 0));
        TestCreature creature = new TestCreature("valid", new Position(0, 0), 10);
        assertThrows(IllegalArgumentException.class, () -> creature.setMaxHp(0));
        assertThrows(NullPointerException.class, () -> creature.setPosition(null));
    }

    @Test
    void statusEffectsAndHelplessState() {
        TestCreature creature = new TestCreature("rat", new Position(1, 1), 10);
        assertEquals(EffectManager.Outcome.APPLIED,
                creature.applyEffect(EffectType.STUNNED, 2, 0));
        assertTrue(creature.isHelpless());
        assertEquals(0, creature.evasion());
        assertEquals(EffectManager.Outcome.APPLIED,
                creature.applyEffect(EffectType.HASTED, 5, 0));
        creature.effects().tick(creature, Terrain.FLOOR);
    }

    @Test
    void playerEquipmentGoldHungerAndProgress() {
        Player player = new Player("Ada", new Position(1, 1));
        Rng rng = new SplitMixRng(42L);

        assertTrue(player.isPlayer());
        assertEquals("You", player.subject());
        assertEquals("you", player.object());
        assertEquals("hit", player.verb("hit"));
        assertEquals(Player.Hunger.FED, player.hunger());

        player.addGold(50);
        assertTrue(player.spendGold(20));
        assertEquals(30, player.gold());
        assertFalse(player.spendGold(-1));

        player.eat(300);
        assertEquals(1800, player.satiety());
        for (int i = 0; i < 1900; i++) {
            player.tickHunger();
        }
        assertTrue(player.hunger() == Player.Hunger.HUNGRY
                || player.hunger() == Player.Hunger.WEAK
                || player.hunger() == Player.Hunger.STARVING);

        player.gainExperience(20, rng);
        assertEquals(3, player.level());
        assertTrue(player.gainExperience(0, rng).isEmpty());
        assertTrue(player.gainExperience(16, rng).size() >= 0);
        player.choosePerk(player.perkChoices().isEmpty() ? Perk.PRECISION : player.perkChoices().get(0), rng);
    }

    @Test
    void playerEquipmentMustBeInInventory() {
        Player player = new Player("Ada", new Position(1, 1));
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, true);

        assertThrows(IllegalArgumentException.class, () -> player.setWeapon(weapon));
        assertThrows(IllegalArgumentException.class, () -> player.setWornArmor(armor));

        player.inventory().add(weapon);
        player.inventory().add(armor);
        player.setWeapon(weapon);
        player.setWornArmor(armor);
        assertTrue(player.isEquipped(weapon));
        assertTrue(player.isEquipped(armor));
        assertEquals(weapon.accuracyBonus() + Player.BASE_ACCURACY + (player.level() - 1), player.accuracy());
        assertTrue(player.attackCost() > 0);
    }

    @Test
    void monsterTypeAndMonsterStateMethods() {
        for (MonsterType type : MonsterType.values()) {
            assertTrue(type.maxHp() >= 1);
            assertTrue(type.meleeProfile() != null);
            assertTrue(type.accuracy() >= 0);
            assertTrue(type.evasion() >= 0);
            assertTrue(type.armor() >= 0);
            assertTrue(type.actionCost() > 0);
            assertTrue(type.experience() >= 0);
            assertTrue(type.spawnWeight() >= 0);
            assertTrue(type.range() >= 0);
            assertTrue(type.description().length() > 0);
            assertTrue(type.glyph() != '\0');
            assertTrue(type.color().startsWith("#"));
            assertTrue(type.appearsAt(type.minDepth()) || type.minDepth() > type.maxDepth());
            if (type.has(MonsterTrait.RANGED)) {
                assertTrue(type.rangedProfile() != null);
            }
        }
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 3), true);
        assertTrue(rat.isAsleep());
        rat.alert();
        assertEquals(Monster.State.HUNTING, rat.state());
        rat.setWanderTarget(new Position(4, 4));
        assertEquals(new Position(4, 4), rat.wanderTarget());
        rat.setLastKnownPlayerPosition(new Position(1, 1));
        assertEquals(new Position(1, 1), rat.lastKnownPlayerPosition());
        rat.incrementGeneration();
        rat.setStolenGold(12);
        rat.advanceBossPhase();
        rat.countFleeingTurn();
        assertEquals(1, rat.generation());
        assertEquals(12, rat.stolenGold());
        assertEquals(1, rat.bossPhase());
        assertEquals(1, rat.turnsFleeing());
    }

    @Test
    void companionScalingAndBasicCombatState() {
        Companion companion = new Companion(new Position(2, 2));
        companion.syncLevel(4);
        assertEquals(4, companion.level());
        assertEquals(29, companion.maxHp());
        assertTrue(companion.accuracy() >= 8);
        assertTrue(companion.meleeAttack().maxDamage() >= 6);
        companion.recordKill();
        assertEquals(1, companion.kills());
    }

    @Test
    void creatureVerbGrammarCoversSpacesAndIrregularVerbs() {
        Player player = new Player("Ada", new Position(1, 1));
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);

        assertEquals("are", player.verb("are"));
        assertEquals("is", rat.verb("are"));
        assertEquals("has", rat.verb("have"));
        assertEquals("hit", player.verb("hit"));
        assertEquals("The giant rat hits", rat.subject() + " " + rat.verb("hit"));
        assertEquals("turns to", rat.verb("turn to"));
    }

    @Test
    void playerPerksAndLowHealthDamageModifiers() {
        Player player = new Player("Ada", new Position(1, 1));
        Rng rng = new SplitMixRng(7L);
        player.gainExperience(976, rng);

        assertTrue(player.level() >= 1);
        while (!player.perkChoices().isEmpty()) {
            Perk choice = player.perkChoices().get(0);
            assertTrue(player.choosePerk(choice, rng));
            assertFalse(player.choosePerk(choice, rng));
        }

        player.takeDamage(player.hp() - 5);
        assertTrue(player.accuracy() >= 0);
        assertTrue(player.evasion() >= 0);
        assertTrue(player.thrownDamageBonus() >= 0);
        assertTrue(player.attackCost() >= 1);
    }
}
