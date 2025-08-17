import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ATMLogin extends JFrame {
    private JTextField accountField;
    private JPasswordField pinField;
    private JButton loginButton;
    private Connection conn;

    public ATMLogin() {
        setTitle("ATM Login");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2));

        JLabel accountLabel = new JLabel("Account Number:");
        accountField = new JTextField();
        JLabel pinLabel = new JLabel("PIN:");
        pinField = new JPasswordField();
        loginButton = new JButton("Login");

        add(accountLabel);
        add(accountField);
        add(pinLabel);
        add(pinField);
        add(loginButton);

        loginButton.addActionListener(e -> authenticateUser());

        // Database Connection
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm_db", "root", "1234");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed!");
        }

        setVisible(true);
    }

    private void authenticateUser() {
        String accountNumber = accountField.getText();
        String pin = new String(pinField.getPassword());

        try {
            String query = "SELECT * FROM users WHERE account_number = ? AND pin = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, accountNumber);
            pst.setString(2, pin);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new ATMDashboard(accountNumber).setVisible(true);
                this.dispose(); // Close login window
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }


    public static void main(String[] args) {
        new ATMLogin();

    }
}

