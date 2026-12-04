package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {

    @Test
    void publishesToSubscribersAndSupportsUnsubscription() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;
        GameEvent event = new GameEvent(GameEvent.Type.TURN_ENDED, null, new Position(1, 2), 3);

        assertEquals(0, bus.listenerCount());
        bus.subscribe(listener);
        assertEquals(1, bus.listenerCount());
        bus.publish(event);
        assertEquals(List.of(event), received);
        assertTrue(bus.unsubscribe(listener));
        assertFalse(bus.unsubscribe(listener));
        bus.publish(event);
        assertEquals(1, received.size());
        assertThrows(NullPointerException.class, () -> bus.subscribe(null));
    }

    @Test
    void subscriptionChangesDuringDispatchApplyToTheNextEvent() {
        EventBus bus = new EventBus();
        List<GameEvent> secondListenerEvents = new ArrayList<>();
        GameEventListener second = secondListenerEvents::add;
        bus.subscribe(event -> {
            if (bus.listenerCount() == 1) {
                bus.subscribe(second);
            }
        });
        GameEvent event = new GameEvent(GameEvent.Type.TURN_ENDED, null, null, 0);

        bus.publish(event);
        assertTrue(secondListenerEvents.isEmpty());
        bus.publish(event);
        assertEquals(List.of(event), secondListenerEvents);
    }
}
