package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for SamplesDecoder
 *
 * @author Paul Tercier (347407)
 */

class SamplesDecoderTest {

    @Test
    void streamIllegalArgumentException() {
        try (InputStream stream = new FileInputStream("test/ressources/samples.bin")) {
            assertThrows(IllegalArgumentException.class, () -> new SamplesDecoder(stream, 0));
        } catch (IOException e) {
            fail(e.getMessage());
        }
    }

    @Test
    void streamNullPointerException() {
        assertThrows(NullPointerException.class, () -> new SamplesDecoder(null, 10));
    }

    @Test
    void batchSizeIllegalArgumentException() {
    }

    @Test
    void readbatchMediumBatch() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 10;
        short[] expectedShort = new short[]{-3, 8, -9, -8, -5, -8, -12, -16, -23, -9};
        short[] shorts = new short[expectedBatchSize];

        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);

        //Visual aspect before readBatch
//        System.out.println("Before readBatch");
//
//        for (int i = 0; i < shorts.length; i++) {
//            System.out.printf("%02X ", shorts[i]);
//        }
//        System.out.println();

        int result = samplesDecoder.readBatch(shorts);


        //Visual aspect After readBatch
//        System.out.println("After readBatch");
//        for (int i = 0; i < shorts.length; i++) {
//            System.out.printf("%02X ", shorts[i]);
//        }
//        System.out.println();
//        System.out.println(Arrays.toString(shorts));


        assertEquals(expectedBatchSize, result);
        for (int i = 0; i < shorts.length; i++) {
            assertEquals(expectedShort[i], shorts[i]);
        }
    }

    @Test
    void readbatchSmallBatch() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 1;
        short[] expectedShort = new short[]{-3};


        short[] shorts = new short[expectedBatchSize];
        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);

        int result = samplesDecoder.readBatch(shorts);


        assertEquals(expectedBatchSize, result);
        for (int i = 0; i < shorts.length; i++) {
            assertEquals(expectedShort[i], shorts[i]);
        }
    }

    @Test
    void readbatchEnd() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 2402;
        short[] shorts = new short[expectedBatchSize];

        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);
        int result = samplesDecoder.readBatch(shorts);

        assertEquals(expectedBatchSize, result);
    }

    @Test
    void readbatchEndAndMore() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 3000;
        short[] shorts = new short[expectedBatchSize];

        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);
        int result = samplesDecoder.readBatch(shorts);
        assertEquals(2402, result);
    }

    @Test
    void readbatchBiggerShortThanSize() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 5;
        short[] shorts = new short[6];
        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);

        assertThrows(IllegalArgumentException.class, () -> samplesDecoder.readBatch(shorts));

    }

    @Test
    void readbatchSmallerShortThanSize() throws IOException {
        InputStream stream = new FileInputStream("test/ressources/samples.bin");
        int expectedBatchSize = 5;
        short[] shorts = new short[4];
        SamplesDecoder samplesDecoder = new SamplesDecoder(stream, expectedBatchSize);

        assertThrows(IllegalArgumentException.class, () -> samplesDecoder.readBatch(shorts));

    }
}