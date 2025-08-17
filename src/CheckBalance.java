import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class CheckBalance extends JFrame {
    private String accountNumber;
    private Connection conn;

    public CheckBalance(String accountNumber) {
        this.accountNumber = accountNumber;
        setTitle("Check Balance");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel balanceLabel = new JLabel("Fetching balance...", SwingConstants.CENTER);
        add(balanceLabel, BorderLayout.CENTER);

        try {
            conn = DatabaseHandler.getConnection();
            String query = "SELECT balance FROM accounts WHERE account_number = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, accountNumber);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                balanceLabel.setText("Balance: $" + rs.getDouble("balance"));
            } else {
                balanceLabel.setText("Account Not Found!");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        setVisible(true);
    }
}

