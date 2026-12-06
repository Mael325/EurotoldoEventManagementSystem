package ec.edu.espe.eurotoldo.view;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class EurotoldoApp {

    private EurotoldoApp() {
    }

    public static void main(String[] args) {

        configureLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            
            ec.edu.espe.eurotoldo.view.theme.EurotoldoTheme.install();
            FrmSplash splash = new FrmSplash();
            splash.setVisible(true);
        });
    }

    private static void configureLookAndFeel() {

        try {

            for (UIManager.LookAndFeelInfo info
                    : UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {

                    UIManager.setLookAndFeel(
                            info.getClassName()
                    );

                    break;
                }
            }

        } catch (Exception exception) {

            System.err.println(
                    "No se pudo configurar "
                    + "la apariencia visual."
            );
        }
    }
}
