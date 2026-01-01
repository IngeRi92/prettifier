package airport;

public final class CsvUtil {
    private CsvUtil(){}
    
    public static String[] splitCSVLine(String line) {
        return line.split(",", -1);        
    }
    
}
