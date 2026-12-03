package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

public class ContactBookSplash extends JFrame {
    public ContactBookSplash() {
        super("Eurotoldo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        JLabel logo = new JLabel("EUROTOLDO", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(UiTheme.NAVY);
        add(logo, BorderLayout.CENTER);
        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setForeground(UiTheme.BLUE);
        add(progress, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new ContactBookSplash().setVisible(true));
    }
}
