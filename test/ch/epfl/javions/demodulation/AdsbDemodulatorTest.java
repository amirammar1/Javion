package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * This class test the AdsbDemodulator
 *
 * @author Paul Tercier (347407)
 */
class AdsbDemodulatorTest {
    @Test
    void AdsbDemodulatorCount() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            int expectedNumberOfMessage = 384;
            AdsbDemodulator d = new AdsbDemodulator(stream);
            int count = 0;
            while ((d.nextMessage()) != null) {
                count++;

            }
            assertEquals(expectedNumberOfMessage, count);
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void AdsbDemodulatorDataChecker() {
        try (InputStream stream = new FileInputStream("resources/samples_20230304_1442.bin")) {
            String[] expectedData = new String[]{
                    "RawMessage[timeStampNs=8096200, bytes=8D4B17E5F8210002004BB8B1F1AC]",
                    "RawMessage[timeStampNs=75898000, bytes=8D49529958B302E6E15FA352306B]",
                    "RawMessage[timeStampNs=100775400, bytes=8D39D300990CE72C70089058AD77]",
                    "RawMessage[timeStampNs=116538700, bytes=8D4241A9601B32DA4367C4C3965E]",
                    "RawMessage[timeStampNs=129268900, bytes=8D4B1A00EA0DC89E8F7C0857D5F5]"};

            AdsbDemodulator d = new AdsbDemodulator(stream);
            for (int i = 0; i < 5; i++) {
                assertEquals(expectedData[i], Objects.requireNonNull(d.nextMessage()).toString());
            }
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }
}