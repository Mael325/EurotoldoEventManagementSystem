package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FrmLogin extends JFrame {
    public FrmLogin() {
        super("Eurotoldo - Iniciar sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 430);
        setLocationRelativeTo(null);
        buildInterface();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(UiTheme.NAVY);
        JLabel logo = new JLabel("EUROTOLDO");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brand.add(logo);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 42, 7, 42);
        JLabel title = new JLabel("Iniciar sesión");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(UiTheme.NAVY);
        c.gridy = 0; form.add(title, c);
        c.gridy++;
        form.add(new JLabel("Usuario:"), c);
        c.gridy++;
        form.add(new JTextField(), c);
        c.gridy++;
        form.add(new JLabel("Contraseña:"), c);
        c.gridy++;
        form.add(new JPasswordField(), c);
        c.gridy++;
        JButton login = UiTheme.button("Ingresar", true);
        form.add(login, c);
        root.add(brand);
        root.add(form);
        add(root, BorderLayout.CENTER);
    }
}
