package text;

public final class WhitespaceUtil {

    private WhitespaceUtil(){}

    public static String normalizeLineBreaks(String input){
        if(input==null){
            return null;
        }
        String s = input.replace("\r\n", "\n");
        return s.replace('\r', '\n')
                    .replace('\f', '\n')
                    .replace('\u000B', '\n'); // \v is not escape in Java, thats why unicode
    }
    
    public static String limitConsecutiveBlankLines(String input){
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

}
