package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import model.User;
import model.CareerProfile;
import api.UserAPI;
import api.CareerProfileAPI;
import util.Courses;

public class ProfileForm extends JFrame {
    private final UserAPI userAPI = new UserAPI();
    private final User currentUser;

    private JTextField txtFullName, txtEmail, txtCgpa;
    private JComboBox<String> cbCourse, cbInterest;
    private JPasswordField txtPassword;
    private JComboBox<Integer> cbYear;

    public ProfileForm(User user) {
        this.currentUser = user;
        setTitle("My Profile - " + user.getFullName());
        setSize(480, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        add(UI.headerBar("My Profile", "Username: " + user.getUsername()), BorderLayout.NORTH);

        JPanel form = UI.formPanel();
        txtFullName = new JTextField(safe(user.getFullName()));
        txtPassword = new JPasswordField(safe(user.getPassword()));
        txtEmail    = new JTextField(safe(user.getEmail()));
        cbCourse    = new JComboBox<>(Courses.LIST);
        if (user.getCourse() != null) 
        	cbCourse.setSelectedItem(user.getCourse());
        cbYear      = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        cbYear.setSelectedItem(user.getCurrentYear());
        txtCgpa     = new JTextField(String.format("%.2f", user.getCgpa()));
        cbInterest  = new JComboBox<>();
        for (CareerProfile p : new CareerProfileAPI().getAllProfiles())
        	cbInterest.addItem(p.getTitle());
        if (user.getCareerInterest() != null) 
        	cbInterest.setSelectedItem(user.getCareerInterest());
        cbInterest.setToolTipText("Your target career. Changing this updates your whole roadmap.");

        int r = 0;
        UI.addRow(form, r++, "Full Name", txtFullName);
        UI.addRow(form, r++, "Password", txtPassword);
        UI.addRow(form, r++, "Email", txtEmail);
        UI.addRow(form, r++, "Course", cbCourse);
        UI.addRow(form, r++, "Year of Study", cbYear);
        UI.addRow(form, r++, "CGPA (0-4)", txtCgpa);
        UI.addRow(form, r++, "Target Career", cbInterest);

        JPanel card = UI.card(null);
        card.setLayout(new BorderLayout());
        card.add(form, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 20, 8, 20));
        center.add(card, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton btnSave = UI.primary("Save Changes");
        JButton btnClose = UI.ghost("Close");
        JButton btnDelete = UI.danger("Delete Account");
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        left.setOpaque(false);
        left.add(btnDelete);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        right.setOpaque(false);
        right.add(btnClose);
        right.add(btnSave);
        actions.add(left, BorderLayout.WEST);
        actions.add(right, BorderLayout.EAST);
        add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnSave);
        btnSave.addActionListener(e -> save());
        btnClose.addActionListener(e -> dispose());
        btnDelete.addActionListener(e -> deleteAccount());
    }

    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete your account?\nThis cannot be undone.",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (userAPI.softDeleteUser(currentUser.getUserId())) {
            JOptionPane.showMessageDialog(this, "Your account has been deleted.");
            for (java.awt.Window w : java.awt.Window.getWindows()) w.dispose();
            new LoginForm().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Could not delete account. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void save() {
        double cgpa;
        try {
            cgpa = Double.parseDouble(txtCgpa.getText().trim());
            if (cgpa < 0 || cgpa > 4.0) 
            	throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid CGPA between 0.00 and 4.00.");
            return;
        }
        currentUser.setFullName(txtFullName.getText().trim());
        currentUser.setPassword(new String(txtPassword.getPassword()));
        currentUser.setEmail(txtEmail.getText().trim());
        currentUser.setCourse(cbCourse.getSelectedItem() == null ? "" : cbCourse.getSelectedItem().toString());
        currentUser.setCurrentYear((Integer) cbYear.getSelectedItem());
        currentUser.setCgpa(cgpa);
        currentUser.setCareerInterest(cbInterest.getSelectedItem() == null ? "" : cbInterest.getSelectedItem().toString());

        if (userAPI.updateProfile(currentUser)) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Update failed. Please try again.");
        }
    }

    private String safe(String s) { 
    	return s == null ? "" : s; 
	}
}
