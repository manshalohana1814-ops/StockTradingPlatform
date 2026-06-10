import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StockTradingPlatform extends JFrame {

    private JButton buyButton;
    private JButton sellButton;
    private JButton saveButton;

    private java.util.Timer marketTimer;

    private final Color DARK_BG = new Color(28, 28, 40);
    private final Color PURPLE = new Color(128, 90, 213);
    private final Color GREEN = new Color(34, 197, 94);
    private final Color RED = new Color(239, 68, 68);

    private double balance = 10000.0;

    private HashMap<String, Integer> portfolio = new HashMap<>();
    private ArrayList<String> transactionHistory = new ArrayList<>();

    private JLabel balanceLabel;
    private JTextArea portfolioArea;
    private JTextArea historyArea;
    private JTable marketTable;
    private DefaultTableModel model;

    class Stock {
        String symbol;
        double price;

        Stock(String symbol, double price) {
            this.symbol = symbol;
            this.price = price;
        }
    }

    Stock[] stocks = {
            new Stock("AAPL", 185),
            new Stock("GOOGL", 142),
            new Stock("AMZN", 176),
            new Stock("TSLA", 225),
            new Stock("NVDA", 980),
            new Stock("META", 620),
            new Stock("MSFT", 470)
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StockTradingPlatform::showLoginScreen);
    }

    public static void showLoginScreen() {

        JFrame loginFrame = new JFrame("Premium Login");
        loginFrame.setSize(450, 550);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(28, 28, 40));

        JLabel title = new JLabel("Stock Trading Platform");
        title.setBounds(40, 40, 400, 50);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(236, 72, 153));
        panel.add(title);

        JLabel icon = new JLabel("👤");
        icon.setBounds(185, 130, 100, 60);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        panel.add(icon);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(55, 220, 120, 30);
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(55, 255, 330, 45);
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(55, 320, 120, 30);
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(55, 355, 330, 45);
        panel.add(passwordField);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(110, 430, 220, 50);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginButton.setBackground(new Color(236, 72, 153));
        loginButton.setForeground(Color.WHITE);
        panel.add(loginButton);

        loginButton.addActionListener(e -> {

            if (usernameField.getText().equals("admin")
                    && String.valueOf(passwordField.getPassword()).equals("1234")) {

                loginFrame.dispose();
                new StockTradingPlatform().createDashboard();

            } else {
                JOptionPane.showMessageDialog(loginFrame,
                        "Invalid Username or Password!");
            }
        });

        loginFrame.add(panel);
        loginFrame.setVisible(true);
    }

    public void createDashboard() {

        setTitle("Stock Trading Platform");
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DARK_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PURPLE);
        header.setPreferredSize(new Dimension(100, 80));

        JLabel heading = new JLabel("📈 STOCK TRADING DASHBOARD", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        header.add(heading, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Stock", "Price"}, 0);

        for (Stock s : stocks) {
            model.addRow(new Object[]{s.symbol, s.price});
        }

        marketTable = new JTable(model);

        JScrollPane marketScroll = new JScrollPane(marketTable);

        portfolioArea = new JTextArea();
        historyArea = new JTextArea();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Market", marketScroll);
        tabs.addTab("Portfolio", new JScrollPane(portfolioArea));
        tabs.addTab("History", new JScrollPane(historyArea));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(DARK_BG);
        center.add(tabs, BorderLayout.CENTER);

        mainPanel.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel();

        buyButton = new JButton("BUY");
        sellButton = new JButton("SELL");
        saveButton = new JButton("SAVE");

        styleButton(buyButton, GREEN);
        styleButton(sellButton, RED);
        styleButton(saveButton, PURPLE);

        balanceLabel = new JLabel("Balance: $" + balance);
        balanceLabel.setForeground(Color.WHITE);

        footer.add(buyButton);
        footer.add(sellButton);
        footer.add(saveButton);
        footer.add(balanceLabel);

        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);

        buyButton.addActionListener(e -> buyStock());
        sellButton.addActionListener(e -> sellStock());
        saveButton.addActionListener(e -> saveData());

        startMarketSimulation();
        updatePortfolio();
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private void buyStock() {

        int row = marketTable.getSelectedRow();
        if (row == -1) return;

        Stock s = stocks[row];

        if (balance >= s.price) {
            balance -= s.price;

            portfolio.put(s.symbol,
                    portfolio.getOrDefault(s.symbol, 0) + 1);

            transactionHistory.add("BOUGHT " + s.symbol);

            updatePortfolio();
        }
    }

    private void sellStock() {

        int row = marketTable.getSelectedRow();
        if (row == -1) return;

        Stock s = stocks[row];

        int qty = portfolio.getOrDefault(s.symbol, 0);

        if (qty > 0) {
            balance += s.price;
            portfolio.put(s.symbol, qty - 1);

            transactionHistory.add("SOLD " + s.symbol);

            updatePortfolio();
        }
    }

    private void saveData() {
        try {
            PrintWriter w = new PrintWriter("Transactions.txt");
            for (String t : transactionHistory) w.println(t);
            w.close();
        } catch (Exception ignored) {}
    }

    private void startMarketSimulation() {

        marketTimer = new java.util.Timer();

        marketTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {

                SwingUtilities.invokeLater(() -> {

                    Random r = new Random();

                    for (int i = 0; i < stocks.length; i++) {

                        stocks[i].price += r.nextInt(21) - 10;

                        if (stocks[i].price < 50)
                            stocks[i].price = 50;

                        model.setValueAt(stocks[i].price, i, 1);
                    }
                });
            }
        }, 5000, 5000);
    }

    private void updatePortfolio() {

        StringBuilder sb = new StringBuilder();

        for (String s : portfolio.keySet()) {
            sb.append(s).append(": ").append(portfolio.get(s)).append("\n");
        }

        portfolioArea.setText(sb.toString());

        balanceLabel.setText("Balance: $" + balance);

        StringBuilder h = new StringBuilder();
        for (String t : transactionHistory) h.append(t).append("\n");

        historyArea.setText(h.toString());
    }
}