package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.User;
import model.Certification;
import api.CertificationAPI;
import java.awt.event.*;
import java.util.List;

public class CertificationForm extends JFrame {
    private User currentUser;
    private CertificationAPI certAPI = new CertificationAPI();
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtCertName, txtIssueDate, txtSearch;
    private int selectedCertId = -1;

    public CertificationForm(User user) {
        this.currentUser = user;
        setTitle("Manage Certifications - " + currentUser.getFullName());
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        add(UI.headerBar("Manage Certifications", "Track the professional certifications you have earned"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 18, 16, 18));
        body.add(buildFormCard(), BorderLayout.WEST);
        body.add(buildTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildFormCard() {
        txtCertName = new JTextField();
        txtCertName.setToolTipText("e.g. AWS Cloud Practitioner, Cisco CCNA");
        txtIssueDate = new JTextField();
        txtIssueDate.setToolTipText("e.g. 2026-05");

        JPanel form = UI.formPanel();
        UI.addRow(form, 0, "Certification", txtCertName);
        UI.addRow(form, 1, "Issue Date", txtIssueDate);

        JButton btnAdd = UI.primary("Add");
        JButton btnUpdate = UI.ghost("Update");
        JButton btnDelete = UI.danger("Delete");
        JButton btnClear = UI.ghost("Clear");
        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnAdd); 
        buttons.add(btnUpdate);
        buttons.add(btnDelete); 
        buttons.add(btnClear);

        JPanel card = UI.card("Add / Edit Certification");
        card.setPreferredSize(new Dimension(290, 0));
        JPanel inner = new JPanel(new BorderLayout(0, 14));
        inner.setOpaque(false);
        inner.add(form, BorderLayout.NORTH);
        inner.add(buttons, BorderLayout.CENTER);
        inner.add(UI.muted("Tip: 2+ certifications boosts your readiness score."), BorderLayout.SOUTH);
        card.add(inner, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            if (txtCertName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a certification name.");
                return;
            }
            Certification c = new Certification(0, currentUser.getUserId(), txtCertName.getText().trim(), txtIssueDate.getText().trim(), 0);
            if (certAPI.addCertification(c)) {
                refreshTable(); clearFields();
            } else {
                String err = db.DBConnection.getLastError();
                JOptionPane.showMessageDialog(this, "Could not add certification." + (err != null ? "\n" + err : ""), "Save Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnUpdate.addActionListener(e -> {
            if (selectedCertId != -1) {
                Certification c = new Certification(selectedCertId, currentUser.getUserId(), txtCertName.getText().trim(), txtIssueDate.getText().trim(), 0);
                if (certAPI.updateCertification(c)) {
                    refreshTable();
                    clearFields();
                } else {
                    String err = db.DBConnection.getLastError();
                    JOptionPane.showMessageDialog(this, "Could not update certification." + (err != null ? "\n" + err : ""), "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a certification from the table first.");
            }
        });
        btnDelete.addActionListener(e -> {
            if (selectedCertId != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Delete this certification?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION && certAPI.softDeleteCertification(selectedCertId)) {
                    refreshTable(); clearFields();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a certification from the table first.");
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

        tableModel = new DefaultTableModel(new Object[]{"ID", "Certification", "Issue Date"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UI.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));

        JPanel card = UI.card("Your Certifications");
        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.add(searchRow, BorderLayout.NORTH);
        inner.add(sp, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> populateTable(certAPI.searchCertifications(currentUser.getUserId(), txtSearch.getText().trim())));
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); refreshTable(); });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) 
                	return;
                selectedCertId = (int) tableModel.getValueAt(row, 0);
                txtCertName.setText(tableModel.getValueAt(row, 1).toString());
                txtIssueDate.setText(tableModel.getValueAt(row, 2).toString());
            }
        });
        return card;
    }

    private void refreshTable() {
        populateTable(certAPI.getActiveCertificationsByUser(currentUser.getUserId()));
    }

    private void populateTable(List<Certification> list) {
        tableModel.setRowCount(0);
        for (Certification c : list) {
            tableModel.addRow(new Object[]{c.getCertId(), c.getCertName(), c.getIssueDate()});
        }
    }

    private void clearFields() {
        selectedCertId = -1;
        txtCertName.setText("");
        txtIssueDate.setText("");
        table.clearSelection();
    }
}
