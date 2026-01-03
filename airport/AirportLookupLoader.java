package airport;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class AirportLookupLoader {
    private AirportLookupLoader(){}

    private static final String[] EXPECTED_HEADERS = new String[]{
        "name", "iso_country", "municipality", "icao_code", "iata_code", "coordinates"};

    public static AirportLookup load(Path csvPath) throws IOException, AirportLookupMalformedException{
        String csv = Files.readString(csvPath, StandardCharsets.UTF_8);
        csv = csv.replace('\r','\n');
        String[] lines = csv.split ("\n", -1);
        if (lines.length == 0 || lines[0].trim().isEmpty()){
            throw new AirportLookupMalformedException();
        }
        String headerLine =lines[0];
        String[] headerCols = CsvUtil.splitCsvLine(headerLine);
        validateHeader(headerCols);
        AirportLookup lookup = new AirportLookup();
        for(int i=1;i<lines.length;i++){
            String line =lines[i];
            if(line.isEmpty()){
                continue;
            }
            String[] cols = CsvUtil.splitCsvLine(line);
            if (cols.length != EXPECTED_HEADERS.length){
                throw new AirportLookupMalformedException();
            }
            for(String cell:cols){
                if(cell==null || cell.trim().isEmpty()){
                    throw new AirportLookupMalformedException();
                }
            }
            String name = cols[0].trim();
            String municipality = cols[2].trim();
            String icao = cols[3].trim();
            String iata = cols[4].trim();

            lookup.putIcao(icao, new AirportRecord(name,municipality));
            lookup.putIata(iata, new AirportRecord(name,municipality));
        }
        return lookup;
    }

    private static void validateHeader(String[] headerCols) throws AirportLookupMalformedException{
        if(headerCols.length != EXPECTED_HEADERS.length){
            throw new AirportLookupMalformedException();
        }
        for(int i = 0; i<EXPECTED_HEADERS.length;i++){
            String expected = EXPECTED_HEADERS[i];
            String actual = headerCols[i];
            if(actual == null || actual.trim().isEmpty()){
                throw new AirportLookupMalformedException();
            }
            if(!expected.equals(actual.trim())){
                throw new AirportLookupMalformedException();
            }
        }
    }

    public static class AirportLookupMalformedException extends Exception{}
   
}
