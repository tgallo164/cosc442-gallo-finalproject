package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import javafx.scene.canvas.Canvas;
import org.junit.jupiter.api.Test;

class SymbolLegendTest {

    @Test
    void drawsSymbolsAtNarrowAndWideWindowSizes() {
        var graphics = new Canvas(1000, 800).getGraphicsContext2D();

        assertDoesNotThrow(() -> SymbolLegend.draw(graphics, 700, 500));
        assertDoesNotThrow(() -> SymbolLegend.draw(graphics, 1000, 800));
    }
}
