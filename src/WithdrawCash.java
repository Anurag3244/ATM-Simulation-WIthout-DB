import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class WithdrawCash extends JFrame {
    private JTextField amountField;
    private JButton withdrawButton;
    private String accountNumber;
    private Connection conn;

    public WithdrawCash(String accountNumber) {
        this.accountNumber = accountNumber;
        setTitle("Withdraw Cash");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(2, 2));

        JLabel amountLabel = new JLabel("Enter Amount:");
        amountField = new JTextField();
        withdrawButton = new JButton("Withdraw");

        add(amountLabel);
        add(amountField);
        add(withdrawButton);

        withdrawButton.addActionListener(e -> processWithdrawal());

        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/atm_db", "root", "password");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed!");
        }

        setVisible(true);
    }

    private void processWithdrawal() {
        double amount = Double.parseDouble(amountField.getText());

        try {
            // Check balance
            String checkBalanceQuery = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement pst = conn.prepareStatement(checkBalanceQuery);
            pst.setString(1, accountNumber);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");

                if (balance >= amount) {
                    // Deduct amount
                    String updateBalanceQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                    PreparedStatement pstUpdate = conn.prepareStatement(updateBalanceQuery);
                    pstUpdate.setDouble(1, amount);
                    pstUpdate.setString(2, accountNumber);
                    pstUpdate.executeUpdate();

                    // Record Transaction
                    String insertTransactionQuery = "INSERT INTO transactions (account_number, type, amount, timestamp) VALUES (?, 'Withdraw', ?, NOW())";
                    PreparedStatement pstTransaction = conn.prepareStatement(insertTransactionQuery);
                    pstTransaction.setString(1, accountNumber);
                    pstTransaction.setDouble(2, amount);
                    pstTransaction.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Withdrawal Successful!");
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient Balance!");
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

