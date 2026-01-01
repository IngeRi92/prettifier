package io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class FileIO {

    private FileIO(){}

    public static String readFileToString(Path path) throws IOException{
        return Files.readString(path, StandardCharsets.UTF_8);
    } 

    public static void writeStringAtomically(Path outputPath, String content) throws IOException{
        Path parent = outputPath.toAbsolutePath().getParent();
        if(parent == null){
            parent = Path.of(".").toAbsolutePath().normalize();
        }
        Path tempFile = Files.createTempFile(parent, "prettifier-", ".tmp");
        Files.writeString(tempFile,content,StandardCharsets.UTF_8); 
        Files.move(tempFile,outputPath,StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } 
    
}
