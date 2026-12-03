package ec.edu.espe.eurotoldo.view;

import javax.swing.SwingUtilities;

public final class EurotoldoApp {

    private EurotoldoApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ContactBookSplash().setVisible(true));
    }
}
