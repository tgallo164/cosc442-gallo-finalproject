package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SynthTest {

    @Test
    void convertsMidiNotesAndDurationsToAudioUnits() {
        assertEquals(440.0, Synth.frequency(69), 0.0001);
        assertEquals(22050, Synth.samples(1.0));
        assertEquals(0, Synth.samples(0));
        assertEquals(22050f, Synth.FORMAT.getSampleRate());
    }

    @Test
    void eachOscillatorAddsSamplesAndRestOrEmptyToneAddsNothing() {
        float[] mixed = new float[128];
        for (Synth.Wave wave : new Synth.Wave[] {
                Synth.Wave.SQUARE, Synth.Wave.PULSE, Synth.Wave.TRIANGLE, Synth.Wave.NOISE
        }) {
            float[] tone = new float[mixed.length];
            Synth.tone(tone, 0, tone.length, 440, 880, wave, 0.5, 0.25);
            assertNotEquals(0.0, Arrays.stream(toDouble(tone)).map(Math::abs).sum(), 0.0001, wave.name());
            for (int i = 0; i < mixed.length; i++) {
                mixed[i] += tone[i];
            }
        }

        float[] before = mixed.clone();
        Synth.tone(mixed, 0, mixed.length, 440, 440, Synth.Wave.REST, 1, 0);
        Synth.tone(mixed, 0, 0, 440, 440, Synth.Wave.SQUARE, 1, 0);
        assertArrayEquals(before, mixed);

        float[] tail = new float[4];
        Synth.tone(tail, 2, 8, 440, 440, Synth.Wave.SQUARE, 0.5, 0.2);
        assertEquals(0f, tail[0]);
        assertEquals(0f, tail[1]);
        assertEquals(0f, tail[2]);
        assertNotEquals(0.0, tail[3], 0.0001);
    }

    @Test
    void pcmIsLittleEndianAndClipsSamplesToSignedRange() {
        byte[] pcm = Synth.toPcm(new float[] {0.5f, -0.5f, 2f, -2f}, 1);
        ByteBuffer samples = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);

        assertEquals(8, pcm.length);
        assertEquals(16000, samples.getShort());
        assertEquals(-16000, samples.getShort());
        assertEquals(32000, samples.getShort());
        assertEquals(-32000, samples.getShort());
    }

    private static double[] toDouble(float[] values) {
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i];
        }
        return result;
    }
}
