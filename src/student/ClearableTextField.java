package student;

import javax.swing.*;
import java.awt.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ClearableTextField extends JPanel {
	private static final long serialVersionUID = 1L;
	private JTextField textField;
    private JButton clearButton;

    public ClearableTextField(int columns) {
        setLayout(new OverlayLayout(this));
        setOpaque(false);

        textField = new JTextField(columns);
        textField.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        clearButton = new JButton();
        
        
        ImageIcon clearIcon = new ImageIcon(getClass().getResource("/resources/icons/clear.png"));
        clearIcon = new ImageIcon(clearIcon.getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH));
        clearButton.setIcon(clearIcon);
        clearButton.setOpaque(false);
        clearButton.setContentAreaFilled(false);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearButton.setVisible(false);
        clearButton.setFocusable(false); 
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BorderLayout());
        buttonPanel.add(Box.createHorizontalGlue(), BorderLayout.CENTER);
        buttonPanel.add(clearButton, BorderLayout.EAST);
        buttonPanel.setFocusable(false);
        buttonPanel.setOpaque(false);
        buttonPanel.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));


        add(buttonPanel);
        add(textField);

        textField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
            private void update() {
                clearButton.setVisible(!textField.getText().isEmpty());
            }
        });

        clearButton.addActionListener(e -> {
            textField.setText("");
            textField.requestFocusInWindow(); 
        });

    }

    public String getText() { return textField.getText(); }
    public void setText(String text) { textField.setText(text); }
    public JTextField getTextField() { return textField; }
}
