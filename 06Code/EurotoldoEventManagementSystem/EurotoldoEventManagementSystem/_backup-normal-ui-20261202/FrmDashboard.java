package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class FrmDashboard extends JFrame {
    public FrmDashboard() {
        super("Eurotoldo - Resumen general");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setLocationRelativeTo(null);
        buildInterface();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout());
        JPanel side = new JPanel();
        side.setBackground(UiTheme.SIDE);
        side.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("EUROTOLDO");
        brand.setForeground(UiTheme.NAVY);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        side.add(brand);
        side.add(javax.swing.Box.createVerticalStrut(28));
        JLabel modules = new JLabel("Módulos");
        modules.setForeground(UiTheme.MUTED);
        side.add(modules);
        side.add(javax.swing.Box.createVerticalStrut(10));
        for (String name : new String[]{"Inicio", "Eventos", "Equipos", "Clientes", "Reportes"}) {
            JButton button = new JButton(name);
            button.setAlignmentX(CENTER_ALIGNMENT);
            button.setMaximumSize(new java.awt.Dimension(140, 34));
            side.add(button);
            side.add(javax.swing.Box.createVerticalStrut(10));
        }
        side.add(javax.swing.Box.createVerticalGlue());
        side.add(new JLabel("Sistema de gestión"));
        side.add(new JLabel("Versión 1.0.0"));
        root.add(side, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(UiTheme.PAGE);
        main.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel title = new JLabel("Resumen general");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.NAVY);
        top.add(title, BorderLayout.WEST);
        top.add(new JLabel("Administrador"), BorderLayout.EAST);
        main.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(UiTheme.PAGE);
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setBackground(UiTheme.PAGE);
        cards.add(card("Eventos registrados", "13"));
        cards.add(card("Tipos de equipo", "12"));
        cards.add(card("Unidades disponibles", "515"));
        content.add(cards, BorderLayout.NORTH);
        JPanel events = new JPanel(new BorderLayout(0, 8));
        events.setBackground(UiTheme.PAGE);
        JLabel eventsTitle = new JLabel("Próximos eventos");
        eventsTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        eventsTitle.setForeground(UiTheme.TEXT);
        events.add(eventsTitle, BorderLayout.NORTH);
        JTable table = UiTheme.table("Nombre", "Ubicación", "Fecha", "Estado");
        events.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(events, BorderLayout.CENTER);
        main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        add(root);
    }

    private JPanel card(String label, String value) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel name = new JLabel(label);
        name.setForeground(UiTheme.MUTED);
        JLabel number = new JLabel(value);
        number.setForeground(UiTheme.NAVY);
        number.setFont(new Font("Segoe UI", Font.BOLD, 26));
        card.add(name, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);
        return card;
    }
}
