import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class App {
    private final DefaultTableModel tableModel;
    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField phoneField;
    private final JButton saveButton;
    private JTable contactTable;
    private int editingRow = -1;

    public App() {
        tableModel = new DefaultTableModel(
                new String[]{"Name", "Email", "Phone"},
                0
        );

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        phoneField = new JTextField(20);
        saveButton = new JButton("Add to List");
        saveButton.addActionListener(e -> saveContact());

        JFrame frame = new JFrame("Contact Form");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        frame.add(createFormPanel(), BorderLayout.NORTH);
        frame.add(createTablePanel(), BorderLayout.CENTER);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Input Contact"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(phoneField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        panel.add(saveButton, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        contactTable = new JTable(tableModel);
        contactTable.setRowHeight(24);
        contactTable.getTableHeader().setReorderingAllowed(false);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedContact());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedContact());

        JScrollPane scrollPane = new JScrollPane(contactTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Contact List"));
        scrollPane.setPreferredSize(new Dimension(500, 200));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void saveContact() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Please fill in Name, Email, and Phone.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (editingRow >= 0) {
            tableModel.setValueAt(name, editingRow, 0);
            tableModel.setValueAt(email, editingRow, 1);
            tableModel.setValueAt(phone, editingRow, 2);
            editingRow = -1;
            saveButton.setText("Add to List");
        } else {
            tableModel.addRow(new Object[]{name, email, phone});
        }

        clearForm();
    }

    private void editSelectedContact() {
        int selectedRow = contactTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "Please select a contact to edit.",
                    "Edit Contact",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        editingRow = selectedRow;
        nameField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 0)));
        emailField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 1)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
        saveButton.setText("Update Contact");
        nameField.requestFocus();
    }

    private void deleteSelectedContact() {
        int selectedRow = contactTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "Please select a contact to delete.",
                    "Delete Contact",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                null,
                "Delete the selected contact?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        tableModel.removeRow(selectedRow);
        if (editingRow == selectedRow) {
            editingRow = -1;
            clearForm();
            saveButton.setText("Add to List");
        } else if (editingRow > selectedRow) {
            editingRow--;
        }
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        nameField.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::new);
    }
}
