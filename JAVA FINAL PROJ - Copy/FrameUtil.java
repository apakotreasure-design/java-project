import javax.swing.*;
import java.awt.*;

public class FrameUtil {
    private static Image icon = new ImageIcon("logo.png").getImage();

    public static void setFrameIcon(JFrame frame) {
        frame.setIconImage(icon);
    }
}
