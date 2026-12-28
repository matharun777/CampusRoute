package campusroute;

import campusroute.ui.MainWindow;
import campusroute.ui.Theme;

import java.io.File;
import javax.swing.SwingUtilities;

/** Starts the program. A map file can be given as the first argument. */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");    // smooth text on Linux
        File file = new File(args.length > 0 ? args[0] : "data/sample_campus.txt");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            MainWindow window = new MainWindow();
            window.setVisible(true);
            window.openMap(file);
        });
    }
}
