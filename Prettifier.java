import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

import io.FileIO;
import text.DateTimeTokens;
import text.WhitespaceUtil;
import airport.AirportLookup;
import airport.AirportLookupLoader;
import airport.AirportReplacer;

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
            inputText = FileIO.readFileToString(inputPath);
        } catch (IOException e) {
            System.out.println("Error reading input");
            return 1;
        }
        final AirportLookup lookup;
        try {
            lookup = AirportLookupLoader.load(airportLookupPath);
        } catch (AirportLookupLoader.AirportLookupMalformedException e) {
            System.out.println("Airport lookup malformed");
            return 1;
        } catch(IOException e){
            System.out.println("Airport lookup malformed");
            return 1;
        }
        
        String outputText = processItinerary(inputText, lookup);
        try {
            FileIO.writeStringAtomically(outputPath, outputText);
        } catch (IOException e) {
            System.out.println("Error writing output");
            return 1;
        }
        return 0;
    }

    private static String processItinerary(String input, AirportLookup lookup){
        String normalized = WhitespaceUtil.normalizeLineBreaks(input);
        String trimmedBlankLines = WhitespaceUtil.limitConsecutiveBlankLines(normalized);
        String withAirports = AirportReplacer.replaceAirportCodes(trimmedBlankLines, lookup);
        String withDateTokensHandeled = DateTimeTokens.replaceDateTimeTokens(withAirports);
        return withDateTokensHandeled;
    }

    private static void printUsage(){
        System.out.println("itinerary usage:");
        System.out.println("$ java Prettifier.java ./input.txt ./output.txt ./airport-lookup.csv");
    }

}