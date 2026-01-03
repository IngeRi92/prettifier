package airport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class AirportLookupLoader {
    private AirportLookupLoader() {}

    private static final String[] REQUIRED_HEADERS = new String[]{
            "name", "iso_country", "municipality", "icao_code", "iata_code", "coordinates"
    };

    public static AirportLookup load(Path csvPath) throws IOException, AirportLookupMalformedException {
        String csv = Files.readString(csvPath, StandardCharsets.UTF_8);
        csv = csv.replace('\r', '\n');
        String[] lines = csv.split("\n", -1);
        if (lines.length == 0 || lines[0].trim().isEmpty()) {
            throw new AirportLookupMalformedException();
        }

        String[] headerCols = CsvUtil.splitCsvLine(lines[0]);
        Map<String, Integer> idx = buildHeaderIndex(headerCols);
        AirportLookup lookup = new AirportLookup();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty()) continue;
            String[] cols = CsvUtil.splitCsvLine(line);
            if (cols.length != headerCols.length) {
                throw new AirportLookupMalformedException();
            }
            for (String cell : cols) {
                if (cell == null || cell.trim().isEmpty()) {
                    throw new AirportLookupMalformedException();
                }
            }
            String name = cols[idx.get("name")].trim();
            String municipality = cols[idx.get("municipality")].trim();
            String icao = cols[idx.get("icao_code")].trim();
            String iata = cols[idx.get("iata_code")].trim();
            lookup.putIcao(icao, new AirportRecord(name, municipality));
            lookup.putIata(iata, new AirportRecord(name, municipality));
        }
        return lookup;
    }

private static Map<String, Integer> buildHeaderIndex(String[] headerCols) throws AirportLookupMalformedException {
    if (headerCols == null || headerCols.length == 0) {
        throw new AirportLookupMalformedException();
    }
    Map<String, Integer> idx = new HashMap<>();
    for (int i = 0; i < headerCols.length; i++) {
        String h = headerCols[i];
        if (h == null || h.trim().isEmpty()) {
            throw new AirportLookupMalformedException();
        }
        idx.put(h.trim().toLowerCase(), i);
    }
    for (String req : REQUIRED_HEADERS) {
        if (!idx.containsKey(req)) {
            throw new AirportLookupMalformedException();
        }
    }
    return idx;
}

    public static class AirportLookupMalformedException extends Exception {}
}
