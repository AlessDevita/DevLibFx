package fr.alessdevita.devlibfx;

import fr.alessdevita.devlibfx.utils.DevLogger;
import javafx.scene.image.Image;

public class DevLibFX {

    private static String programName;
    private static String resourcePath;
    public static final DevLogger LOGGER = new DevLogger("DevLibFX");
    public static String setResponsiveBackground(String url) {
        return "-fx-background-image: url('"+url+"');"
                +"-fx-backgound-repeat: skretch;"+"-fx-backgound-position: center center;"
                +"-fx-background-size: cover;";
    }
    public static Image loadImage(String image) {
        return new Image(DevLibFX.class.getResourceAsStream(getResourcePath() + "/" + image));
    }

    public static void setProgramName(String programName) { DevLibFX.programName = programName; }

    public static String getProgramName() {
        if (programName == null)
            return "";
        return programName;
    }
    public static void setResourcePath(String resourcePath) {
        DevLibFX.resourcePath = resourcePath.endsWith("/") ? resourcePath.substring(0, resourcePath.length() - 1) : resourcePath;
    }
    public static String getResourcePath() {return resourcePath;}

}
