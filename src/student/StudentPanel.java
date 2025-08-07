package student;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class StudentPanel extends JPanel {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ClearableTextField nameField, rollField, deptField, emailField, cgpaField;
    private JTable table;
    private DefaultTableModel tableModel;
    private boolean isNameAsc = true;
    private boolean isCgpaAsc = true;
    private boolean highlightingEnabled = false;
    private ClearableTextField belowCgpaField, aboveCgpaField;
    private JPanel thresholdPanel;
    private ImageIcon upArrowIcon, downArrowIcon;

    public StudentPanel() {
        setLayout(new BorderLayout(10, 10));
        initIcons();
        JPanel inputPanel = buildInputPanel();
        JScrollPane scrollPane = buildTable();

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        showStudents(StudentDAO.getAllStudents());
    }

    private void initIcons() {
        upArrowIcon = new ImageIcon(getClass().getResource("/resources/icons/up-arrow.png"));
        downArrowIcon = new ImageIcon(getClass().getResource("/resources/icons/down-arrow.png"));
        upArrowIcon = new ImageIcon(upArrowIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH));
        downArrowIcon = new ImageIcon(downArrowIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH));
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        nameField = new ClearableTextField(20);
        rollField = new ClearableTextField(20);
        deptField = new ClearableTextField(20);
        emailField = new ClearableTextField(20);
        cgpaField = new ClearableTextField(20);

        JButton addBtn = new JButton("Add Student");
        JButton viewBtn = new JButton("View All");
        JButton deleteBtn = new JButton("Delete Selected");

        JButton sortNameBtn = new JButton("Sort by Name", upArrowIcon);
        JButton sortCgpaBtn = new JButton("Sort by CGPA", upArrowIcon);
        JButton toggleHighlightBtn = new JButton("Toggle Highlighting");

        thresholdPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        
        JPanel belowGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        belowCgpaField = new ClearableTextField(5);
        belowGroup.add(new JLabel("Below:"));
        belowGroup.add(belowCgpaField);

        JPanel aboveGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        aboveCgpaField = new ClearableTextField(5);
        aboveGroup.add(new JLabel("Above:"));
        aboveGroup.add(aboveCgpaField);
        
       
        DocumentListener highlightListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { table.repaint(); }
            @Override
            public void removeUpdate(DocumentEvent e) { table.repaint(); }
            @Override
            public void changedUpdate(DocumentEvent e) { table.repaint(); }
        };
        
        belowCgpaField.getTextField().getDocument().addDocumentListener(highlightListener);
        aboveCgpaField.getTextField().getDocument().addDocumentListener(highlightListener);

        thresholdPanel.add(belowGroup);
        thresholdPanel.add(aboveGroup);
        thresholdPanel.setVisible(false);

        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("USN:")); panel.add(rollField);
        panel.add(new JLabel("Department:")); panel.add(deptField);
        panel.add(new JLabel("Email:")); panel.add(emailField);
        panel.add(new JLabel("CGPA:")); panel.add(cgpaField);

        panel.add(addBtn); panel.add(viewBtn);
        panel.add(deleteBtn); panel.add(toggleHighlightBtn);
        panel.add(sortCgpaBtn); panel.add(sortNameBtn);
        JButton jb = new JButton();
        jb.setVisible(false);
        panel.add(jb);
        panel.add(thresholdPanel);

        addBtn.addActionListener(e -> addStudent());
        viewBtn.addActionListener(e -> showStudents(StudentDAO.getAllStudents()));
        deleteBtn.addActionListener(e -> deleteSelected());
        sortNameBtn.addActionListener(e -> {
            List<Student> sorted = StudentDAO.getAllStudents();
            if (isNameAsc) {
                sorted.sort(Comparator.comparing(Student::getName));
                sortNameBtn.setIcon(upArrowIcon);
            } else {
                sorted.sort(Comparator.comparing(Student::getName).reversed());
                sortNameBtn.setIcon(downArrowIcon);
            }
            isNameAsc = !isNameAsc;
            showStudents(sorted);
        });
        sortCgpaBtn.addActionListener(e -> {
            List<Student> sorted = StudentDAO.getAllStudents();
            if (isCgpaAsc) {
                sorted.sort(Comparator.comparingDouble(Student::getCgpa));
                sortCgpaBtn.setIcon(upArrowIcon);
            } else {
                sorted.sort(Comparator.comparingDouble(Student::getCgpa).reversed());
                sortCgpaBtn.setIcon(downArrowIcon);
            }
            isCgpaAsc = !isCgpaAsc;
            showStudents(sorted);
        });
        toggleHighlightBtn.addActionListener(e -> {
            highlightingEnabled = !highlightingEnabled;
            thresholdPanel.setVisible(highlightingEnabled);
            table.repaint();
        });

        return panel;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(new String[]{"Name", "Roll No", "Department", "Email", "CGPA"}, 0);
        table = new JTable(tableModel);
        table.setDefaultRenderer(Object.class, new CGPAColorRenderer());
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        return new JScrollPane(table);
    }

    private void addStudent() {
        if (nameField.getText().isEmpty() || rollField.getText().isEmpty() ||
            deptField.getText().isEmpty() || emailField.getText().isEmpty() ||
            cgpaField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Insert all details.");
            return;
        }

        try {
            double cgpa = Double.parseDouble(cgpaField.getText());
            if (cgpa < 0.0 || cgpa > 10.0) {
                JOptionPane.showMessageDialog(this, "CGPA must be between 0.0 and 10.0.");
                return;
            }

            String rollNo = rollField.getText();
            Student s = new Student(
                nameField.getText(),
                rollNo,
                deptField.getText(),
                emailField.getText(),
                cgpa
            );

            if (StudentDAO.existsByRollNo(rollNo)) {
                int choice = JOptionPane.showConfirmDialog(this,
                    "A student with this USN already exists.\nDo you want to update their details?",
                    "Student Exists", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    StudentDAO.updateStudent(s);
                    JOptionPane.showMessageDialog(this, "Student details updated successfully.");
                } else return;
            } else {
                StudentDAO.insertStudent(s);
                JOptionPane.showMessageDialog(this, "Student added successfully.");
            }

            showStudents(StudentDAO.getAllStudents());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid CGPA format.");
        }
    }

    private void deleteSelected() {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select at least one student to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete the selected student(s)?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<String> rollNumbersToDelete = new ArrayList<>();
            for (int row : selectedRows) {
                String rollNo = (String) tableModel.getValueAt(row, 1);
                rollNumbersToDelete.add(rollNo);
            }

            for (String rollNo : rollNumbersToDelete) {
                StudentDAO.deleteStudentByRollNo(rollNo);
            }

            showStudents(StudentDAO.getAllStudents());
        }
    }

    private void showStudents(List<Student> list) {
        tableModel.setRowCount(0);
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                s.getName(),
                s.getRollNo(),
                s.getDepartment(),
                s.getEmail(),
                String.format("%.2f", s.getCgpa())
            });
        }
    }

    private class CGPAColorRenderer extends DefaultTableCellRenderer {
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
                    double cgpa = Double.parseDouble(table.getValueAt(row, 4).toString());
                    double below = belowCgpaField.getText().isEmpty() ? Double.NaN : Double.parseDouble(belowCgpaField.getText());
                    double above = aboveCgpaField.getText().isEmpty() ? Double.NaN : Double.parseDouble(aboveCgpaField.getText());

                    if (!isSelected) {
                        if (!Double.isNaN(below) && cgpa < below) {
                            c.setBackground(new Color(255, 102, 102));
                        } else if (!Double.isNaN(above) && cgpa > above) {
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
