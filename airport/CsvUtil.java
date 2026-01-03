package airport;

import java.util.ArrayList;
import java.util.List;

public final class CsvUtil {
    private CsvUtil(){}
    
    public static String[] splitCsvLine(String line) {
        List<String> cells = new ArrayList<>();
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
        return cells.toArray(new String[0]); // Kui VSCode annab siin hoiatuse, siis see tuleneb java versiooni pärast. See on Java 8+ standardne ja loetav viis toArray kasutamiseks.
    }
}
