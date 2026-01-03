package airport;

public final class AirportReplacer {
    private AirportReplacer(){}
    
    public static String replaceAirportCodes(String text, AirportLookup lookup){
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
            if(text.startsWith("*##",i)&& i+7 <= text.length()){
                String codeRaw = text.substring(i+3,i+7);
                if(isAllLetters(codeRaw) && !nextCharIsLetter(text, i+7)){
                    AirportRecord rec = lookup.getByIcao(codeRaw);
                    if(rec != null && rec.city != null && !rec.city.isEmpty()){
                        out.append(rec.city);
                    }
                    else{
                        out.append("*##").append(codeRaw);
                    }
                    i+=7;
                    continue;
                }
            }
            if(text.startsWith("##",i)&& i+6 <=text.length()){
                String codeRaw = text.substring(i+2,i+6);
                if(isAllLetters(codeRaw)&&!nextCharIsLetter(text, i+6)){
                    AirportRecord rec = lookup.getByIcao(codeRaw);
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
            if (text.startsWith("*#",i)&&i+5<=text.length()){
                String codeRaw =text.substring(i+2,i+5);
                if(isAllLetters(codeRaw)&& !nextCharIsLetter(text, i+5)){
                    AirportRecord rec =lookup.getByIata(codeRaw);
                    if(rec !=null && rec.city !=null && !rec.city.isEmpty()){
                        out.append (rec.city);
                    }
                    else{
                        out.append("*#").append(codeRaw);
                    }
                    i+=5;
                    continue;
                }
            }
            if(text.charAt(i)=='#' && i+4 <= text.length()){
                String codeRaw = text.substring(i+1,i+4);
                if(isAllLetters(codeRaw) && !nextCharIsLetter(text, i+4)){
                    AirportRecord rec = lookup.getByIata(codeRaw);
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
