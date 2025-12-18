package pl.borkowski.jb.code;

import java.util.ArrayList;
import java.util.List;

import jdk.incubator.vector.*;

public class ReadCharPosition {

    public static List<Integer> loopBased(String text, byte ascii){
        var positions = new ArrayList<Integer>();
        var array = text.getBytes();
        for (int index=0; index<array.length; index++){
           var character = array[index];
           if(character == ascii){
               positions.add(index+1);
           }
        }
        return positions;
    }

    public static List<Integer> indexOfBased(String text, byte ascii){
        var positions = new ArrayList<Integer>();
        var offset = 0;
        while (true){
            var found = text.indexOf(ascii, offset);
            if(found < 0){
                break;
            }
            positions.add(found+1);
            offset = found +1;
        }
        return positions;
    }


    public static List<Integer> vectorBased(String text, byte ascii){

        var positions = new ArrayList<Integer>();
        var bytes = text.getBytes();
        var species = ByteVector.SPECIES_PREFERRED;

        int i = 0;
        // Process full vectors
        for (; i < species.loopBound(bytes.length); i += species.length()) {
            var vec = ByteVector.fromArray(species, bytes, i);
            var mask = vec.eq(ascii);

            // Check each lane in the mask
            for (int lane = 0; lane < species.length(); lane++) {
                if (mask.laneIsSet(lane)) {
                    positions.add(i + lane + 1); // +1 for 1-based indexing
                }
            }
        }

        // Handle remaining bytes
        for (; i < bytes.length; i++) {
            if (bytes[i] == ascii) {
                positions.add(i + 1);
            }
        }

        return positions;
    }


}
