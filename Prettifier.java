import java.nio.file.Files;
import java.nio.file.Path;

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
        return 0; //placeholder,
    }

    private static void printUsage(){
        System.out.println("itinerary usage:");
        System.out.println("$ java Prettifier.java ./input.txt ./output.txt ./airport-lookup.csv");
    }
}