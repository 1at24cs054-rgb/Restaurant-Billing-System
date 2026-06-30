package ui;

import model.Bill;
import service.BillingService;
import util.CurrencyUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ViewBillsFrame extends JFrame {
    private final BillingService billingService = new BillingService();
    private final JTable billsTable = new JTable();
    private final JTextField searchField = new JTextField();
    private final Dashboard dashboard;

    public ViewBillsFrame(Dashboard dashboard) {
        this.dashboard = dashboard;
        setTitle("View Bills - The Paladar");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        initUI();
        loadBills();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBorder(new EmptyBorder(20, 20, 20, 20));
        main.setBackground(UITheme.BG_DARK);

        // Header Panel
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setBackground(UITheme.BG_DARK);
        
        JLabel titleLabel = new JLabel("Transaction History");
        titleLabel.setFont(UITheme.FONT_H1);
        titleLabel.setForeground(UITheme.TEXT_WHITE);
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel(new BorderLayout(10, 10));
        actionPanel.setBackground(UITheme.BG_DARK);
        
        JButton backBtn = new JButton("🔙 Back");
        UITheme.styleSecondaryButton(backBtn);
        backBtn.setPreferredSize(new Dimension(100, 35));
        backBtn.addActionListener(e -> { dispose(); dashboard.setVisible(true); });
        
        actionPanel.add(backBtn, BorderLayout.WEST);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        searchPanel.setBackground(UITheme.BG_DARK);
        JLabel searchIcon = new JLabel("Search:");
        searchIcon.setForeground(UITheme.TEXT_MUTED);
        searchIcon.setFont(UITheme.FONT_BODY);
        
        searchField.setPreferredSize(new Dimension(250, 35));
        searchField.setBackground(UITheme.BG_SECONDARY);
        searchField.setForeground(UITheme.TEXT_WHITE);
        searchField.setCaretColor(UITheme.TEXT_WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        searchField.addActionListener(e -> loadBills());
        
        searchPanel.add(searchIcon);
        searchPanel.add(searchField);
        actionPanel.add(searchPanel, BorderLayout.CENTER);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setBackground(UITheme.BG_DARK);
        
        JButton viewBtn = new JButton("View Receipt");
        UITheme.styleSecondaryButton(viewBtn);
        viewBtn.setPreferredSize(new Dimension(120, 35));
        viewBtn.addActionListener(e -> viewSelectedReceipt());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(UITheme.ERROR_COLOR);
        deleteBtn.setForeground(UITheme.TEXT_WHITE);
        deleteBtn.setFont(UITheme.FONT_BODY_BOLD);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setPreferredSize(new Dimension(100, 35));
        deleteBtn.addActionListener(e -> deleteSelectedBill());
        
        rightBtns.add(viewBtn);
        rightBtns.add(deleteBtn);
        actionPanel.add(rightBtns, BorderLayout.EAST);
        
        topPanel.add(actionPanel, BorderLayout.CENTER);
        main.add(topPanel, BorderLayout.NORTH);

        // Table Styling
        billsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        billsTable.setBackground(UITheme.BG_CARD);
        billsTable.setForeground(UITheme.TEXT_WHITE);
        billsTable.setGridColor(UITheme.BORDER_COLOR);
        billsTable.setRowHeight(40);
        billsTable.setFont(UITheme.FONT_BODY);
        billsTable.setSelectionBackground(UITheme.PRIMARY_ORANGE);
        billsTable.setSelectionForeground(UITheme.TEXT_WHITE);
        billsTable.setShowVerticalLines(false);

        JTableHeader header = billsTable.getTableHeader();
        header.setBackground(UITheme.BG_SECONDARY);
        header.setForeground(UITheme.PRIMARY_ORANGE);
        header.setFont(UITheme.FONT_BODY_BOLD);
        header.setPreferredSize(new Dimension(100, 40));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        billsTable.setDefaultRenderer(Object.class, centerRenderer);

        billsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    viewSelectedReceipt();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(billsTable);
        scrollPane.setBackground(UITheme.BG_DARK);
        scrollPane.getViewport().setBackground(UITheme.BG_CARD);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        main.add(scrollPane, BorderLayout.CENTER);
        setContentPane(main);
    }

    private void loadBills() {
        List<Bill> bills = billingService.getBills();
        String keyword = searchField.getText().trim().toLowerCase();
        String[] columns = {"Bill No", "Customer", "Payment", "Date", "Total Amount"};
        Object[][] data = new Object[bills.size()][5];
        int row = 0;
        for (Bill bill : bills) {
            if (!keyword.isEmpty() && !bill.getCustomerName().toLowerCase().contains(keyword)) {
                continue;
            }
            data[row][0] = "BILL-" + bill.getBillId();
            data[row][1] = bill.getCustomerName();
            data[row][2] = bill.getPaymentMethod();
            data[row][3] = bill.getDate();
            data[row][4] = CurrencyUtil.format(bill.getGrandTotal());
            row++;
        }
        Object[][] filteredData = new Object[row][5];
        for (int i = 0; i < row; i++) {
            filteredData[i] = data[i];
        }
        billsTable.setModel(new DefaultTableModel(filteredData, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }
    
    private void viewSelectedReceipt() {
        int selectedRow = billsTable.getSelectedRow();
        if (selectedRow < 0) {
            UIManager.put("OptionPane.background", UITheme.BG_CARD);
            UIManager.put("Panel.background", UITheme.BG_CARD);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
            JOptionPane.showMessageDialog(this, "Select a bill to view.", "View Bill", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String billNo = (String) billsTable.getValueAt(selectedRow, 0);
        int billId = Integer.parseInt(billNo.replace("BILL-", ""));
        Bill bill = null;
        for (Bill b : billingService.getBills()) {
            if (b.getBillId() == billId) {
                bill = b;
                break;
            }
        }
        if (bill != null) {
            bill.setItems(billingService.getBillItems(billId)); // Load items
            new ReceiptDialog(this, bill).setVisible(true);
        }
    }

    private void deleteSelectedBill() {
        int selectedRow = billsTable.getSelectedRow();
        if (selectedRow < 0) {
            UIManager.put("OptionPane.background", UITheme.BG_CARD);
            UIManager.put("Panel.background", UITheme.BG_CARD);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
            JOptionPane.showMessageDialog(this, "Select a bill to delete.", "Delete Bill", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String billNo = (String) billsTable.getValueAt(selectedRow, 0);
        int billId = Integer.parseInt(billNo.replace("BILL-", ""));
        
        UIManager.put("OptionPane.background", UITheme.BG_CARD);
        UIManager.put("Panel.background", UITheme.BG_CARD);
        UIManager.put("OptionPane.messageForeground", UITheme.TEXT_WHITE);
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + billNo + "?", "Delete Bill", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            boolean deleted = billingService.deleteBill(billId);
            if (deleted) {
                loadBills();
                if (dashboard != null) {
                    dashboard.refreshSummary();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete bill.", "Delete Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
