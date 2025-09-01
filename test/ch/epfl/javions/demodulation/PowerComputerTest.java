package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

class PowerComputerTest {

    @Test
    void readBatch() throws IOException {
//        int[] got = new int[8];
        int[] got1 = new int[160];
//        int[] expected = new int[]{73, 292, 65, 745, 98, 4226, 12244, 25722};
//        int[] expected1 = new int[]{36818, 23825, 10730, 1657, 1285, 1280, 394, 521};
        try (InputStream inputStream = new FileInputStream("test/ressources/samples.bin")) {
            //PowerComputer powerComputer = new PowerComputer(inputStream, 8);
            //powerComputer.readBatch(got);
            PowerComputer powerComputer1 = new PowerComputer(inputStream, 160);
            //powerComputer1.readBatch(got1);
            /*for (int i = 0; i < 160; i++) {
                System.out.println(got1[i]);
            }*/
//            System.out.println(powerComputer1.readBatch(got1));
            //assertTrue(Arrays.equals(expected, got));
        }
    }
}