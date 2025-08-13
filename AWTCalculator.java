import java.awt.*;
import java.awt.event.*;

public class AWTCalculator extends Frame implements ActionListener {
    TextField tf1, tf2, tf3;
    Button add, sub, mul, div;

    AWTCalculator() {
        tf1 = new TextField(); tf1.setBounds(50, 50, 150, 20);
        tf2 = new TextField(); tf2.setBounds(50, 80, 150, 20);
        tf3 = new TextField(); tf3.setBounds(50, 110, 150, 20);

        add = new Button("Add"); add.setBounds(50, 150, 60, 30);
        sub = new Button("Sub"); sub.setBounds(120, 150, 60, 30);
        mul = new Button("Mul"); mul.setBounds(190, 150, 60, 30);
        div = new Button("Div"); div.setBounds(260, 150, 60, 30);

        add.addActionListener(this);
        sub.addActionListener(this);
        mul.addActionListener(this);
        div.addActionListener(this);

        add(tf1); add(tf2); add(tf3);
        add(add); add(sub); add(mul); add(div);

        setSize(400, 250);
        setLayout(null);
        setVisible(true);

        // Window close handler
        addWindowListener(new WindowAdapter() {
            public void windowClosing (WindowEvent e) {
                dispose();
            }
        });
    }

    public void actionPerformed(ActionEvent e) {
        try {
            int a = Integer.parseInt(tf1.getText());
            int b = Integer.parseInt(tf2.getText());
            if (e.getSource() == add) {
                tf3.setText(String.valueOf(a + b));
            } else if (e.getSource() == sub) {
                tf3.setText(String.valueOf(a - b));
            } else if (e.getSource() == mul) {
                tf3.setText(String.valueOf(a * b));
            } else if (e.getSource() == div) {
                if (b != 0) {
                    tf3.setText(String.valueOf((float) a / b));
                } else {
                    tf3.setText("Divide by 0 Error");
                }
            }
        } catch (NumberFormatException ex) {
            tf3.setText("Invalid Input");
        }
    }

    public static void main(String[] args) {
        new AWTCalculator();
    }
}