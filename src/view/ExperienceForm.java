package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.User;
import model.Experience;
import api.ExperienceAPI;
import java.awt.event.*;
import java.util.List;

public class ExperienceForm extends JFrame {
    private static final String[] TYPES = {"Internship", "Academic Project", "Competition", "Volunteer Work", "Research", "Part-Time Job"};

    private User currentUser;
    private ExperienceAPI expAPI = new ExperienceAPI();
    private JTable table;
    private DefaultTableModel tableModel;

    private JComboBox<String> cbType;
    private JTextField txtTitle, txtCompany, txtDuration, txtSearch;
    private JTextArea txtDesc;
    private int selectedExpId = -1;

    public ExperienceForm(User user) {
        this.currentUser = user;
        setTitle("Manage Experiences - " + currentUser.getFullName());
        setSize(820, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        add(UI.headerBar("Manage Experiences", "Log internships, projects and other employability experiences"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 18, 16, 18));
        body.add(buildFormCard(), BorderLayout.WEST);
        body.add(buildTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildFormCard() {
        cbType = new JComboBox<>(TYPES);
        txtTitle = new JTextField();
        txtCompany = new JTextField();
        txtDuration = new JTextField();
        txtDuration.setToolTipText("Whole number of months");
        txtDesc = new JTextArea(4, 16);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setBorder(BorderFactory.createLineBorder(UI.BORDER));

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, "Type", cbType);
        UI.addRow(form, 1, "Title", txtTitle);
        UI.addRow(form, 2, "Organization", txtCompany);
        UI.addRow(form, 3, "Duration (months)", txtDuration);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 4; g.anchor = GridBagConstraints.NORTHWEST; g.insets = new Insets(6, 4, 6, 4);
        form.add(UI.label("Description", UI.BODY_BOLD, UI.TEXT), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(descScroll, g);

        JButton btnAdd = UI.primary("Add");
        JButton btnUpdate = UI.ghost("Update");
        JButton btnDelete = UI.danger("Delete");
        JButton btnClear = UI.ghost("Clear");
        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnAdd); buttons.add(btnUpdate);
        buttons.add(btnDelete); buttons.add(btnClear);

        JPanel card = UI.card("Add / Edit Experience");
        card.setPreferredSize(new Dimension(320, 0));
        JPanel inner = new JPanel(new BorderLayout(0, 12));
        inner.setOpaque(false);
        inner.add(form, BorderLayout.NORTH);
        inner.add(buttons, BorderLayout.CENTER);
        inner.add(UI.muted("Tip: click a row to edit it."), BorderLayout.SOUTH);
        card.add(inner, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            Experience exp = buildFromForm(0);
            if (exp == null) 
            	return;
            if (expAPI.addExperience(exp)) { 
            	refreshTable(); 
            	clearFields(); 
        	}
            else showDbError("add");
        });
        btnUpdate.addActionListener(e -> {
            if (selectedExpId != -1) {
                Experience exp = buildFromForm(selectedExpId);
                if (exp == null) 
                	return;
                if (expAPI.updateExperience(exp)) { 
                	refreshTable(); 
                	clearFields(); 
            	}
                else 
                	showDbError("update");
            } else {
                JOptionPane.showMessageDialog(this, "Select an experience from the table first.");
            }
        });
        btnDelete.addActionListener(e -> {
            if (selectedExpId != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this experience?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION && expAPI.softDeleteExperience(selectedExpId)) {
                    refreshTable(); clearFields();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select an experience from the table first.");
            }
        });
        btnClear.addActionListener(e -> clearFields());
        return card;
    }

    private JPanel buildTableCard() {
        txtSearch = (JTextField) UI.field(new JTextField());
        JButton btnSearch = UI.ghost("Search");
        JButton btnShowAll = UI.ghost("Show All");

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(UI.label("Search:", UI.BODY_BOLD, UI.TEXT), BorderLayout.WEST);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        JPanel sbtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        sbtns.setOpaque(false);
        sbtns.add(btnSearch); sbtns.add(btnShowAll);
        searchRow.add(sbtns, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Type", "Title", "Organization", "Months"}, 0) {
            public boolean isCellEditable(int r, int c) { 
            	return false; 
        	}
        };
        table = new JTable(tableModel);
        UI.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));

        JPanel card = UI.card("Your Experiences");
        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.add(searchRow, BorderLayout.NORTH);
        inner.add(sp, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) 
                	return;
                selectedExpId = (int) tableModel.getValueAt(row, 0);
                cbType.setSelectedItem(tableModel.getValueAt(row, 1).toString());
                txtTitle.setText(tableModel.getValueAt(row, 2).toString());
                txtCompany.setText(tableModel.getValueAt(row, 3).toString());
                txtDuration.setText(tableModel.getValueAt(row, 4).toString());
            }
        });
        btnSearch.addActionListener(e -> populateTable(expAPI.searchExperiences(currentUser.getUserId(), txtSearch.getText().trim())));
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); refreshTable(); });
        return card;
    }

    private void showDbError(String action) {
        String err = db.DBConnection.getLastError();
        StringBuilder msg = new StringBuilder("Could not " + action + " the experience.\n");
        if (err != null) {
            msg.append("\nDatabase said:\n").append(err);
            if (err.toLowerCase().contains("experience_type") || err.toLowerCase().contains("unknown column")) {
                msg.append("\n\nYour database schema looks out of date. Re-run\n"
                         + "database/careerready_schema.sql to fix this.");
            }
        } else {
            msg.append("\nPlease check your database connection.");
        }
        JOptionPane.showMessageDialog(this, msg.toString(), "Save Failed", JOptionPane.ERROR_MESSAGE);
    }

    private Experience buildFromForm(int id) {
        if (txtTitle.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a title.");
            return null;
        }
        int months;
        try {
            months = Integer.parseInt(txtDuration.getText().trim());
            if (months <= 0)
            	throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of months.");
            return null;
        }
        return new Experience(id, currentUser.getUserId(), cbType.getSelectedItem().toString(), 
        		txtTitle.getText().trim(), txtCompany.getText().trim(), months, txtDesc.getText().trim(), 0);
    }

    private void refreshTable() {
        populateTable(expAPI.getActiveExperiencesByUser(currentUser.getUserId()));
    }

    private void populateTable(List<Experience> list) {
        tableModel.setRowCount(0);
        for (Experience e : list) {
            tableModel.addRow(new Object[]{e.getExperienceId(), e.getExperienceType(), e.getTitle(), e.getCompanyOrganization(), e.getDurationMonths()});
        }
    }

    private void clearFields() {
        selectedExpId = -1;
        cbType.setSelectedIndex(0);
        txtTitle.setText("");
        txtCompany.setText("");
        txtDuration.setText("");
        txtDesc.setText("");
        table.clearSelection();
    }
}
