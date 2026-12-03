package ec.edu.espe.eurotoldo.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class FrmReports extends JFrame {
    public FrmReports() {
        super("Reportes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        UiTheme.prepare(this, "Reportes", 850, 560);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.PAGE);
        root.add(UiTheme.header("Reportes del sistema"), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(UiTheme.PAGE);
        JPanel filters = new JPanel(new GridLayout(2, 4, 10, 5));
        filters.setBackground(java.awt.Color.WHITE);
        filters.add(new JLabel("Tipo de reporte"));
        filters.add(new JLabel("Fecha inicial"));
        filters.add(new JLabel("Fecha final"));
        filters.add(new JLabel(""));
        filters.add(new JComboBox<>(new String[]{"Eventos", "Equipos", "Clientes"}));
        filters.add(new JTextField());
        filters.add(new JTextField());
        filters.add(UiTheme.button("Generar reporte", true));
        center.add(filters, BorderLayout.NORTH);
        JTable table = UiTheme.table("ID", "Nombre", "Ubicación", "Fecha inicial", "Fecha final");
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(UiTheme.PAGE);
        buttons.add(UiTheme.button("Limpiar", false));
        buttons.add(UiTheme.button("Exportar CSV", false));
        buttons.add(UiTheme.button("Cerrar", false));
        center.add(buttons, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);
        add(root);
    }
}
