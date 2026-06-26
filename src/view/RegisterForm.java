package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import model.User;
import model.CareerProfile;
import api.UserAPI;
import api.CareerProfileAPI;
import util.Courses;

public class RegisterForm extends JFrame {
    private final UserAPI userAPI = new UserAPI();

    private JTextField txtFullName, txtUsername, txtEmail, txtCgpa, txtFaculty;
    private JComboBox<String> cbCourse, cbInterest;
    private JPasswordField txtPassword;
    private JComboBox<Integer> cbYear;

    public RegisterForm() {
        setTitle("CareerReady - Register Account");
        setSize(480, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        add(UI.headerBar("Create Account", "Step 1: tell us about you"), BorderLayout.NORTH);

        JPanel form = UI.formPanel();
        txtFullName = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtEmail = new JTextField();
        cbCourse = new JComboBox<>(Courses.LIST);
        cbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        txtCgpa = new JTextField();
        txtFaculty = new JTextField();
        cbInterest = new JComboBox<>();
        for (CareerProfile p : new CareerProfileAPI().getAllProfiles())
        	cbInterest.addItem(p.getTitle());

        txtCgpa.setToolTipText("Enter a value between 0.00 and 4.00");
        cbInterest.setToolTipText("Pick the career you are aiming for (you can change it later in your profile)");

        int r = 0;
        UI.addRow(form, r++, "Full Name *", txtFullName);
        UI.addRow(form, r++, "Username *", txtUsername);
        UI.addRow(form, r++, "Password *", txtPassword);
        UI.addRow(form, r++, "Email", txtEmail);
        UI.addRow(form, r++, "Course", cbCourse);
        UI.addRow(form, r++, "Faculty", txtFaculty);
        UI.addRow(form, r++, "Year of Study", cbYear);
        UI.addRow(form, r++, "CGPA (0-4)", txtCgpa);
        UI.addRow(form, r++, "Target Career", cbInterest);

        JPanel card = UI.card(null);
        card.setLayout(new BorderLayout());
        card.add(form, BorderLayout.CENTER);
        JLabel note = UI.muted("Fields marked * are required.");
        card.add(note, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 20, 8, 20));
        center.add(card, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton btnRegister = UI.primary("Create Account");
        JButton btnCancel = UI.ghost("Cancel");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actions.setOpaque(false);
        actions.add(btnCancel);
        actions.add(btnRegister);
        add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnRegister);
        btnRegister.addActionListener(e -> register());
        btnCancel.addActionListener(e -> dispose());
    }

    private void register() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full name, username and password are required.");
            return;
        }
        double cgpa;
        try {
            cgpa = Double.parseDouble(txtCgpa.getText().trim());
            if (cgpa < 0 || cgpa > 4.0) 
            	throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid CGPA between 0.00 and 4.00.");
            return;
        }
        if (userAPI.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already taken. Choose another.");
            return;
        }

        String interest = cbInterest.getSelectedItem() == null ? "" : cbInterest.getSelectedItem().toString();
        String course = cbCourse.getSelectedItem() == null ? "" : cbCourse.getSelectedItem().toString();
        User user = new User(0, username, password, fullName, cgpa,
                txtEmail.getText().trim(), course, txtFaculty.getText().trim(),
                (Integer) cbYear.getSelectedItem(), interest, 0);

        if (userAPI.registerUser(user)) {
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Please try again.");
        }
    }
}
