package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.User;
import model.Skill;
import api.SkillAPI;
import api.CareerProfileAPI;
import util.CareerAnalyzer;
import java.awt.event.*;
import java.util.List;

public class SkillForm extends JFrame {
    private static final String[] LEVELS = {
        "1 - Beginner", "2 - Basic", "3 - Intermediate", "4 - Advanced", "5 - Expert"
    };

    private User currentUser;
    private SkillAPI skillAPI = new SkillAPI();
    private JTable table;
    private DefaultTableModel tableModel;

    private final String[] skillCatalog =
        CareerAnalyzer.skillCatalog(new CareerProfileAPI().getAllProfiles());

    private JComboBox<String> cbSkillName, cbProficiency;
    private JTextField txtSearch;
    private int selectedSkillId = -1;

    public SkillForm(User user) {
        this.currentUser = user;
        setTitle("Manage Skills - " + currentUser.getFullName());
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        add(UI.headerBar("Manage Skills", "Select a skill and rate your proficiency (1-5)"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 18, 16, 18));
        body.add(buildFormCard(), BorderLayout.WEST);
        body.add(buildTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildFormCard() {
        cbSkillName = new JComboBox<>(skillCatalog);
        cbProficiency = new JComboBox<>(LEVELS);

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, "Skill", cbSkillName);
        UI.addRow(form, 1, "Proficiency", cbProficiency);

        JButton btnAdd = UI.primary("Add");
        JButton btnUpdate = UI.ghost("Update");
        JButton btnDelete = UI.danger("Delete");
        JButton btnClear = UI.ghost("Clear");
        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnAdd); buttons.add(btnUpdate);
        buttons.add(btnDelete); buttons.add(btnClear);

        JPanel card = UI.card("Add / Edit Skill");
        card.setPreferredSize(new Dimension(280, 0));
        JPanel inner = new JPanel(new BorderLayout(0, 14));
        inner.setOpaque(false);
        inner.add(form, BorderLayout.NORTH);
        inner.add(buttons, BorderLayout.CENTER);
        JLabel tip = UI.muted("Tip: click a row to edit it.");
        inner.add(tip, BorderLayout.SOUTH);
        card.add(inner, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            Skill s = new Skill(0, currentUser.getUserId(), (String) cbSkillName.getSelectedItem(), cbProficiency.getSelectedIndex() + 1, 0);
            if (skillAPI.addSkill(s)) {
                refreshTable();
                clearFields();
            } else {
                String err = db.DBConnection.getLastError();
                JOptionPane.showMessageDialog(this, "Could not add skill." + (err != null ? "\n" + err : ""), "Save Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnUpdate.addActionListener(e -> {
            if (selectedSkillId != -1) {
                Skill s = new Skill(selectedSkillId, currentUser.getUserId(), (String) cbSkillName.getSelectedItem(), cbProficiency.getSelectedIndex() + 1, 0);
                if (skillAPI.updateSkill(s)) {
                    refreshTable();
                    clearFields();
                } else {
                    String err = db.DBConnection.getLastError();
                    JOptionPane.showMessageDialog(this, "Could not update skill." + (err != null ? "\n" + err : ""), "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a skill from the table first.");
            }
        });
        btnDelete.addActionListener(e -> {
            if (selectedSkillId != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this skill?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION && skillAPI.softDeleteSkill(selectedSkillId)) {
                    refreshTable(); 
                    clearFields();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a skill from the table first.");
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

        tableModel = new DefaultTableModel(new Object[]{"ID", "Skill Name", "Proficiency"}, 0) {
            public boolean isCellEditable(int r, int c) { 
            	return false; 
        	}
        };
        table = new JTable(tableModel);
        UI.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));

        JPanel card = UI.card("Your Skills");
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
                selectedSkillId = (int) tableModel.getValueAt(row, 0);
                cbSkillName.setSelectedItem(tableModel.getValueAt(row, 1).toString());
                int level = (int) tableModel.getValueAt(row, 2);
                cbProficiency.setSelectedIndex(Math.max(0, Math.min(level - 1, LEVELS.length - 1)));
            }
        });
        btnSearch.addActionListener(e ->
            populateTable(skillAPI.searchSkills(currentUser.getUserId(), txtSearch.getText().trim())));
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); refreshTable(); });
        return card;
    }

    private void refreshTable() {
        populateTable(skillAPI.getActiveSkillsByUser(currentUser.getUserId()));
    }

    private void populateTable(List<Skill> checklist) {
        tableModel.setRowCount(0);
        for (Skill s : checklist) {
            tableModel.addRow(new Object[]{s.getSkillId(), s.getSkillName(), s.getProficiencyLevel()});
        }
    }

    private void clearFields() {
        selectedSkillId = -1;
        cbSkillName.setSelectedIndex(0);
        cbProficiency.setSelectedIndex(0);
        table.clearSelection();
    }
}
