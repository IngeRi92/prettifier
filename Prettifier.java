import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;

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
        String outputText = processItinerary(inputText);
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

    private static String processItinerary(String input){
        String normalized = normalizeLineBreaks(input);
        String trimmedBlankLines = limitConsecutiveBlankLines(normalized);
        return trimmedBlankLines;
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
}