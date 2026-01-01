package text;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class DateTimeTokens {

    private DateTimeTokens(){}

    private static final DateTimeFormatter FRIENDLY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private static final DateTimeFormatter FRIENDLY_TIME_24 = DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.ENGLISH);

    private static final DateTimeFormatter FRIENDLY_TIME_12 = DateTimeFormatter.ofPattern("hh:mma", java.util.Locale.ENGLISH);

    public static String replaceDateTimeTokens(String text){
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

    private static String formatOffset(OffsetDateTime odt){
        String id = odt.getOffset().getId();
        if ("Z".equals(id)){
            return "+00:00";
        }
        return id;
    }
    
}
