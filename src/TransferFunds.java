import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class TransferFunds extends JFrame {
    private JTextField receiverField, amountField;
    private JButton transferButton;
    private String senderAccount;
    private Connection conn;

    public TransferFunds(String senderAccount) {
        this.senderAccount = senderAccount;
        setTitle("Transfer Funds");
        setSize(300, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(3, 2));

        JLabel receiverLabel = new JLabel("Receiver Account:");
        receiverField = new JTextField();
        JLabel amountLabel = new JLabel("Amount:");
        amountField = new JTextField();
        transferButton = new JButton("Transfer");

        add(receiverLabel);
        add(receiverField);
        add(amountLabel);
        add(amountField);
        add(transferButton);

        transferButton.addActionListener(e -> processTransfer());

        conn = DatabaseHandler.getConnection();
        setVisible(true);
    }

    private void processTransfer() {
        String receiverAccount = receiverField.getText();
        double amount = Double.parseDouble(amountField.getText());

        try {
            conn.setAutoCommit(false);

            // Check sender balance
            String checkBalanceQuery = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement pstCheck = conn.prepareStatement(checkBalanceQuery);
            pstCheck.setString(1, senderAccount);
            ResultSet rs = pstCheck.executeQuery();

            if (rs.next() && rs.getDouble("balance") >= amount) {
                // Deduct from sender
                String deductQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                PreparedStatement pstDeduct = conn.prepareStatement(deductQuery);
                pstDeduct.setDouble(1, amount);
                pstDeduct.setString(2, senderAccount);
                pstDeduct.executeUpdate();

                // Add to receiver
                String addQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
                PreparedStatement pstAdd = conn.prepareStatement(addQuery);
                pstAdd.setDouble(1, amount);
                pstAdd.setString(2, receiverAccount);
                pstAdd.executeUpdate();

                // Insert transaction records
                String insertTransactionQuery = "INSERT INTO transactions (account_number, type, amount, timestamp) VALUES (?, 'Transfer', ?, NOW())";
                PreparedStatement pstTransaction = conn.prepareStatement(insertTransactionQuery);
                pstTransaction.setString(1, senderAccount);
                pstTransaction.setDouble(2, amount);
                pstTransaction.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Transfer Successful!");
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Insufficient Balance!");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            try { conn.rollback(); } catch (SQLException ignored) {}
        }
    }
}
