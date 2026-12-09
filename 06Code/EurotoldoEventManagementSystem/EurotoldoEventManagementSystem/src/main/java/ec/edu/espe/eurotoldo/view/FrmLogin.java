package ec.edu.espe.eurotoldo.view;

import ec.edu.espe.eurotoldo.controller.AuthApiClient;
import ec.edu.espe.eurotoldo.controller.SessionManager;
import ec.edu.espe.eurotoldo.model.UserSession;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/**
 *
 * @author raef
 */
public class FrmLogin extends javax.swing.JFrame {
    private final AuthApiClient authApiClient = new AuthApiClient();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmLogin.class.getName());
    private javax.swing.JCheckBox chkShowPassword;
    private char defaultEchoChar;
    /**
     * Creates new form FrmLogin
     */
    public FrmLogin() {
        initComponents();
        setTitle("Eurotoldo - Iniciar sesión");
        setLocationRelativeTo(null);

        lblPass.setText("Contraseña:");
        btnLogin.setText("INICIAR SESIÓN");
        lblStoreStatus.setText("Eurotoldo v1.0.0 · MongoDB");
        getRootPane().setDefaultButton(btnLogin);

        configureModernLogin();
        checkApiConnection();
    }
    
    private void configureModernLogin() {
        defaultEchoChar = txtPassword.getEchoChar();

        getContentPane().setBackground(ec.edu.espe.eurotoldo.view.theme.AppColors.BACKGROUND);
        pnlHeader.setBackground(ec.edu.espe.eurotoldo.view.theme.AppColors.NAVY);
        pnlBody.setBackground(ec.edu.espe.eurotoldo.view.theme.AppColors.SURFACE);
        pnlBody.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(ec.edu.espe.eurotoldo.view.theme.AppColors.BORDER, 1),
                javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        javax.swing.JLabel lblTitle = new javax.swing.JLabel("Iniciar sesión");
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        lblTitle.setForeground(ec.edu.espe.eurotoldo.view.theme.AppColors.NAVY);
        lblTitle.setBounds(65, 22, 350, 28);

        javax.swing.JLabel lblSubtitle = new javax.swing.JLabel("Ingrese sus credenciales para acceder al sistema.");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        lblSubtitle.setForeground(ec.edu.espe.eurotoldo.view.theme.AppColors.TEXT_MUTED);
        lblSubtitle.setBounds(65, 50, 350, 20);

        pnlBody.add(lblTitle);
        pnlBody.add(lblSubtitle);

        checkbox1.setVisible(false);
        chkShowPassword = new javax.swing.JCheckBox("Mostrar contraseña");
        chkShowPassword.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        chkShowPassword.setForeground(ec.edu.espe.eurotoldo.view.theme.AppColors.TEXT);
        chkShowPassword.setOpaque(false);
        chkShowPassword.setBounds(65, 224, 220, 24);
        chkShowPassword.addActionListener(e ->
                txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEchoChar)
        );
        pnlBody.add(chkShowPassword);

        btnLogin.setBackground(ec.edu.espe.eurotoldo.view.theme.AppColors.PRIMARY);
        btnLogin.setForeground(java.awt.Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        
        javax.swing.SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private void checkApiConnection() {
        lblStoreStatus.setText("Comprobando conexión con MongoDB...");
        lblStoreStatus.setForeground(
                ec.edu.espe.eurotoldo.view.theme.AppColors.TEXT_MUTED
        );

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return authApiClient.isApiAvailable();
            }

            @Override
            protected void done() {
                if (!btnLogin.isEnabled()) {
                    return;
                }

                try {
                    boolean connected = get();
                    lblStoreStatus.setText(
                            connected
                                    ? "● API y MongoDB conectados"
                                    : "● API desconectada: ejecute npm start"
                    );
                    lblStoreStatus.setForeground(
                            connected
                                    ? ec.edu.espe.eurotoldo.view.theme.AppColors.SUCCESS
                                    : ec.edu.espe.eurotoldo.view.theme.AppColors.DANGER
                    );
                } catch (Exception exception) {
                    lblStoreStatus.setText(
                            "● API desconectada: ejecute npm start"
                    );
                    lblStoreStatus.setForeground(
                            ec.edu.espe.eurotoldo.view.theme.AppColors.DANGER
                    );
                }
            }
        };

        worker.execute();
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        checkbox1 = new java.awt.Checkbox();
        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();
        lblStoreStatus = new javax.swing.JLabel();

        checkbox1.setLabel("checkbox1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlHeader.setBackground(new java.awt.Color(30, 87, 140));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ec/edu/espe/eurotoldo/view/eurotoldo-panel-transparente-pequeno.png"))); // NOI18N

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(25, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(103, 103, 103)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(138, Short.MAX_VALUE))
        );

        pnlBody.setBackground(new java.awt.Color(241, 247, 252));

        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUser.setForeground(new java.awt.Color(10, 44, 91));
        lblUser.setText("Usuario:");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lblPass.setBackground(new java.awt.Color(10, 44, 91));
        lblPass.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPass.setForeground(new java.awt.Color(10, 44, 91));
        lblPass.setText("Contrasena:");

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPassword.addActionListener(this::txtPasswordActionPerformed);

        btnLogin.setBackground(new java.awt.Color(8, 104, 200));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("INICIAR SESION");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        lblStoreStatus.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblStoreStatus.setForeground(new java.awt.Color(204, 204, 204));
        lblStoreStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStoreStatus.setText("Eurotoldo v1.0.0 · MongoDB");

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addComponent(lblStoreStatus)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblUser)
                    .addComponent(txtUsername)
                    .addComponent(lblPass)
                    .addComponent(txtPassword)
                    .addComponent(btnLogin, javax.swing.GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE))
                .addContainerGap(86, Short.MAX_VALUE))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblUser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPass)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44)
                .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(lblStoreStatus))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(17, 17, 17))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        btnLoginActionPerformed(evt);
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed

        String username
                = txtUsername.getText().trim();

        char[] password
                = txtPassword.getPassword();

        if (username.isEmpty()
                || password.length == 0) {

            java.util.Arrays.fill(
                    password,
                    '\0'
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese el usuario y la contraseña.",
                    "Campos requeridos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("CONECTANDO...");

        lblStoreStatus.setText(
                "Conectando con MongoDB..."
        );

        SwingWorker<UserSession, Void> worker
                = new SwingWorker<>() {

            @Override
            protected UserSession doInBackground() {

                return authApiClient.login(
                        username,
                        password
                );
            }

            @Override
            protected void done() {

                try {
                    UserSession session = get();

                    txtPassword.setText("");

                    if (session == null) {

                        lblStoreStatus.setText(
                                "No se pudo iniciar sesión."
                        );

                        JOptionPane.showMessageDialog(
                                FrmLogin.this,
                                authApiClient.getLastMessage(),
                                "Acceso denegado",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    SessionManager.startSession(session);

                    dispose();

                    FrmAdminDashboard dashboard
                            = new FrmAdminDashboard();

                    dashboard.setLocationRelativeTo(null);
                    dashboard.setVisible(true);

                } catch (Exception exception) {

                    lblStoreStatus.setText(
                            "Error de autenticación."
                    );

                    JOptionPane.showMessageDialog(
                            FrmLogin.this,
                            "No se pudo completar "
                            + "el inicio de sesión.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    btnLogin.setEnabled(true);
                    btnLogin.setText(
                            "INICIAR SESIÓN"
                    );
                }
            }
        };

        worker.execute();
    }//GEN-LAST:event_btnLoginActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        
         ec.edu.espe.eurotoldo.view.theme.EurotoldoTheme.install();
        java.awt.EventQueue.invokeLater(() -> new FrmLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private java.awt.Checkbox checkbox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblStoreStatus;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
