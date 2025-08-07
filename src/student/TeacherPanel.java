package student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

public class TeacherPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private ClearableTextField nameField, esnField, deptField, emailField, expField, designationField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> columnDropdown, collectionDropdown;
    private boolean highlightingEnabled = false;
    private ClearableTextField belowExpField, aboveExpField;
    private JPanel thresholdPanel;


    public TeacherPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = buildInputPanel();
        JScrollPane scrollPane = buildTable();

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        showTeachers(TeacherDAO.getAllTeachers());
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                       
        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        columnDropdown = new JComboBox<>(new String[]{"Name", "ESN", "Department", "Email", "Experience", "Designation"});
        collectionDropdown = new JComboBox<>(new String[]{"ArrayList", "HashSet", "TreeSet"});
        Font dropdownFont = new Font("SansSerif", Font.PLAIN, 22);
        columnDropdown.setFont(dropdownFont);
        collectionDropdown.setFont(dropdownFont);
        dropdownPanel.add(new JLabel("Column:"));
        dropdownPanel.add(columnDropdown);
        dropdownPanel.add(new JLabel("Collection:"));
        dropdownPanel.add(collectionDropdown);
        panel.add(dropdownPanel);

        panel.add(Box.createVerticalStrut(30));
        
        JPanel fieldsPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        fieldsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        nameField = new ClearableTextField(20);
        esnField = new ClearableTextField(20);
        deptField = new ClearableTextField(20);
        emailField = new ClearableTextField(20);
        expField = new ClearableTextField(20);
        designationField = new ClearableTextField(20);
        

        fieldsPanel.add(new JLabel("Name:"));         fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("ESN:"));          fieldsPanel.add(esnField);
        fieldsPanel.add(new JLabel("Department:"));   fieldsPanel.add(deptField);
        fieldsPanel.add(new JLabel("Email:"));        fieldsPanel.add(emailField);
        fieldsPanel.add(new JLabel("Experience (yrs):")); fieldsPanel.add(expField);
        fieldsPanel.add(new JLabel("Designation:"));   fieldsPanel.add(designationField);
        panel.add(fieldsPanel);

        panel.add(Box.createVerticalStrut(10));
                       
        JButton addBtn = new JButton("Add Teacher");
        JButton viewBtn = new JButton("View All");
        viewBtn.addActionListener(e -> {
            showTeachers(TeacherDAO.getAllTeachers());
            table.setModel(tableModel);
        });
        JButton deleteBtn = new JButton("Delete Selected");
        JButton toggleHighlightBtn = new JButton("Toggle Highlighting");
        toggleHighlightBtn.addActionListener(e -> {
            highlightingEnabled = !highlightingEnabled;
            thresholdPanel.setVisible(highlightingEnabled);
            table.repaint();
        });

        addBtn.addActionListener(e -> addTeacher());
        viewBtn.addActionListener(e -> {
            showTeachers(TeacherDAO.getAllTeachers());
            table.setModel(tableModel);
        });
        deleteBtn.addActionListener(e -> deleteSelected());
        addDropdownListeners();

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 20, 10));
        buttonGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        buttonGrid.add(addBtn);
        buttonGrid.add(viewBtn);
        buttonGrid.add(deleteBtn);
        buttonGrid.add(toggleHighlightBtn);
        panel.add(buttonGrid);
        
        panel.add(Box.createVerticalStrut(10));
        
        belowExpField = new ClearableTextField(5);
        aboveExpField = new ClearableTextField(5);
       
        DocumentListener highlightListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { table.repaint(); }
            @Override
            public void removeUpdate(DocumentEvent e) { table.repaint(); }
            @Override
            public void changedUpdate(DocumentEvent e) { table.repaint(); }
        };
        
        belowExpField.getTextField().getDocument().addDocumentListener(highlightListener);
        aboveExpField.getTextField().getDocument().addDocumentListener(highlightListener);

        JPanel belowGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        belowGroup.add(new JLabel("Below:"));
        belowGroup.add(belowExpField);

        JPanel aboveGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        aboveGroup.add(new JLabel("Above:"));
        aboveGroup.add(aboveExpField);

        thresholdPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        thresholdPanel.add(belowGroup);
        thresholdPanel.add(aboveGroup);
        thresholdPanel.setVisible(false);
        panel.add(thresholdPanel);

        return panel;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(new String[]{"Name", "ESN", "Department", "Email", "Experience", "Designation"}, 0); 
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setDefaultRenderer(Object.class, new ExperienceColorRenderer());
        return new JScrollPane(table);
    }

    private void addTeacher() {
        if (nameField.getText().isEmpty() || esnField.getText().isEmpty() ||
            deptField.getText().isEmpty() || emailField.getText().isEmpty() ||
            expField.getText().isEmpty() || designationField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Insert all details.");
            return;
        }

        try {
            double experience = Double.parseDouble(expField.getText());
            if (experience < 0.0) {
                JOptionPane.showMessageDialog(this, "Experience must be non-negative.");
                return;
            }

            String esn = esnField.getText();
            Teacher t = new Teacher(
                nameField.getText(),
                esn,
                deptField.getText(),
                emailField.getText(),
                experience,
                designationField.getText() 
            );

            if (TeacherDAO.existsByEsn(esn)) {
                int choice = JOptionPane.showConfirmDialog(this,
                    "A teacher with this ESN already exists.\nDo you want to update their details?",
                    "Teacher Exists", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    TeacherDAO.updateTeacher(t);
                    JOptionPane.showMessageDialog(this, "Teacher details updated successfully.");
                } else return;
            } else {
                TeacherDAO.insertTeacher(t);
                JOptionPane.showMessageDialog(this, "Teacher added successfully.");
            }

            showTeachers(TeacherDAO.getAllTeachers());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid experience format.");
        }
    }

    private void deleteSelected() {
        if (table.getModel() != tableModel) {
            JOptionPane.showMessageDialog(this, 
                "Switch to 'View All' mode to delete teachers.", 
                "Invalid Mode", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, 
                "Select at least one teacher to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete selected teacher(s)?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<String> esnToDelete = new ArrayList<>();
            for (int viewRow : selectedRows) {
                int modelRow = table.convertRowIndexToModel(viewRow);
                String esn = (String) tableModel.getValueAt(modelRow, 1);
                esnToDelete.add(esn);
            }

            for (String esn : esnToDelete) {
                TeacherDAO.deleteTeacherByEsn(esn);
            }

            showTeachers(TeacherDAO.getAllTeachers());
        }
    }


    private void showTeachers(List<Teacher> list) {
        tableModel.setRowCount(0);
        for (Teacher t : list) {
            tableModel.addRow(new Object[]{
                t.getName(),
                t.getEsn(),
                t.getDepartment(),
                t.getEmail(),
                String.format("%.1f", t.getExperience()),
                t.getDesignation()
            });
        }
    }
    
    private void updateTableByCollection(String column, String collectionType) {
        List<Teacher> teachers = TeacherDAO.getAllTeachers();

        // Function to extract the selected column's value as Comparable
        java.util.function.Function<Teacher, Comparable<?>> extractor;
        switch (column) {
            case "Experience":
                extractor = t -> t.getExperience();
                break;
            case "Name":
                extractor = t -> t.getName();
                break;
            case "ESN":
                extractor = t -> t.getEsn();
                break;
            case "Department":
                extractor = t -> t.getDepartment();
                break;
            case "Email":
                extractor = t -> t.getEmail();
                break;
            case "Designation":
                extractor = t -> t.getDesignation();
                break;
            default:
                extractor = t -> t.getName();
        }

        List<Teacher> processedList = new ArrayList<>();

        if ("ArrayList".equals(collectionType)) {
            // Show all rows, original order
            processedList.addAll(teachers);
        } else if ("HashSet".equals(collectionType)) {
            // Remove duplicates based on selected column, keep first occurrence, original order
            Set<Object> seen = new HashSet<>();
            for (Teacher t : teachers) {
                Object val = extractor.apply(t);
                if (seen.add(val)) {
                    processedList.add(t);
                }
            }
        } else if ("TreeSet".equals(collectionType)) {
            // Remove duplicates and sort by selected column
            TreeMap<Comparable<?>, Teacher> sortedMap = new TreeMap<>();
            for (Teacher t : teachers) {
                Comparable<?> val = extractor.apply(t);
                if (!sortedMap.containsKey(val)) {
                    sortedMap.put(val, t);
                }
            }
            processedList.addAll(sortedMap.values());
        }

        // Display all columns, but rows are processed as above
        DefaultTableModel collectionModel = new DefaultTableModel(
            new String[]{"Name", "ESN", "Department", "Email", "Experience", "Designation"}, 0);

        for (Teacher t : processedList) {
            collectionModel.addRow(new Object[]{
                t.getName(),
                t.getEsn(),
                t.getDepartment(),
                t.getEmail(),
                String.format("%.1f", t.getExperience()),
                t.getDesignation()
            });
        }
        table.setModel(collectionModel);
    }

    private void addDropdownListeners() {
        ActionListener listener = e -> {
            String selectedColumn = (String) columnDropdown.getSelectedItem();
            String selectedCollection = (String) collectionDropdown.getSelectedItem();
            updateTableByCollection(selectedColumn, selectedCollection);
        };
        
        columnDropdown.addActionListener(listener);
        collectionDropdown.addActionListener(listener);
    }
    
    private class ExperienceColorRenderer extends DefaultTableCellRenderer {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (highlightingEnabled) {
                try {
                    double exp = Double.parseDouble(table.getValueAt(row, 4).toString());
                    double below = belowExpField.getText().isEmpty() ? Double.NaN : Double.parseDouble(belowExpField.getText());
                    double above = aboveExpField.getText().isEmpty() ? Double.NaN : Double.parseDouble(aboveExpField.getText());

                    if (!isSelected) {
                        if (!Double.isNaN(below) && exp < below) {
                            c.setBackground(new Color(255, 102, 102));
                        } else if (!Double.isNaN(above) && exp > above) {
                            c.setBackground(new Color(90, 190, 90));
                        } else {
                            c.setBackground(table.getBackground());
                        }
                    } else {
                        c.setBackground(table.getSelectionBackground());
                    }
                } catch (NumberFormatException e) {
                    c.setBackground(table.getBackground());
                }
            } else {
                c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            }

            return c;
        }
    }

}


