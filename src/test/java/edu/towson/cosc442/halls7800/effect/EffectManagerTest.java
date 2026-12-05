package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class EffectManagerTest {

    @Test
    void repeatedPoisonIntensifies() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.POISONED, 2, 1);

        assertEquals(2, effects.magnitude(EffectType.POISONED));
        assertEquals(4, effects.remaining(EffectType.POISONED));
    }

    @Test
    void stackingRulesRefreshExtendIntensifyAndNone() {
        EffectManager refresh = new EffectManager();
        assertEquals(EffectManager.Outcome.APPLIED, refresh.apply(EffectType.HASTED, 3, 0));
        assertEquals(EffectManager.Outcome.STACKED, refresh.apply(EffectType.HASTED, 5, 0));
        assertEquals(8, refresh.remaining(EffectType.HASTED));

        EffectManager extend = new EffectManager();
        extend.apply(EffectType.POISONED, 2, 1);
        assertEquals(EffectManager.Outcome.STACKED, extend.apply(EffectType.POISONED, 3, 2));
        assertEquals(3, extend.remaining(EffectType.POISONED));
        assertEquals(3, extend.magnitude(EffectType.POISONED));

        EffectManager hasted = new EffectManager();
        hasted.apply(EffectType.HASTED, 3, 0);
        hasted.apply(EffectType.HASTED, 5, 0);
        assertEquals(8, hasted.remaining(EffectType.HASTED));

        EffectManager none = new EffectManager();
        none.apply(EffectType.STUNNED, 2, 0);
        assertEquals(EffectManager.Outcome.RESISTED, none.apply(EffectType.STUNNED, 4, 0));
    }

    @Test
    void opposingAndEnvironmentalEffectsResolve() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.HASTED, 5, 0);
        effects.apply(EffectType.SLOWED, 4, 0);
        assertFalse(effects.has(EffectType.HASTED));
        assertTrue(effects.has(EffectType.SLOWED));

        effects.apply(EffectType.HASTED, 5, 0);
        assertFalse(effects.has(EffectType.SLOWED));

        EffectManager burning = new EffectManager();
        burning.apply(EffectType.BURNING, 3, 2);
        assertEquals(EffectManager.Outcome.STACKED, burning.apply(EffectType.BURNING, 1, 1));
        burning.apply(EffectType.WET, 5, 0);
        assertFalse(burning.has(EffectType.BURNING));
    }

    @Test
    void tickDealsDamageRegeneratesAndExpires() {
        Player player = new Player("Ada", new Position(1, 1));
        EffectManager effects = player.effects();
        effects.apply(EffectType.POISONED, 2, 3);
        effects.apply(EffectType.REGENERATING, 1, 2);

        player.takeDamage(10);
        java.util.List<String> messages = effects.tick(player, Terrain.FLOOR);

        assertTrue(player.hp() < player.maxHp());
        assertFalse(messages.isEmpty());
        assertTrue(effects.has(EffectType.POISONED));
        assertFalse(effects.has(EffectType.REGENERATING));
    }

    @Test
    void modifiersAbsorbDamageAndHarmfulEffectsAreCurable() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.HASTED, 5, 0);
        assertEquals(50, effects.modifyActionCost(100));
        effects.apply(EffectType.SLOWED, 3, 0);
        assertEquals(200, effects.modifyActionCost(100));

        effects.apply(EffectType.BLINDED, 4, 0);
        assertEquals(-4, effects.accuracyModifier());
        effects.apply(EffectType.WEAKENED, 4, 0);
        assertEquals(67, effects.damagePercent());

        effects.apply(EffectType.SHIELDED, 5, 8);
        assertEquals(2, effects.absorb(10));
        assertFalse(effects.has(EffectType.SHIELDED));
        assertEquals(10, effects.absorb(10));
        assertTrue(effects.cureHarmful() > 0);
        effects.clear();
        assertEquals(0, effects.cureHarmful());
    }

    @Test
    void invalidDurationIsRejected() {
        EffectManager effects = new EffectManager();
        assertThrows(IllegalArgumentException.class, () -> effects.apply(EffectType.HASTED, 0, 0));
    }
}
