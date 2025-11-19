import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class LoginPage {
    public static JTextField userField;
    public static JPasswordField passField;
    public static JFrame loginFrame;

    public static void main(String[] args) {
        loginFrame = new JFrame("Inventory Management System - Login");
        loginFrame.setSize(1000, 600);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLayout(null);
        loginFrame.getContentPane().setBackground(new Color(27, 142, 255));

        JLabel title = new JLabel("Login", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setBounds(250, 80, 500, 50);
        loginFrame.add(title);

        userField = new JTextField();
        passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton resetBtn = new JButton("Reset");

        Font font = new Font("SansSerif", Font.PLAIN, 18);
        userField.setFont(font);
        passField.setFont(font);
        loginBtn.setFont(font);
        resetBtn.setFont(font);

        userField.setBounds(300, 180, 400, 45);
        passField.setBounds(300, 250, 400, 45);
        loginBtn.setBounds(300, 320, 180, 50);
        resetBtn.setBounds(520, 320, 180, 50);

        loginFrame.add(userField);
        loginFrame.add(passField);
        loginFrame.add(loginBtn);
        loginFrame.add(resetBtn);

        // Action listeners
        LoginListener listener = new LoginListener();
        loginBtn.addActionListener(listener);
        resetBtn.addActionListener(listener);

        loginFrame.setVisible(true);
    }
}

class LoginListener implements ActionListener {
    String[] validUsers = {"Gaurav Singh Tanwar", "Harsh Bhardwaj", "Admin"};
    String[] validPasswords = {"Gaurav@2003", "Harsh@2004", "admin@0001"};

    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("Login")) {
            String username = LoginPage.userField.getText().trim();
            String password = new String(LoginPage.passField.getPassword()).trim();

            boolean valid = false;
            for (int i = 0; i < validUsers.length; i++) {
                if (validUsers[i].equals(username) && validPasswords[i].equals(password)) {
                    valid = true;
                    break;
                }
            }

            if (valid) {
                JOptionPane.showMessageDialog(LoginPage.loginFrame, "Login successful!");
                LoginPage.loginFrame.dispose(); // Close login window

                // Launch Inventory GUI
                SwingUtilities.invokeLater(() -> new InventoryGUI().setVisible(true));
            } else {
                JOptionPane.showMessageDialog(LoginPage.loginFrame, "Invalid credentials!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                LoginPage.passField.setText("");
            }
        } else {
            LoginPage.userField.setText("");
            LoginPage.passField.setText("");
        }
    }
}
