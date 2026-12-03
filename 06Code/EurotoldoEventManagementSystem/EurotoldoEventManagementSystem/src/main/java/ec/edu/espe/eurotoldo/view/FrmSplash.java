package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Splash screen for the Eurotoldo system.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class FrmSplash extends JFrame {

    private static final int LOAD_TIME_MILLISECONDS = 5000;
    private static final int TIMER_INTERVAL = 50;

    private static final Color NAVY_BLUE
            = new Color(11, 55, 103);

    private static final Color MAIN_BLUE
            = new Color(30, 87, 144);

    private static final Color LIGHT_BLUE
            = new Color(104, 201, 239);

    private static final Color BACKGROUND
            = new Color(234, 241, 248);

    private final JProgressBar progressBar;
    private final JLabel statusLabel;
    private final JButton continueButton;
    private final Timer loadingTimer;

    private int elapsedTime;
    private boolean loginOpened;

    public FrmSplash() {

        progressBar = new JProgressBar(0, 100);
        statusLabel = new JLabel(
                "Inicializando aplicación..."
        );
        continueButton = new JButton("Continuar");

        configureWindow();
        setContentPane(createMainPanel());

        loadingTimer = new Timer(
                TIMER_INTERVAL,
                this::updateProgress
        );

        loadingTimer.setInitialDelay(200);
        loadingTimer.start();
    }

    private void configureWindow() {

        setTitle("Eurotoldo");
        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setUndecorated(true);
        setResizable(false);
        setSize(720, 430);
        setLocationRelativeTo(null);
    }

    private JPanel createMainPanel() {

        JPanel mainPanel = new JPanel(
                new BorderLayout()
        );

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                NAVY_BLUE,
                                3
                        ),
                        new EmptyBorder(
                                30,
                                55,
                                25,
                                55
                        )
                )
        );

        mainPanel.add(
                createBrandPanel(),
                BorderLayout.CENTER
        );

        mainPanel.add(
                createLoadingPanel(),
                BorderLayout.SOUTH
        );

        return mainPanel;
    }

    private JPanel createBrandPanel() {

        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(BACKGROUND);

        brandPanel.setLayout(
                new BoxLayout(
                        brandPanel,
                        BoxLayout.Y_AXIS
                )
        );

        brandPanel.add(Box.createVerticalGlue());

        JLabel logoLabel = createLogoLabel();
        logoLabel.setAlignmentX(CENTER_ALIGNMENT);
        brandPanel.add(logoLabel);

        brandPanel.add(
                Box.createVerticalStrut(8)
        );

        JLabel titleLabel = new JLabel(
                "EUROTOLDO",
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        30
                )
        );

        titleLabel.setForeground(NAVY_BLUE);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        brandPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel(
                "Sistema de Gestión de Eventos",
                SwingConstants.CENTER
        );

        subtitleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        17
                )
        );

        subtitleLabel.setForeground(MAIN_BLUE);
        subtitleLabel.setAlignmentX(
                CENTER_ALIGNMENT
        );

        brandPanel.add(
                Box.createVerticalStrut(5)
        );

        brandPanel.add(subtitleLabel);
        brandPanel.add(Box.createVerticalGlue());

        return brandPanel;
    }

    private JLabel createLogoLabel() {

        URL logoUrl = getClass().getResource(
                "/ec/edu/espe/eurotoldo/view/"
                + "eurotoldo-panel-transparente-pequeno.png"
        );

        if (logoUrl == null) {

            JLabel textLogo = new JLabel(
                    "Gestión de eventos",
                    SwingConstants.CENTER
            );

            textLogo.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            20
                    )
            );

            textLogo.setForeground(MAIN_BLUE);
            return textLogo;
        }

        Image image = new ImageIcon(
                logoUrl
        ).getImage();

        Image scaledImage = image.getScaledInstance(
                230,
                120,
                Image.SCALE_SMOOTH
        );

        return new JLabel(
                new ImageIcon(scaledImage)
        );
    }

    private JPanel createLoadingPanel() {

        JPanel loadingPanel = new JPanel();
        loadingPanel.setBackground(BACKGROUND);

        loadingPanel.setLayout(
                new BoxLayout(
                        loadingPanel,
                        BoxLayout.Y_AXIS
                )
        );

        statusLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13
                )
        );

        statusLabel.setForeground(MAIN_BLUE);
        statusLabel.setAlignmentX(
                LEFT_ALIGNMENT
        );

        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(LIGHT_BLUE);
        progressBar.setBackground(Color.WHITE);

        progressBar.setPreferredSize(
                new Dimension(610, 24)
        );

        progressBar.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        24
                )
        );

        continueButton.setBackground(MAIN_BLUE);
        continueButton.setForeground(Color.WHITE);

        continueButton.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        continueButton.setFocusPainted(false);

        continueButton.setPreferredSize(
                new Dimension(150, 38)
        );

        continueButton.addActionListener(
                event -> openLogin()
        );

        JPanel footerPanel = new JPanel(
                new BorderLayout()
        );

        footerPanel.setBackground(BACKGROUND);

        JLabel versionLabel = new JLabel(
                "Versión 0.9.2"
        );

        versionLabel.setForeground(
                new Color(90, 105, 120)
        );

        footerPanel.add(
                versionLabel,
                BorderLayout.WEST
        );

        footerPanel.add(
                continueButton,
                BorderLayout.EAST
        );

        loadingPanel.add(statusLabel);

        loadingPanel.add(
                Box.createVerticalStrut(7)
        );

        loadingPanel.add(progressBar);

        loadingPanel.add(
                Box.createVerticalStrut(15)
        );

        loadingPanel.add(footerPanel);

        return loadingPanel;
    }

    private void updateProgress(
            ActionEvent event) {

        elapsedTime += TIMER_INTERVAL;

        int progress = Math.min(
                100,
                elapsedTime * 100
                / LOAD_TIME_MILLISECONDS
        );

        progressBar.setValue(progress);

        if (progress < 25) {

            statusLabel.setText(
                    "Inicializando aplicación..."
            );

        } else if (progress < 55) {

            statusLabel.setText(
                    "Preparando módulos..."
            );

        } else if (progress < 85) {

            statusLabel.setText(
                    "Preparando servicios..."
            );

        } else if (progress < 100) {

            statusLabel.setText(
                    "Finalizando..."
            );

        } else {

            statusLabel.setText(
                    "Sistema listo."
            );

            openLogin();
        }
    }

    private void openLogin() {

        if (loginOpened) {
            return;
        }

        loginOpened = true;
        loadingTimer.stop();
        dispose();

        SwingUtilities.invokeLater(() -> {

            FrmLogin login = new FrmLogin();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FrmSplash splash = new FrmSplash();
            splash.setVisible(true);
        });
    }
}
