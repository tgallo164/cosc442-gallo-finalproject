package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void purchaseChecksStockAndFundsThenIdentifiesPurchasedItem() {
        Shop shop = shop();
        Player player = new Player("Ada", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(2));
        Potion item = (Potion) shop.stock().get(0);
        int price = Shop.buyPrice(item);

        assertTrue(shop.stock().size() > 0);
        assertTrue(Shop.sellPrice(item) > 0);
        assertTrue(shop.buy(-1, player, identification).contains("Don't have"));
        assertTrue(shop.buy(0, player, identification).contains("purse is heavier"));
        player.addGold(price);
        assertTrue(shop.buy(0, player, identification).contains("You buy"));
        assertTrue(identification.isKnown(Potion.Kind.HEALING));
        assertTrue(player.inventory().items().contains(item));
        assertEquals(0, player.gold());
        assertFalse(shop.stock().contains(item));
    }

    @Test
    void rejectsUnsellableOrUnequippedItemsAndDescribesStock() {
        Shop shop = shop();
        Player player = new Player("Ada", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(3));
        Potion potion = new Potion(Potion.Kind.HASTE, 2);

        assertTrue(shop.sell(potion, player, identification).contains("don't seem to have"));
        player.inventory().add(potion);
        int before = player.gold();
        assertTrue(shop.sell(potion, player, identification).contains("You sell"));
        assertTrue(player.gold() > before);
        assertFalse(player.inventory().contains(potion));

        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        player.inventory().add(diploma);
        assertEquals(0, Shop.sellPrice(diploma));
        assertTrue(shop.sell(diploma, player, identification).contains("couldn't put a price"));

        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);
        assertTrue(shop.sell(weapon, player, identification).contains("Take it off"));
        assertTrue(Shop.label(new Potion(Potion.Kind.HEALING, 1)).contains("potion of"));
        assertTrue(Shop.label(new Scroll(Scroll.Kind.INTROSPECTION, 1)).contains("scroll of"));
        assertTrue(Shop.label(weapon).contains("dagger"));
    }

    private static Shop shop() {
        return new Shop(new ItemGenerator(), new SplitMixRng(1));
    }
}
