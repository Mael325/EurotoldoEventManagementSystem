package ec.edu.espe.eurotoldo.view;

import ec.edu.espe.eurotoldo.controller.CategoryController;
import ec.edu.espe.eurotoldo.controller.EquipmentController;
import ec.edu.espe.eurotoldo.model.*;
import ec.edu.espe.eurotoldo.view.theme.AppColors;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

final class EquipmentCatalogPanel extends JPanel {
    private enum Type {
        GENERAL("Equipo general"), TENT("Carpa", "Medida", "Capacidad", "Material"),
        CHAIR("Silla", "Material", "Color"), TABLE("Mesa", "Forma", "Capacidad"),
        CHANDELIER("Candelabro", "Material", "Número de luces");

        final String label;
        final String[] fields;
        Type(String label, String... fields) { this.label = label; this.fields = fields; }
        @Override public String toString() { return label; }
    }

    private final EquipmentController controller;
    private final CategoryController categoryController;
    private final Runnable onChange;
    private final JComboBox<Type> type = new JComboBox<>(Type.values());
    private final JComboBox<String> category = new JComboBox<>();
    private final JTextField name = new JTextField(16), price = new JTextField(),
            total = new JTextField(), available = new JTextField(), search = new JTextField(18);
    private final JCheckBox onlyAvailable = new JCheckBox("Mostrar únicamente equipos disponibles");
    private final CardLayout cards = new CardLayout();
    private final JPanel details = new JPanel(cards);
    private final Map<Type, Map<String, JTextField>> inputs = new java.util.EnumMap<>(Type.class);
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"ID", "Equipo", "Tipo", "Características", "Total", "Disponible", "Estado", "Precio"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Class<?> getColumnClass(int col) {
            return switch (col) { case 0, 4, 5 -> Integer.class; case 7 -> Double.class; default -> String.class; };
        }
    };
    private final JTable table = new JTable(rows);
    private final JLabel status = new JLabel(" ");
    private final JButton save = new JButton("Guardar"), edit = new JButton("Editar"),
            delete = new JButton("Eliminar");
    private Integer selectedId;

    EquipmentCatalogPanel(EquipmentController controller, CategoryController categoryController, Runnable onChange) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        this.categoryController = categoryController;
        this.onChange = onChange;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        category.addActionListener(event -> {
            Category selected = findCategory((String) category.getSelectedItem());
            category.setToolTipText(selected == null ? null : selected.getDescription());
        });
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JPanel common = grid();
        addField(common, "Tipo", type);
        addField(common, "Nombre", name);
        addField(common, "Categoría", category);
        addField(common, "Precio por día", price);
        addField(common, "Cantidad total", total);
        addField(common, "Cantidad disponible", available);
        form.add(common);
        for (Type t : Type.values()) {
            JPanel card = grid();
            Map<String, JTextField> fields = new LinkedHashMap<>();
            for (String key : t.fields) {
                JTextField input = new JTextField();
                fields.put(key, input);
                addField(card, key, input);
            }
            inputs.put(t, fields);
            details.add(card, t.name());
        }
        form.add(details);
        type.addActionListener(e -> cards.show(details, currentType().name()));
        JPanel actions = new JPanel(new GridLayout(2, 2, 4, 4));
        JButton fresh = new JButton("Nuevo");
        fresh.addActionListener(e -> reset());
        save.addActionListener(e -> write(false));
        edit.addActionListener(e -> write(true));
        delete.addActionListener(e -> removeSelected());
        for (JButton button : List.of(fresh, save, edit, delete)) actions.add(button);
        form.add(actions);
        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);

        JPanel right = new JPanel(new BorderLayout(4, 4));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEADING));
        addField(filters, "Buscar por nombre o categoría", search);
        filters.add(onlyAvailable);
        right.add(filters, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(3).setPreferredWidth(220);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setForeground(AppColors.TEXT);
                setBackground(switch (String.valueOf(value)) {
                    case "Sin stock" -> new Color(255, 216, 216);
                    case "Poco stock" -> new Color(255, 237, 177);
                    default -> new Color(200, 239, 215);
                });
                return this;
            }
        });
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEADING));
        button(tools, "Recargar", () -> {
            if (controller.loadEquipment()) changed("Inventario actualizado.");
            else status.setText("No se pudo recargar el inventario.");
        });
        button(tools, "Reservar unidades", () -> changeStock(true));
        button(tools, "Liberar unidades", () -> changeStock(false));
        button(tools, "Exportar CSV", () -> status.setText(controller.exportEquipmentReport("equipos-eurotoldo.csv")
                ? "Guardado en " + new java.io.File("equipos-eurotoldo.csv").getAbsolutePath()
                : "No se pudo guardar el CSV."));
        right.add(tools, BorderLayout.SOUTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(left), right);
        split.setResizeWeight(0.28);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) loadSelection();
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        onlyAvailable.addActionListener(e -> refresh());
        reset();
    }

    private static JPanel grid() { return new JPanel(new GridLayout(0, 2, 6, 5)); }
    private static void addField(JPanel panel, String title, JComponent field) {
        JLabel label = new JLabel(title);
        label.setLabelFor(field);
        panel.add(label);
        panel.add(field);
    }
    private static void button(JPanel panel, String title, Runnable action) {
        JButton button = new JButton(title);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }
    private Type currentType() { return (Type) type.getSelectedItem(); }
    private static Type typeOf(Equipment e) {
        if (e instanceof Tent) return Type.TENT;
        if (e instanceof Chair) return Type.CHAIR;
        if (e instanceof Table) return Type.TABLE;
        if (e instanceof Chandelier) return Type.CHANDELIER;
        return Type.GENERAL;
    }
    private static String text(String s) { return s == null ? "" : s; }
    private static List<String> values(Equipment item) {
        if (item instanceof Tent t) return List.of(text(t.getSize()), String.valueOf(t.getCapacity()), text(t.getMaterial()));
        if (item instanceof Chair c) return List.of(text(c.getMaterial()), text(c.getColor()));
        if (item instanceof Table t) return List.of(text(t.getShape()), String.valueOf(t.getCapacity()));
        if (item instanceof Chandelier c) return List.of(text(c.getMaterial()), String.valueOf(c.getNumberOfLights()));
        return List.of();
    }
    void refreshCategories() {
        String previous = (String) category.getSelectedItem();
        String[] names = categoryController.getCategories().stream()
                .map(Category::getName).toArray(String[]::new);
        category.setModel(new DefaultComboBoxModel<>(names));
        Category selected = findCategory(previous);
        category.setSelectedItem(selected == null ? null : selected.getName());
        category.setToolTipText(selected == null ? null : selected.getDescription());
    }

    private Category findCategory(String name) {
        return categoryController.getCategories().stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    static String stockStatus(Equipment equipment) {
        int stock = equipment.getAvailableQuantity();
        if (stock == 0) {
            return "Sin stock";
        }
        return stock * 4L <= equipment.getTotalQuantity() ? "Poco stock" : "Disponible";
    }
    void refresh() {
        Integer previous = selectedId;
        table.clearSelection();
        table.getSelectionModel().setAnchorSelectionIndex(-1);
        table.getSelectionModel().setLeadSelectionIndex(-1);
        rows.setRowCount(0);
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        int match = -1;
        for (Equipment item : controller.getEquipmentList()) {
            int stock = item.getAvailableQuantity();
            Category itemCategory = categoryController.resolveEquipmentCategory(item.getCategory());
            String cat = itemCategory == null ? "" : text(itemCategory.getName());
            if (onlyAvailable.isSelected() && stock == 0) continue;
            if (!(item.getName() + " " + cat).toLowerCase(Locale.ROOT).contains(query)) continue;
            Type t = typeOf(item);
            List<String> fields = values(item);
            java.util.StringJoiner summary = new java.util.StringJoiner(", ");
            for (int i = 0; i < fields.size(); i++) summary.add(t.fields[i] + ": " + fields.get(i));
            String state = stockStatus(item);
            rows.addRow(new Object[]{item.getId(), item.getName(), t.label, summary.toString(),
                    item.getTotalQuantity(), stock, state, item.getRentalPrice()});
            if (previous != null && previous == item.getId()) match = rows.getRowCount() - 1;
        }
        if (match >= 0) {
            int view = table.convertRowIndexToView(match);
            table.setRowSelectionInterval(view, view);
        } else if (previous != null) reset();
    }
    private void selection(Integer id) {
        selectedId = id;
        save.setEnabled(id == null);
        edit.setEnabled(id != null);
        delete.setEnabled(id != null);
    }
    private void reset() {
        table.clearSelection();
        selection(null);
        name.setText(""); price.setText(""); total.setText(""); available.setText("");
        type.setSelectedItem(Type.GENERAL);
        category.setSelectedItem(null);
        inputs.values().forEach(fields -> fields.values().forEach(field -> field.setText("")));
    }
    private void loadSelection() {
        int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
        Equipment item = controller.findEquipmentById((Integer) rows.getValueAt(modelRow, 0));
        if (item == null) return;
        selection(item.getId());
        Type t = typeOf(item);
        type.setSelectedItem(t);
        name.setText(item.getName());
        Category itemCategory = categoryController.resolveEquipmentCategory(item.getCategory());
        category.setSelectedItem(itemCategory == null ? null : itemCategory.getName());
        if (itemCategory != null && findCategory(itemCategory.getName()) == null) {
            category.setSelectedItem(null);
            category.setToolTipText("Categoría anterior: " + itemCategory.getName());
        }
        price.setText(String.valueOf(item.getRentalPrice()));
        total.setText(String.valueOf(item.getTotalQuantity()));
        available.setText(String.valueOf(item.getAvailableQuantity()));
        List<String> fields = values(item);
        for (int i = 0; i < fields.size(); i++) inputs.get(t).get(t.fields[i]).setText(fields.get(i));
    }
    private String detail(String key) {
        String value = inputs.get(currentType()).get(key).getText().strip();
        if (value.isEmpty()) throw new IllegalArgumentException("Complete el campo " + key + ".");
        return value;
    }
    private static int integer(String value, String label) {
        try { return Integer.parseInt(value.strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Ingrese un entero en " + label + "."); }
    }
    private Equipment read(int id) {
        String title = name.getText().strip();
        Category cat = findCategory((String) category.getSelectedItem());
        if (cat == null && selectedId != null) {
            Equipment existing = controller.findEquipmentById(selectedId);
            if (existing != null) {
                cat = categoryController.resolveEquipmentCategory(existing.getCategory());
            }
        }
        if (title.isEmpty() || cat == null) {
            throw new IllegalArgumentException("Complete el nombre y seleccione una categoría registrada.");
        }
        double rate;
        try { rate = Double.parseDouble(price.getText().strip().replace(',', '.')); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Ingrese un precio por día válido."); }
        if (!Double.isFinite(rate) || rate < 0) throw new IllegalArgumentException("El precio debe ser cero o mayor.");
        int count = integer(total.getText(), "Cantidad total");
        int stock = integer(available.getText(), "Cantidad disponible");
        if (stock < 0 || count < stock) throw new IllegalArgumentException("La cantidad disponible debe estar entre cero y el total.");
        Equipment item = switch (currentType()) {
            case GENERAL -> new Equipment(id, title, cat, rate, count);
            case TENT -> new Tent(id, title, cat, rate, count, detail("Medida"), positive("Capacidad"), detail("Material"));
            case CHAIR -> new Chair(id, title, cat, rate, count, detail("Material"), detail("Color"));
            case TABLE -> new Table(id, title, cat, rate, count, detail("Forma"), positive("Capacidad"));
            case CHANDELIER -> new Chandelier(id, title, cat, rate, count, detail("Material"), positive("Número de luces"));
        };
        item.setAvailableQuantity(stock);
        return item;
    }
    private int positive(String key) {
        int n = integer(detail(key), key);
        if (n <= 0) throw new IllegalArgumentException(key + " debe ser mayor que cero.");
        return n;
    }
    private void write(boolean editing) {
        try {
            int id = editing ? selectedId : controller.getEquipmentList().stream()
                    .mapToInt(Equipment::getId).max().orElse(0) + 1;
            Equipment item = read(id);
            boolean ok = editing ? controller.updateEquipment(item) : controller.addEquipment(item);
            if (ok) {
                reset();
                changed("Equipo guardado.");
            } else status.setText("No se pudo guardar el equipo. Revise la conexión o recargue el inventario.");
        } catch (IllegalArgumentException e) { status.setText(e.getMessage()); }
    }
    private void removeSelected() {
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el equipo " + name.getText() + "?",
                "Inventario", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (controller.removeEquipment(selectedId)) { reset(); changed("Equipo eliminado."); }
        else status.setText("No se pudo eliminar. Compruebe si hay unidades reservadas.");
    }
    private void changeStock(boolean reserve) {
        if (selectedId == null) { status.setText("Seleccione un equipo."); return; }
        String input = JOptionPane.showInputDialog(this, "Cantidad de unidades");
        if (input == null) return;
        try {
            int qty = integer(input, "unidades");
            boolean ok = reserve ? controller.reserveEquipment(selectedId, qty) : controller.releaseEquipment(selectedId, qty);
            if (ok) changed("Stock actualizado.");
            else status.setText("La cantidad supera las unidades disponibles o reservadas.");
        } catch (IllegalArgumentException e) { status.setText(e.getMessage()); }
    }
    private void changed(String message) {
        onChange.run();
        status.setText(message);
    }
}
