package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import model.User;
import api.UserAPI;

public class LoginForm extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private final UserAPI userAPI = new UserAPI();

    public LoginForm() {
        setTitle("CareerReady - Login");
        setSize(420, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        // Header
        JPanel header = new JPanel();
        header.setBackground(UI.PRIMARY);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(28, 20, 24, 20));
        JLabel brand = new JLabel("CareerReady");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tagline = new JLabel("Plan your career. Track your readiness.");
        tagline.setFont(UI.BODY);
        tagline.setForeground(new Color(0xE0F2F1));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(brand);
        header.add(Box.createVerticalStrut(6));
        header.add(tagline);
        add(header, BorderLayout.NORTH);

        // Login card
        JPanel card = UI.card(null);
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 6, 8, 6);
        g.gridwidth = 2; g.gridx = 0; g.gridy = 0;
        JLabel signIn = UI.h2("Sign in to your account");
        card.add(signIn, g);

        txtUser = (JTextField) UI.field(new JTextField());
        txtUser.setToolTipText("Your CareerReady username");
        txtPass = (JPasswordField) UI.field(new JPasswordField());
        txtPass.setToolTipText("Your password");

        g.gridwidth = 1; g.weightx = 0;
        g.gridx = 0; g.gridy = 1; card.add(UI.label("Username", UI.BODY_BOLD, UI.TEXT), g);
        g.gridx = 1; g.weightx = 1; card.add(txtUser, g);
        g.gridx = 0; g.gridy = 2; g.weightx = 0; card.add(UI.label("Password", UI.BODY_BOLD, UI.TEXT), g);
        g.gridx = 1; g.weightx = 1; card.add(txtPass, g);

        JButton btnLogin = UI.primary("Login");
        JButton btnRegister = UI.ghost("Create new account");
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.weightx = 1;
        g.insets = new Insets(16, 6, 6, 6);
        card.add(btnLogin, g);
        g.gridy = 4; g.insets = new Insets(2, 6, 6, 6);
        card.add(btnRegister, g);

        JLabel hint = UI.muted("New here? Click \"Create new account\" to get started.");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        g.gridy = 5;
        card.add(hint, g);

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(20, 28, 24, 28));
        GridBagConstraints wc = new GridBagConstraints();
        wc.fill = GridBagConstraints.HORIZONTAL; wc.weightx = 1;
        wrap.add(card, wc);
        add(wrap, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> attemptLogin());
        btnRegister.addActionListener(e -> new RegisterForm().setVisible(true));
    }

    private void attemptLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your username and password.");
            return;
        }
        User authenticatedUser = userAPI.loginUser(username, password);
        if (authenticatedUser != null) {
            new DashboardForm(authenticatedUser).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
