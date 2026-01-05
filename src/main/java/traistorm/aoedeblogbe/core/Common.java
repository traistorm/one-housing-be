package traistorm.aoedeblogbe.core;

import java.io.File;

public class Common {
    public static void createDirectory(String path){
        File theDir = new File(path);
        if (!theDir.exists()) {
            try {
                theDir.mkdir();
            }
            catch (SecurityException se){
                se.printStackTrace();
            }
        }
    }
}
