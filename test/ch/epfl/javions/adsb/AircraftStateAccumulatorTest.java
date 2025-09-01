package ch.epfl.javions.adsb;


import ch.epfl.javions.ByteString;
import ch.epfl.javions.aircraft.IcaoAddress;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;


class AircraftStateAccumulatorTest {
    String expectedResult = """
            position : (5.620176717638969°, 45.71530147455633°)\r
            position : (5.621292097494006°, 45.715926848351955°)\r
            indicatif : CallSign[string=RYR7JD]\r
            position : (5.62225341796875°, 45.71644593961537°)\r
            position : (5.623420681804419°, 45.71704415604472°)\r
            position : (5.624397089704871°, 45.71759032085538°)\r
            position : (5.625617997720838°, 45.71820789948106°)\r
            position : (5.626741759479046°, 45.718826316297054°)\r
            position : (5.627952609211206°, 45.71946484968066°)\r
            position : (5.629119873046875°, 45.72007002308965°)\r
            position : (5.630081193521619°, 45.7205820735544°)\r
            position : (5.631163045763969°, 45.72120669297874°)\r
            indicatif : CallSign[string=RYR7JD]\r
            position : (5.633909627795219°, 45.722671514377°)\r
            position : (5.634819064289331°, 45.72314249351621°)\r
            """;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(System.out);
        System.setErr(System.err);
    }

    @Test
    void AircraftStateAccumulatorTestSout() {

        String f = "resources/samples_20230304_1442.bin";
        IcaoAddress expectedAddress = new IcaoAddress("4D2228");

        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            AircraftStateAccumulator<AircraftState> a = new AircraftStateAccumulator<>(new AircraftState());

            while ((m = d.nextMessage()) != null) {
                if (!m.icaoAddress().equals(expectedAddress)) continue;

                Message pm = MessageParser.parse(m);
                if (pm != null) {
                    a.update(pm);
                }
            }
            assertEquals(expectedResult, outContent.toString());

        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    void AircraftStateAccumulatorTestSout2() {
        String expectedResult = """
                position : (6.540847811847925°, 46.569555290043354°)\r
                indicatif : CallSign[string=TAP931]\r
                position : (6.539075877517462°, 46.568801840767264°)\r
                position : (6.536590559408069°, 46.56773968599737°)\r
                position : (6.534461975097656°, 46.566855227574706°)\r
                position : (6.5324439480900764°, 46.5660094935447°)\r
                position : (6.530501190572977°, 46.565185552462935°)\r
                position : (6.526012849062681°, 46.563308676704764°)\r
                position : (6.521725505590439°, 46.56152341514826°)\r
                position : (6.519493069499731°, 46.56057064421475°)\r
                indicatif : CallSign[string=TAP931]\r
                position : (6.517158541828394°, 46.55959306284785°)\r
                position : (6.515235900878906°, 46.558755123987794°)\r
                position : (6.5132178738713264°, 46.55790712684393°)\r
                position : (6.511390702798963°, 46.55717236921191°)\r
                position : (6.509056091308594°, 46.55614818446338°)\r
                position : (6.506786774843931°, 46.555206310003996°)\r
                position : (6.5004730224609375°, 46.55256366357207°)\r
                position : (6.49827579036355°, 46.55167920514941°)\r
                position : (6.496147122234106°, 46.55074814334512°)\r
                position : (6.49365677498281°, 46.549713145941496°)\r
                position : (6.486877407878637°, 46.54688433744013°)\r
                position : (6.484954850748181°, 46.546046398580074°)\r
                position : (6.482737502083182°, 46.545089688152075°)\r
                position : (6.480526775121689°, 46.54417421668768°)\r
                indicatif : CallSign[string=TAP931]\r
                position : (6.471839938312769°, 46.54050663113594°)\r
                position : (6.45865629427135°, 46.53501346707344°)\r
                position : (6.45245804451406°, 46.5324096288532°)\r
                position : (6.448371699079871°, 46.53071598149836°)\r
                position : (6.443962063640356°, 46.52886861003935°)\r
                position : (6.418159296736121°, 46.518081687390804°)\r
                position : (6.416015625°, 46.517211897298694°)\r
                position : (6.411689724773169°, 46.51536846533418°)\r
                indicatif : CallSign[string=TAP931]\r
                """;

        try (BufferedReader br = new BufferedReader(new FileReader("resources/rawmessage2.txt"))) {
            String line;
            int fakeTimeStamp = 0;
            AircraftStateAccumulator<AircraftState> a = new AircraftStateAccumulator<>(new AircraftState());
            IcaoAddress expectedAddress = new IcaoAddress("49530B");
            while ((line = br.readLine()) != null) {
                ByteString byteString = ByteString.ofHexadecimalString(line);
                if (byteString.size() == 14 && byteString.byteAt(0) == 0x8D) {
                    RawMessage rawMessage = new RawMessage(fakeTimeStamp * 100L, byteString);
                    if (!rawMessage.icaoAddress().equals(expectedAddress)) continue;
                    fakeTimeStamp++;
                    Message pm = MessageParser.parse(rawMessage);
                    if (pm != null) {
                        a.update(pm);
                    }
                }
            }
            assertEquals(expectedResult, outContent.toString());

        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

}