package easteregg;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.*;

final class CalculatorPanel extends JPanel {
    private final JTextField display = new JTextField(17);
    private final JLabel status = new JLabel();
    private String answer;

    CalculatorPanel() {
        super(new BorderLayout(8, 8));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(display.getFont().deriveFont(Font.PLAIN, 26f));
        display.getAccessibleContext().setAccessibleName("Ekspresi kalkulator");
        display.addActionListener(event -> calculate());
        display.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) { answer = null; }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { answer = null; }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { answer = null; }
        });
        add(display, BorderLayout.NORTH);
        setStatus("Tekan Enter atau = untuk menghitung.");

        JPanel controls = new JPanel(new BorderLayout(6, 6));
        JPanel editing = new JPanel(new GridLayout(1, 2, 6, 6));
        editing.add(button("Bersihkan", () -> {
            display.setText("");
            setStatus("&nbsp;");
        }));
        editing.add(button("Hapus", () -> {
            String text = display.getText();
            if (!text.isEmpty()) {
                display.setText(text.substring(0, text.length() - 1));
            }
        }));
        controls.add(editing, BorderLayout.NORTH);
        JPanel keypad = new JPanel(new GridLayout(4, 4, 6, 6));
        for (String key : new String[]{"7", "8", "9", "÷", "4", "5", "6", "×", "1", "2", "3", "-", "0", ".", "=", "+"}) {
            keypad.add(button(key, () -> press(key)));
        }
        controls.add(keypad, BorderLayout.CENTER);
        add(controls, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    private void press(String key) {
        if ("=".equals(key)) {
            calculate();
            return;
        }
        boolean operator = "+-×÷".contains(key);
        String text = answer == null ? display.getText() : operator ? answer : "";
        display.setText(text + key);
        setStatus("&nbsp;");
        display.requestFocusInWindow();
    }

    private void calculate() {
        if (answer != null) {
            return;
        }
        try {
            double value = EasterEggs.evaluate(display.getText().replace('×', '*').replace('÷', '/'));
            String formatted = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
            display.setText(formatted);
            display.selectAll();
            answer = formatted;
            setStatus("Hasil: " + formatted);
        } catch (IllegalArgumentException ex) {
            setStatus(ex.getMessage());
        }
    }

    private void setStatus(String message) {
        status.setText("<html><body width='330'>" + message + "</body></html>");
    }
}
