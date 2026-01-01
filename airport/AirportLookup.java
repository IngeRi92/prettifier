package airport;

import java.util.HashMap;
import java.util.Map;

public class AirportLookup {
    private final Map<String, AirportRecord> byIata = new HashMap<>();
    private final Map<String, AirportRecord> byIcao = new HashMap<>();
    public void putIata(String code, AirportRecord record){
        byIata.put(code.toUpperCase(), record);
    }
    public void putIcao(String code, AirportRecord record){
        byIcao.put(code.toUpperCase(), record);
    }
    public AirportRecord getByIata(String code){
        return byIata.get(code.toUpperCase());
    }
    public AirportRecord getByIcao(String code){
        return byIcao.get(code.toUpperCase());
    }
      
    
}
