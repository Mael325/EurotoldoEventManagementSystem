package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class FrmEvents extends JFrame {
    public FrmEvents() {
        super("Gestión de eventos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        UiTheme.prepare(this, "Gestión de eventos", 780, 470);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.PAGE);
        root.add(UiTheme.header("Gestión de eventos"), BorderLayout.NORTH);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        search.setBackground(UiTheme.PAGE);
        search.add(new JLabel("Buscar evento:"));
        search.add(new JTextField(22));
        search.add(UiTheme.button("Buscar", true));
        search.add(UiTheme.button("Nuevo evento", true));
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(UiTheme.PAGE);
        content.add(search, BorderLayout.NORTH);
        JTable table = UiTheme.table("ID", "Nombre", "Ubicación", "Fecha inicial", "Fecha final", "Estado");
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UiTheme.PAGE);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(UiTheme.PAGE);
        buttons.add(UiTheme.button("Editar", false));
        buttons.add(UiTheme.button("Eliminar", false));
        buttons.add(UiTheme.button("Cerrar", false));
        tablePanel.add(buttons, BorderLayout.SOUTH);
        content.add(tablePanel, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        add(root);
    }
}
