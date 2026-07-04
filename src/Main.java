

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LibraryFrame frame = new LibraryFrame();
                frame.setVisible(true);
            }
        });
    }
}
