import javax.swing.*;
import java.awt.*;

public class ATMDashboard extends JFrame {
    private String accountNumber;

    public ATMDashboard(String accountNumber) {
        this.accountNumber = accountNumber;
        setTitle("ATM Dashboard");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2));

        JButton checkBalance = new JButton("Check Balance");
        JButton withdraw = new JButton("Withdraw");
        JButton deposit = new JButton("Deposit");
        JButton transfer = new JButton("Transfer");
        JButton miniStatement = new JButton("Mini Statement");
        JButton logout = new JButton("Logout");

        add(checkBalance);
        add(withdraw);
        add(deposit);
        add(transfer);
        add(miniStatement);
        add(logout);

        checkBalance.addActionListener(e -> new CheckBalance(accountNumber));
        withdraw.addActionListener(e -> new WithdrawCash(accountNumber));
        deposit.addActionListener(e -> new DepositCash(accountNumber));
        transfer.addActionListener(e -> new TransferFunds(accountNumber));
        miniStatement.addActionListener(e -> new MiniStatement(accountNumber));
        logout.addActionListener(e -> {
            new ATMLogin().setVisible(true);
            this.dispose();
        });

        setVisible(true);
    }
}

