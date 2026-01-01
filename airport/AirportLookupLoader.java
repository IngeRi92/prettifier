package airport;

import java.io.IOException;
import java.nio.file.Path;

public final class AirportLookupLoader {
    private AirportLookupLoader(){}

    public static AirportLookup load(Path csvPath) throws IOException, AirportLookupMalformedException{
        return new AirportLookup();
    }

    public static class AirportLookupMalformedException extends Exception{}
    
}
