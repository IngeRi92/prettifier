import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Prettifier {

    public static void main(String[] args) {
        int exitCode = run(args);
        if(exitCode !=0){
            System.exit(exitCode);
        }
    }

    static int run(String[] args){
        if(args == null || args.length == 0){
            printUsage();
            return 1;
        }
        if (args.length == 1 && "-h".equals(args[0])){
            printUsage();
            return 0;
        }
        if(args.length !=3){
            printUsage();
            return 1;
        }
        Path inputPath = Path.of(args[0]);
        Path outputPath = Path.of(args[1]);
        Path airportLookupPath = Path.of(args[2]);
        if(!Files.exists(inputPath)){
            System.out.println("Input not found");
            return 1;
        }
        if(!Files.exists(airportLookupPath)){
            System.out.println("Airport lookup not found");
            return 1;
        }
        
        final String inputText;
        try {
            inputText = readFileToString(inputPath);
        } catch (IOException e) {
            System.out.println("Error reading input");
            return 1;
        }
        AirportLookup lookup;
        try {
            lookup = loadAirportLookup(airportLookupPath);
        } catch (AirportLookupMalformedException e) {
            System.out.println("Airport lookup malformed");
            return 1;
        } catch(IOException e){
            System.out.println("Airport lookup malformes");
            return 1;
        }
        
        String outputText = processItinerary(inputText, lookup);
        try {
            writeStringAtomically(outputPath, outputText);
        } catch (IOException e) {
            System.out.println("Error writing output");
            return 1;
        }
        return 0;
    }

    private static String readFileToString(Path path) throws IOException{
        return Files.readString(path, StandardCharsets.UTF_8);
    } 

    private static void writeStringAtomically(Path outputPath, String content) throws IOException{
        Path parent = outputPath.toAbsolutePath().getParent();
        if(parent == null){
            parent = Path.of(".").toAbsolutePath().normalize();
        }
        Path tempFile = Files.createTempFile(parent, "prettifier-", ".tmp");
        Files.writeString(tempFile,content,StandardCharsets.UTF_8); 
        Files.move(tempFile,outputPath,StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } 

    private static String processItinerary(String input, AirportLookup lookup){
        String normalized = normalizeLineBreaks(input);
        String trimmedBlankLines = limitConsecutiveBlankLines(normalized);
        String withAirports = replaceAirportCodes(trimmedBlankLines, lookup);
        String withDateTokensHandeled = replaceDateTimeTokens(withAirports);
        return withDateTokensHandeled;
    }

    private static String replaceAirportCodes(String text, AirportLookup lookup){
        if(text == null || text.isEmpty()){
            return text;
        }
        if(lookup == null){
            return text;
        }
        String afterIcao = replaceIcaoCodes(text,lookup);
        return replaceIataCodes(afterIcao, lookup);
    }

    private static String replaceIcaoCodes(String text, AirportLookup lookup){
        StringBuilder out = new StringBuilder(text.length());
        for(int i = 0;i<text.length(); ){
            if(text.startsWith("##",i)&& i+6 <=text.length()){
                String codeRaw = text.substring(i+2,i+6);
                String code = codeRaw.toUpperCase();
                if(isAllLetters(codeRaw)&&!nextCharIsLetter(text, i+6)){
                    AirportRecord rec = lookup.getByIcao(code);
                    if(rec != null && rec.airportName !=null && !rec.airportName.isEmpty()){
                        out.append(rec.airportName);
                    }
                    else{
                        out.append("##").append(codeRaw);
                    }
                    i+=6;
                    continue;
                }
            }
            out.append(text.charAt(i));
            i++;
        }
        return out.toString();
    }

    private static String replaceIataCodes(String text, AirportLookup lookup){
        StringBuilder out = new StringBuilder(text.length());
        for(int i= 0; i<text.length(); ){
            if(i+1<text.length() && text.charAt(i)=='#' && text.charAt(i+1)=='#'){
                out.append("##");
                i+=2;
                continue;
            }

            if(text.charAt(i)=='#' && i+4 <= text.length()){
                String codeRaw = text.substring(i+1,i+4);
                String code = codeRaw.toUpperCase();
                if(isAllLetters(codeRaw) && !nextCharIsLetter(text, i+4)){
                    AirportRecord rec = lookup.getByIata(code);
                    if(rec !=null && rec.airportName != null && !rec.airportName.isEmpty()){
                        out.append(rec.airportName);
                    }
                    else{
                        out.append("#").append(codeRaw);
                    }
                    i += 4;
                    continue;
                }
            }
            out.append(text.charAt(i));
            i++;
        }
        return out.toString();
    }

    private static String replaceDateTimeTokens(String text){
        if(text == null || text.isEmpty()){
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        for(int i=0;i<text.length();){
            if(text.startsWith("D(",i)){
                int close = text.indexOf(')', i+2);
                if (close !=-1){
                    String inner = text.substring(i+2,close);
                    String replacement = tryParseDateToken(inner);
                    if(replacement !=null){
                        out.append(replacement);
                    }
                    else{
                        out.append(text, i, close+1);
                    }
                    i=close+1;
                    continue;
                }
            }
            if(text.startsWith("T12(", i)){
                int close = text.indexOf(')',i+4);
                if(close != -1){
                    String inner = text.substring(i+4, close);
                    String replacement = tryParseTimeToken(inner, "T12");
                    if(replacement !=null){
                        out.append(replacement);
                    }
                    else{
                        out.append(text, i,close+1);
                    }
                    i = close+1;
                    continue;
                }
            }
            if (text.startsWith("T24(",i)){
                int close = text.indexOf(')', i+4);
                if(close != -1){
                    String inner = text.substring(i+4,close);
                    String replacement = tryParseTimeToken(inner, "T24");
                    if(replacement !=null){
                        out.append(replacement);
                    }
                    else{
                        out.append(text,i,close+1);
                    }
                    i=close+1;
                    continue;
                }
            }
            out.append(text.charAt(i));
            i++;
        }
        return out.toString();
    }

    private static String tryParseDateToken(String inner){
        try{
            OffsetDateTime odt = OffsetDateTime.parse(inner);
            return odt.toLocalDate().format(FRIENDLY_DATE);
        }catch(DateTimeParseException e){
            return null;
        }
    }

    private static String tryParseTimeToken(String inner, String kind){
        try {
            OffsetDateTime odt = OffsetDateTime.parse(inner);
            if("T24".equals(kind)){
                String time = odt.toLocalTime().format(FRIENDLY_TIME_24);
                String offset = formatOffset(odt);
                return time + " (" + offset + ")";
            }
            if("T12".equals(kind)){
                String time = odt.toLocalTime().format(FRIENDLY_TIME_12);
                String offset = formatOffset(odt);
                return time + " (" + offset + ")";
            }
            return null;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String normalizeLineBreaks(String input){
        if(input==null){
            return null;
        }
        return input.replace('\r', '\n')
                    .replace('\f', '\n')
                    .replace('\u000B', '\n'); // \v is not escape in Java, thats why unicode
    }

    private static String limitConsecutiveBlankLines(String input){
        if (input == null){
            return null;
        }
        StringBuilder out = new StringBuilder(input.length());
        int consecutiveNewlines = 0;
        for(int i=0;i<input.length();i++){
            char c = input.charAt(i);
            if(c=='\n'){
                consecutiveNewlines++;
                if(consecutiveNewlines <=2){
                    out.append(c);
                }
            }
            else{
                consecutiveNewlines = 0;
                out.append(c);
            }
        }
        return out.toString();
    }

    private static void printUsage(){
        System.out.println("itinerary usage:");
        System.out.println("$ java Prettifier.java ./input.txt ./output.txt ./airport-lookup.csv");
    }

    private static final String[] EXPECTED_HEADERS = new String[]{
        "name", "iso_country", "municipality", "icao_code", "iata_code", "coordinates"
    };

    private static final DateTimeFormatter FRIENDLY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private static final DateTimeFormatter FRIENDLY_TIME_24 = DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.ENGLISH);

    private static final DateTimeFormatter FRIENDLY_TIME_12 = DateTimeFormatter.ofPattern("hh:mma", java.util.Locale.ENGLISH);

    private static String formatOffset(OffsetDateTime odt){
        String id = odt.getOffset().getId();
        if ("Z".equals(id)){
            return "+00:00";
        }
        return id;
    }

    private static AirportLookup loadAirportLookup(Path csvPath) throws IOException, AirportLookupMalformedException{
        String csv = readFileToString(csvPath);
        csv = normalizeLineBreaks(csv);
        String[] lines = csv.split ("\n", -1);
        if (lines.length == 0){
            throw new AirportLookupMalformedException();
        }
        String headerLine =lines[0];
        String[] headerCols = splitCsvLine(headerLine);
        validateHeader(headerCols);
        AirportLookup lookup = new AirportLookup();
        for(int i=1;i<lines.length;i++){
            String line =lines[i];
            if(line.isEmpty()){
                continue;
            }
            String[] cols = splitCsvLine(line);
            if (cols.length != EXPECTED_HEADERS.length){
                throw new AirportLookupMalformedException();
            }
            for(String cell:cols){
                if(cell==null || cell.trim().isEmpty()){
                    throw new AirportLookupMalformedException();
                }
            }
            String name = cols[0].trim();
            String isoCountry = cols[1].trim();
            String municipality = cols[2].trim();
            String icao = cols[3].trim();
            String iata = cols[4].trim();
            String coordinates = cols[5].trim();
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

    private static String[] splitCsvLine(String line){
        java.util.List<String> cells = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for(int i = 0;i<line.length();i++){
            char ch =line.charAt(i);
            if(ch=='"'){
                if (inQuotes && i+1<line.length() && line.charAt(i+1) =='"'){
                    current.append('"');
                    i++;
                }else{
                    inQuotes =!inQuotes;
                }
            }else if (ch ==',' && !inQuotes){
                cells.add(current.toString());
                current.setLength(0);
            }else{
                current.append(ch);
            }
        }
        cells.add(current.toString());
        return cells.toArray(new String[0]);
    }

    private static class AirportLookupMalformedException extends Exception{
    }

    private static class AirportLookup{
        private final java.util.Map<String, AirportRecord> byIata = new java.util.HashMap<>();
        private final java.util.Map<String, AirportRecord> byIcao = new java.util.HashMap<>();
        void putIata(String code, AirportRecord record){
            byIata.put(code.toUpperCase(), record);
        }
        void putIcao(String code, AirportRecord record){
            byIcao.put(code.toUpperCase(), record);
        }
        AirportRecord getByIata(String code){
            return byIata.get(code.toUpperCase());
        }
        AirportRecord getByIcao(String code){
            return byIcao.get(code.toUpperCase());
        }
    }

    private static class AirportRecord{
        final String airportName;
        final String city;
        AirportRecord(String airportName, String city){
            this.airportName = airportName;
            this.city = city;
        }
    }

    private static boolean isAllLetters(String s){
        for(int i = 0; i<s.length();i++){
            if(!Character.isLetter(s.charAt(i))){
                return false;
            }
        }
        return true;
    }

    private static boolean nextCharIsLetter(String text, int indexAfterCode){
        if(indexAfterCode >=text.length()){
            return false;
        }
        return Character.isLetter(text.charAt(indexAfterCode));
    }

}