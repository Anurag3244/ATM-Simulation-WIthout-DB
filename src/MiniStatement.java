import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MiniStatement extends JFrame {
    private String accountNumber;
    private JTable table;
    private Connection conn;

    public MiniStatement(String accountNumber) {
        this.accountNumber = accountNumber;
        setTitle("Mini Statement");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {"Transaction ID", "Type", "Amount", "Timestamp"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        conn = DatabaseHandler.getConnection();
        loadTransactions(model);

        setVisible(true);
    }

    private void loadTransactions(DefaultTableModel model) {
        try {
            String query = "SELECT * FROM transactions WHERE account_number = ? ORDER BY timestamp DESC LIMIT 10";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, accountNumber);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("transaction_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("timestamp")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
