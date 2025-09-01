package ch.epfl.javions.adsb;

class aircraftStateAccumulatorTestWithData {
//    @Test
//    void AdsbDemodulatorRaw() {
//        try (BufferedReader br = new BufferedReader(new FileReader("Javions/resources/NotCommited/rawmessage1.txt"))) {
//            String line;
//            int fakeTimeStamp = 0;
//
//            while ((line = br.readLine()) != null) {
//                ByteString byteString = ByteString.ofHexadecimalString(line);
//                // process the line
//                if (byteString.size() == 14) {
//                    System.out.println(new RawMessage(fakeTimeStamp * 100L, byteString));
//                    fakeTimeStamp++;
//                }
//            }
//        } catch (IOException e) {
//            fail(e.getMessage());
//        }
//    }



//    @Test
//    void AircraftStateAccumulatorTestSout2() {
//        //4B1AF2
//        try (BufferedReader br = new BufferedReader(new FileReader("Javions/resources/NotCommited/rawmessage3.txt"))) {
//            String line;
//            int fakeTimeStamp = 0;
//            AircraftStateAccumulator<AircraftState> a = new AircraftStateAccumulator<>(new AircraftState());
//            IcaoAddress expectedAddress = new IcaoAddress("4CA719");
//            //  4B1AF2
//            while ((line = br.readLine()) != null) {
//                ByteString byteString = ByteString.ofHexadecimalString(line);
//                if (byteString.size() == 14 && byteString.byteAt(0) == 0x8D) {
//                    RawMessage rawMessage = new RawMessage(fakeTimeStamp * 100L, byteString);
////                    System.out.println("rawMessage.icaoAddress() = " + rawMessage.icaoAddress());
//                    if (!rawMessage.icaoAddress().equals(expectedAddress)) continue;
//                    fakeTimeStamp++;
//                    Message pm = MessageParser.parse(rawMessage);
//                    if (pm != null) {
//                        a.update(pm);
//                    }
//                }
//            }
//
//        } catch (Exception e) {
//            fail(e.getMessage());
//        }
//    }
}