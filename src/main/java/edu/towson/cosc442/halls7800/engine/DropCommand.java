package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;

/**
 * Drops a whole stack from the pack onto the floor. Equipped items are unequipped first, unless
 * they are cursed.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record DropCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "R:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (player.isEquipped(item)) {
            if (item instanceof EquippableItem e && e.isCursed()) {
                return CommandResult.rejected("The cursed " + session.describe(item).replaceFirst("^an? ", "")
                        + " won't come off!");
            }
            if (item == player.weapon()) {
                player.setWeapon(null);
            } else {
                player.setWornArmor(null);
            }
        }
        String altarMessage = shrineDrop(session, item);
        String description = session.describe(item);
        player.inventory().remove(item, item.quantity());
        session.placeItem(player.position(), item);
        String message = "You drop " + description + ".";
        if (!altarMessage.isEmpty()) {
            message = altarMessage + " " + message;
        }
        return CommandResult.acted(player.actionCost(), message);
    }

    private static String shrineDrop(GameSession session, Item item) {
        if (session.floor().terrainAt(session.player().position()) !=
                edu.towson.cosc442.halls7800.world.Terrain.ALTAR) {
            return "";
        }
        edu.towson.cosc442.halls7800.world.Position p = session.player().position();
        if (!session.floor().isShrineAltar(p)) {
            return "";
        }

        int charges = session.floor().shrineAltarCharges(p);
        if (charges == 0) {
            return "";
        }

        if (item instanceof EquippableItem e) {
            if (!e.isKnown()) {
                if (session.floor().useShrineAltarCharges(p, 1)) {
                    session.identification().identify(item);
                    String curse = e.isCursed() ? "It is cursed." : "It is not cursed.";
                    return "The shrine altar reveals " + session.describe(item) + ". " + curse;
                }
            } else if (e.isCursed() && charges >= 2) {
                if (session.floor().useShrineAltarCharges(p, 2)) {
                    e.removeCurse();
                    return "The shrine altar lifts the curse and raises the item to +0.";
                }
            }
            return "";
        }

        if (item instanceof Potion potion && !session.identification().isKnown(potion.kind())) {
            if (session.floor().useShrineAltarCharges(p, 1)) {
                session.identification().identify(item);
                return "The shrine altar reveals that it is " + session.describe(item) + ".";
            }
        }
        if (item instanceof Scroll scroll && !session.identification().isKnown(scroll.kind())) {
            if (session.floor().useShrineAltarCharges(p, 1)) {
                session.identification().identify(item);
                return "The shrine altar reveals that it is " + session.describe(item) + ".";
            }
        }
        return "";
    }
}
