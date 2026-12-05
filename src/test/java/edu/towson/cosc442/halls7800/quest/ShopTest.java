package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.item.Armor;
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

    @Test
    void fullPackDoesNotSpendGoldOrRemoveStock() {
        Shop shop = shop();
        Player player = new Player("Ada", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(4));
        Item armorItem = null;
        int armorIndex = -1;
        for (int i = 0; i < shop.stock().size(); i++) {
            if (shop.stock().get(i) instanceof Armor) {
                armorItem = shop.stock().get(i);
                armorIndex = i;
                break;
            }
        }

        for (int i = 0; i < player.inventory().capacity(); i++) {
            player.inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true));
        }
        int price = Shop.buyPrice(armorItem);
        player.addGold(price);

        String result = shop.buy(armorIndex, player, identification);

        assertTrue(result.contains("pack's full"));
        assertEquals(price, player.gold());
        assertTrue(shop.stock().contains(armorItem));
        assertTrue(player.inventory().isFull());
    }

    @Test
    void fullPackStillAllowsPurchaseWhenItemStacksWithExistingItem() {
        Shop shop = shop();
        Player player = new Player("Ada", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(5));
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        player.inventory().add(healing);
        for (int i = 1; i < player.inventory().capacity(); i++) {
            player.inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true));
        }
        Potion stockPotion = null;
        int stockIndex = -1;
        for (int i = 0; i < shop.stock().size(); i++) {
            if (shop.stock().get(i) instanceof Potion potion
                    && potion.kind() == Potion.Kind.HEALING) {
                stockPotion = potion;
                stockIndex = i;
                break;
            }
        }
        int price = Shop.buyPrice(stockPotion);
        player.addGold(price);

        String result = shop.buy(stockIndex, player, identification);

        assertTrue(result.contains("You buy"));
        assertEquals(0, player.gold());
        assertFalse(shop.stock().contains(stockPotion));
        assertEquals(2, healing.quantity());
    }

    private static Shop shop() {
        return new Shop(new ItemGenerator(), new SplitMixRng(1));
    }
}
