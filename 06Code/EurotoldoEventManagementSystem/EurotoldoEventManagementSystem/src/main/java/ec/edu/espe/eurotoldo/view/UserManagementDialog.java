package ec.edu.espe.eurotoldo.view;

import ec.edu.espe.eurotoldo.controller.SessionManager;
import ec.edu.espe.eurotoldo.controller.UserAdminApiClient;
import ec.edu.espe.eurotoldo.model.ManagedUser;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Graphical administration of system users.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class UserManagementDialog extends JDialog {

    private static final Color NAVY
            = new Color(8, 43, 89);

    private static final Color BLUE
            = new Color(24, 132, 214);

    private static final Color LIGHT_BLUE
            = new Color(234, 244, 253);

    private static final Color DANGER
            = new Color(190, 55, 55);

    private final UserAdminApiClient apiClient;
    private final ArrayList<ManagedUser> users;

    private final DefaultTableModel tableModel;
    private final JTable usersTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JTextField searchField;
    private final JTextField idField;
    private final JTextField usernameField;
    private final JTextField fullNameField;
    private final JPasswordField passwordField;

    private final JButton newButton;
    private final JButton createButton;
    private final JButton saveButton;
    private final JButton statusButton;
    private final JButton passwordButton;
    private final JButton deleteButton;
    private final JButton reloadButton;

    private final JLabel statusLabel;

    private ManagedUser selectedUser;
    private boolean busy;

    public UserManagementDialog(Frame owner) {

        super(
                owner,
                "Administración de usuarios",
                true
        );

        apiClient = new UserAdminApiClient();
        users = new ArrayList<>();

        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Usuario",
                    "Nombre completo",
                    "Rol",
                    "Estado"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        usersTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        usersTable.setRowSorter(sorter);

        searchField = new JTextField(24);
        idField = new JTextField();
        usernameField = new JTextField();
        fullNameField = new JTextField();
        passwordField = new JPasswordField();

        newButton = new JButton("Nuevo");
        createButton = new JButton("Crear usuario");
        saveButton = new JButton("Guardar cambios");
        statusButton = new JButton("Activar / Desactivar");
        passwordButton = new JButton("Cambiar contraseña");
        deleteButton = new JButton("Eliminar");
        reloadButton = new JButton("Recargar");

        statusLabel = new JLabel(
                "Preparando administración..."
        );

        selectedUser = null;
        busy = false;

        buildInterface();
        configureEvents();
        clearForm();

        if (!SessionManager.isManager()) {

            JOptionPane.showMessageDialog(
                    owner,
                    "Esta opción es exclusiva del gerente.",
                    "Acceso restringido",
                    JOptionPane.WARNING_MESSAGE
            );

            dispose();
            return;
        }

        loadUsers();
    }

    private void buildInterface() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(getOwner());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(
                new BorderLayout(18, 0)
        );

        content.setBackground(Color.WHITE);
        content.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        18,
                        12,
                        18
                )
        );

        content.add(
                createFormPanel(),
                BorderLayout.WEST
        );

        content.add(
                createTablePanel(),
                BorderLayout.CENTER
        );

        root.add(content, BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout()
        );

        header.setBackground(NAVY);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        24,
                        18,
                        24
                )
        );

        JLabel title = new JLabel(
                "ADMINISTRACIÓN DE USUARIOS"
        );

        title.setForeground(Color.WHITE);
        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        22
                )
        );

        JLabel subtitle = new JLabel(
                "Cuentas autorizadas para ingresar "
                + "al sistema Eurotoldo"
        );

        subtitle.setForeground(
                new Color(202, 225, 247)
        );

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13
                )
        );

        JPanel textPanel = new JPanel(
                new GridLayout(2, 1, 0, 4)
        );

        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        JLabel managerLabel = new JLabel(
                "Acceso exclusivo del gerente"
        );

        managerLabel.setForeground(Color.WHITE);
        managerLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13
                )
        );

        header.add(
                managerLabel,
                BorderLayout.EAST
        );

        return header;
    }

    private JPanel createFormPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 14)
        );

        panel.setBackground(LIGHT_BLUE);
        panel.setPreferredSize(
                new Dimension(335, 0)
        );

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(186, 210, 232)
                        ),
                        BorderFactory.createEmptyBorder(
                                16,
                                16,
                                16,
                                16
                        )
                )
        );

        JLabel title = new JLabel(
                "Datos del usuario"
        );

        title.setForeground(NAVY);
        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        18
                )
        );

        panel.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridBagLayout()
        );

        fields.setOpaque(false);

        GridBagConstraints constraints
                = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1.0;
        constraints.fill
                = GridBagConstraints.HORIZONTAL;
        constraints.insets
                = new Insets(4, 0, 4, 0);

        int row = 0;

        row = addField(
                fields,
                constraints,
                row,
                "ID:",
                idField
        );

        row = addField(
                fields,
                constraints,
                row,
                "Nombre de usuario:",
                usernameField
        );

        row = addField(
                fields,
                constraints,
                row,
                "Nombre completo:",
                fullNameField
        );

        row = addField(
                fields,
                constraints,
                row,
                "Contraseña inicial:",
                passwordField
        );

        JLabel passwordHelp = new JLabel(
                "Mínimo 8 caracteres"
        );

        passwordHelp.setForeground(
                new Color(85, 105, 125)
        );

        passwordHelp.setFont(
                new Font(
                        "Segoe UI",
                        Font.ITALIC,
                        11
                )
        );

        constraints.gridy = row;
        fields.add(passwordHelp, constraints);

        panel.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new GridLayout(0, 2, 8, 8)
        );

        buttons.setOpaque(false);

        styleSecondaryButton(newButton);
        stylePrimaryButton(createButton);
        stylePrimaryButton(saveButton);
        styleSecondaryButton(statusButton);
        styleSecondaryButton(passwordButton);
        styleDangerButton(deleteButton);

        buttons.add(newButton);
        buttons.add(createButton);
        buttons.add(saveButton);
        buttons.add(statusButton);
        buttons.add(passwordButton);
        buttons.add(deleteButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private int addField(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String labelText,
            JTextField field) {

        JLabel label = new JLabel(labelText);

        label.setForeground(NAVY);
        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        constraints.gridy = row++;
        panel.add(label, constraints);

        field.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13
                )
        );

        field.setPreferredSize(
                new Dimension(0, 32)
        );

        constraints.gridy = row++;
        panel.add(field, constraints);

        return row;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 12)
        );

        panel.setBackground(Color.WHITE);

        JPanel toolbar = new JPanel(
                new BorderLayout(10, 0)
        );

        toolbar.setOpaque(false);

        JLabel searchLabel
                = new JLabel("Buscar:");

        searchLabel.setForeground(NAVY);
        searchLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13
                )
        );

        JPanel searchPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        8,
                        0
                )
        );

        searchPanel.setOpaque(false);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        styleSecondaryButton(reloadButton);

        toolbar.add(
                searchPanel,
                BorderLayout.WEST
        );

        toolbar.add(
                reloadButton,
                BorderLayout.EAST
        );

        panel.add(toolbar, BorderLayout.NORTH);

        usersTable.setSelectionMode(
                javax.swing.ListSelectionModel
                        .SINGLE_SELECTION
        );

        usersTable.setRowHeight(29);
        usersTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13
                )
        );

        usersTable.getTableHeader().setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13
                )
        );

        usersTable.getTableHeader()
                .setBackground(NAVY);

        usersTable.getTableHeader()
                .setForeground(Color.WHITE);

        usersTable.setGridColor(
                new Color(215, 225, 235)
        );

        usersTable.setShowVerticalLines(false);

        DefaultTableCellRenderer centerRenderer
                = new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        usersTable.getColumnModel()
                .getColumn(0)
                .setCellRenderer(centerRenderer);

        usersTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(centerRenderer);

        usersTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(centerRenderer);

        usersTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(50);

        usersTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(260);

        JScrollPane scrollPane
                = new JScrollPane(usersTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(186, 210, 232)
                )
        );

        panel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        return panel;
    }

    private JPanel createFooter() {

        JPanel footer = new JPanel(
                new BorderLayout()
        );

        footer.setBackground(
                new Color(242, 246, 250)
        );

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        18,
                        10,
                        18
                )
        );

        statusLabel.setForeground(NAVY);
        statusLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12
                )
        );

        JButton closeButton
                = new JButton("Cerrar");

        styleSecondaryButton(closeButton);

        closeButton.addActionListener(
                event -> dispose()
        );

        footer.add(
                statusLabel,
                BorderLayout.WEST
        );

        footer.add(
                closeButton,
                BorderLayout.EAST
        );

        return footer;
    }

    private void configureEvents() {

        newButton.addActionListener(
                event -> clearForm()
        );

        createButton.addActionListener(
                event -> createUser()
        );

        saveButton.addActionListener(
                event -> updateUser()
        );

        statusButton.addActionListener(
                event -> toggleUserStatus()
        );

        passwordButton.addActionListener(
                event -> changePassword()
        );

        deleteButton.addActionListener(
                event -> deleteUser()
        );

        reloadButton.addActionListener(
                event -> loadUsers()
        );

        usersTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {
                        selectCurrentUser();
                    }
                });

        searchField.getDocument()
                .addDocumentListener(
                        new DocumentListener() {

                    @Override
                    public void insertUpdate(
                            DocumentEvent event) {

                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(
                            DocumentEvent event) {

                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(
                            DocumentEvent event) {

                        applyFilter();
                    }
                });
    }

    private void loadUsers() {

        setBusy(
                true,
                "Cargando usuarios desde MongoDB..."
        );

        SwingWorker<ArrayList<ManagedUser>, Void>
                worker = new SwingWorker<>() {

            @Override
            protected ArrayList<ManagedUser>
                    doInBackground() {

                return apiClient.getUsers();
            }

            @Override
            protected void done() {

                try {
                    ArrayList<ManagedUser> result
                            = get();

                    if (result == null) {

                        setBusy(false, "No se pudieron cargar los usuarios.");
                        showApiError();
                        return;
                    }

                    users.clear();
                    users.addAll(result);
                    populateTable();
                    clearForm();

                    setBusy(
                            false,
                            users.size()
                            + " usuario(s) registrado(s)."
                    );

                } catch (Exception exception) {

                    setBusy(
                            false,
                            "Ocurrió un error al cargar usuarios."
                    );

                    showApiError();
                }
            }
        };

        worker.execute();
    }

    private void populateTable() {

        tableModel.setRowCount(0);

        for (ManagedUser user : users) {

            tableModel.addRow(
                    new Object[]{
                        user.getId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getRoleDisplayName(),
                        user.getStatusDisplayName()
                    }
            );
        }
    }

    private void selectCurrentUser() {

        int viewRow = usersTable
                .getSelectedRow();

        if (viewRow < 0) {
            selectedUser = null;
            updateActionState();
            return;
        }

        int modelRow = usersTable
                .convertRowIndexToModel(viewRow);

        selectedUser = users.get(modelRow);

        idField.setText(
                String.valueOf(selectedUser.getId())
        );

        usernameField.setText(
                selectedUser.getUsername()
        );

        fullNameField.setText(
                selectedUser.getFullName()
        );

        passwordField.setText("");

        statusButton.setText(
                selectedUser.isActive()
                        ? "Desactivar"
                        : "Activar"
        );

        updateActionState();
    }

    private void clearForm() {

        selectedUser = null;

        usersTable.clearSelection();
        idField.setText("");
        usernameField.setText("");
        fullNameField.setText("");
        passwordField.setText("");

        statusButton.setText(
                "Activar / Desactivar"
        );

        updateActionState();

        if (!busy) {
            statusLabel.setText(
                    "Ingrese los datos para crear un usuario."
            );
        }
    }

    private void createUser() {

        Integer id = readId();

        if (id == null) {
            return;
        }

        String username
                = usernameField.getText().trim();

        String fullName
                = fullNameField.getText().trim();

        char[] password
                = passwordField.getPassword();

        if (!validateBasicData(
                username,
                fullName)) {

            Arrays.fill(password, '\0');
            return;
        }

        if (password.length < 8) {

            Arrays.fill(password, '\0');

            showValidation(
                    "La contraseña debe tener "
                    + "al menos 8 caracteres."
            );

            return;
        }

        runOperation(
                "Creando usuario...",
                () -> apiClient.createUser(
                        id,
                        username,
                        fullName,
                        password
                )
        );
    }

    private void updateUser() {

        if (!isEditableOperator()) {
            return;
        }

        String username
                = usernameField.getText().trim();

        String fullName
                = fullNameField.getText().trim();

        if (!validateBasicData(
                username,
                fullName)) {

            return;
        }

        int id = selectedUser.getId();

        runOperation(
                "Guardando cambios...",
                () -> apiClient.updateUser(
                        id,
                        username,
                        fullName
                )
        );
    }

    private void toggleUserStatus() {

        if (!isEditableOperator()) {
            return;
        }

        boolean newStatus
                = !selectedUser.isActive();

        String action = newStatus
                ? "activar"
                : "desactivar";

        int answer = JOptionPane.showConfirmDialog(
                this,
                "¿Desea "
                + action
                + " al usuario "
                + selectedUser.getUsername()
                + "?",
                "Confirmar cambio de estado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        int id = selectedUser.getId();

        runOperation(
                "Actualizando estado...",
                () -> apiClient.setUserStatus(
                        id,
                        newStatus
                )
        );
    }

    private void changePassword() {

        if (!isEditableOperator()) {
            return;
        }

        JPasswordField password
                = new JPasswordField();

        JPasswordField confirmation
                = new JPasswordField();

        JPanel panel = new JPanel(
                new GridLayout(0, 1, 0, 6)
        );

        panel.add(new JLabel(
                "Nueva contraseña:"
        ));

        panel.add(password);

        panel.add(new JLabel(
                "Repita la contraseña:"
        ));

        panel.add(confirmation);

        int answer = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Cambiar contraseña de "
                + selectedUser.getUsername(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        char[] newPassword
                = password.getPassword();

        char[] repeatedPassword
                = confirmation.getPassword();

        boolean equal = Arrays.equals(
                newPassword,
                repeatedPassword
        );

        Arrays.fill(repeatedPassword, '\0');

        if (newPassword.length < 8) {

            Arrays.fill(newPassword, '\0');

            showValidation(
                    "La contraseña debe tener "
                    + "al menos 8 caracteres."
            );

            return;
        }

        if (!equal) {

            Arrays.fill(newPassword, '\0');

            showValidation(
                    "Las contraseñas no coinciden."
            );

            return;
        }

        int id = selectedUser.getId();

        runOperation(
                "Cambiando contraseña...",
                () -> apiClient.changeUserPassword(
                        id,
                        newPassword
                )
        );
    }

    private void deleteUser() {

        if (!isEditableOperator()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar definitivamente "
                + "al usuario "
                + selectedUser.getUsername()
                + "?\n\nEsta acción no se puede deshacer.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        int id = selectedUser.getId();

        runOperation(
                "Eliminando usuario...",
                () -> apiClient.deleteUser(id)
        );
    }

    private void runOperation(
            String busyMessage,
            Supplier<Boolean> operation) {

        setBusy(true, busyMessage);

        SwingWorker<Boolean, Void> worker
                = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() {
                return operation.get();
            }

            @Override
            protected void done() {

                try {
                    boolean successful = get();

                    if (!successful) {

                        setBusy(
                                false,
                                "No se completó la operación."
                        );

                        showApiError();
                        return;
                    }

                    JOptionPane.showMessageDialog(
                            UserManagementDialog.this,
                            apiClient.getLastMessage(),
                            "Operación completada",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    loadUsers();

                } catch (Exception exception) {

                    setBusy(
                            false,
                            "Ocurrió un error inesperado."
                    );

                    showApiError();
                }
            }
        };

        worker.execute();
    }

    private Integer readId() {

        try {
            int id = Integer.parseInt(
                    idField.getText().trim()
            );

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException exception) {

            showValidation(
                    "El ID debe ser un número "
                    + "entero mayor que cero."
            );

            return null;
        }
    }

    private boolean validateBasicData(
            String username,
            String fullName) {

        if (!username.matches(
                "[a-zA-Z0-9._-]{4,30}")) {

            showValidation(
                    "El usuario debe tener entre "
                    + "4 y 30 caracteres.\n"
                    + "Puede usar letras, números, "
                    + "punto, guion y guion bajo."
            );

            return false;
        }

        if (fullName.length() < 3) {

            showValidation(
                    "Ingrese el nombre completo."
            );

            return false;
        }

        return true;
    }

    private boolean isEditableOperator() {

        if (selectedUser == null) {

            showValidation(
                    "Seleccione un usuario operativo."
            );

            return false;
        }

        if (selectedUser.isManager()) {

            showValidation(
                    "La cuenta del gerente está protegida."
            );

            return false;
        }

        return true;
    }

    private void applyFilter() {

        String text = searchField
                .getText()
                .trim();

        if (text.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        sorter.setRowFilter(
                RowFilter.regexFilter(
                        "(?i)"
                        + Pattern.quote(text)
                )
        );
    }

    private void setBusy(
            boolean busyValue,
            String message) {

        busy = busyValue;
        statusLabel.setText(message);
        usersTable.setEnabled(!busy);
        reloadButton.setEnabled(!busy);
        searchField.setEnabled(!busy);

        updateActionState();
    }

    private void updateActionState() {

        boolean hasSelection
                = selectedUser != null;

        boolean editableOperator
                = hasSelection
                && !selectedUser.isManager();

        idField.setEditable(
                !busy && !hasSelection
        );

        usernameField.setEditable(
                !busy
                && (!hasSelection
                || editableOperator)
        );

        fullNameField.setEditable(
                !busy
                && (!hasSelection
                || editableOperator)
        );

        passwordField.setEditable(
                !busy && !hasSelection
        );

        newButton.setEnabled(!busy);
        createButton.setEnabled(
                !busy && !hasSelection
        );

        saveButton.setEnabled(
                !busy && editableOperator
        );

        statusButton.setEnabled(
                !busy && editableOperator
        );

        passwordButton.setEnabled(
                !busy && editableOperator
        );

        deleteButton.setEnabled(
                !busy && editableOperator
        );
    }

    private void showValidation(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Revise los datos",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showApiError() {

        JOptionPane.showMessageDialog(
                this,
                apiClient.getLastMessage(),
                "No se pudo completar la operación",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void stylePrimaryButton(
            JButton button) {

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        button.setFocusPainted(false);
    }

    private void styleSecondaryButton(
            JButton button) {

        button.setBackground(Color.WHITE);
        button.setForeground(NAVY);
        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        button.setFocusPainted(false);
    }

    private void styleDangerButton(
            JButton button) {

        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12
                )
        );

        button.setFocusPainted(false);
    }
}
