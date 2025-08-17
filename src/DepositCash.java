import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DepositCash extends JFrame {
    private JTextField amountField;
    private JButton depositButton;
    private String accountNumber;
    private Connection conn;

    public DepositCash(String accountNumber) {
        this.accountNumber = accountNumber;
        setTitle("Deposit Cash");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(2, 2));

        JLabel amountLabel = new JLabel("Enter Amount:");
        amountField = new JTextField();
        depositButton = new JButton("Deposit");

        add(amountLabel);
        add(amountField);
        add(depositButton);

        depositButton.addActionListener(e -> processDeposit());

        conn = DatabaseHandler.getConnection();

        setVisible(true);
    }

    private void processDeposit() {
        double amount = Double.parseDouble(amountField.getText());

        try {
            String updateBalanceQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement pstUpdate = conn.prepareStatement(updateBalanceQuery);
            pstUpdate.setDouble(1, amount);
            pstUpdate.setString(2, accountNumber);
            pstUpdate.executeUpdate();

            String insertTransactionQuery = "INSERT INTO transactions (account_number, type, amount, timestamp) VALUES (?, 'Deposit', ?, NOW())";
            PreparedStatement pstTransaction = conn.prepareStatement(insertTransactionQuery);
            pstTransaction.setString(1, accountNumber);
            pstTransaction.setDouble(2, amount);
            pstTransaction.executeUpdate();

            JOptionPane.showMessageDialog(this, "Deposit Successful!");
            this.dispose();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}

