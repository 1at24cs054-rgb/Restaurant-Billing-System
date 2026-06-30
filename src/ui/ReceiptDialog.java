package ui;

import model.Bill;
import model.OrderItem;
import util.CurrencyUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PrinterException;

public class ReceiptDialog extends JDialog {
    private JTextArea receiptArea;
    private final Bill bill;

    public ReceiptDialog(JFrame parent, Bill bill) {
        super(parent, "Receipt - The Paladar", true);
        this.bill = bill;
        setSize(400, 600);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(UITheme.BG_DARK);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BG_DARK);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Receipt Paper Panel
        JPanel paperPanel = new JPanel(new BorderLayout());
        paperPanel.setBackground(Color.WHITE);
        paperPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setForeground(Color.BLACK);
        receiptArea.setBorder(null);

        generateReceiptText();

        paperPanel.add(new JScrollPane(receiptArea, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);
        mainPanel.add(paperPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setBackground(UITheme.BG_DARK);

        JButton printBtn = new JButton("Print Receipt");
        UITheme.stylePrimaryButton(printBtn);
        printBtn.setPreferredSize(new Dimension(140, 40));
        printBtn.addActionListener(e -> printReceipt());

        JButton closeBtn = new JButton("Close");
        UITheme.styleSecondaryButton(closeBtn);
        closeBtn.setPreferredSize(new Dimension(100, 40));
        closeBtn.addActionListener(e -> dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);
        
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    private void generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        String centerFormat = "%-33s\n";
        String twoColFormat = "%-20s %12s\n";
        
        sb.append(centerText("THE PALADAR")).append("\n");
        sb.append(centerText("Premium Dining Experience")).append("\n");
        sb.append("----------------------------------\n");
        sb.append(String.format(twoColFormat, "Date: " + bill.getDate().split(" ")[0], "Time: " + bill.getDate().split(" ")[1]));
        sb.append(String.format(twoColFormat, "Bill No: " + bill.getBillId(), "Order: #" + bill.getBillId()));
        sb.append(String.format(twoColFormat, "Customer: " + bill.getCustomerName(), "Pay: " + bill.getPaymentMethod()));
        sb.append("----------------------------------\n");
        sb.append(String.format("%-20s %3s %9s\n", "Item", "Qty", "Amount"));
        sb.append("----------------------------------\n");
        
        for (OrderItem item : bill.getItems()) {
            String itemName = item.getFoodItem().getItemName();
            if (itemName.length() > 18) itemName = itemName.substring(0, 18);
            sb.append(String.format("%-20s %3d %9s\n", 
                itemName, 
                item.getQuantity(), 
                CurrencyUtil.format(item.getLineTotal())
            ));
        }
        
        sb.append("----------------------------------\n");
        sb.append(String.format(twoColFormat, "Subtotal:", CurrencyUtil.format(bill.getSubtotal())));
        sb.append(String.format(twoColFormat, "GST (18%):", CurrencyUtil.format(bill.getGst())));
        sb.append(String.format(twoColFormat, "Discount:", "-" + CurrencyUtil.format(bill.getDiscount())));
        sb.append("----------------------------------\n");
        sb.append(String.format(twoColFormat, "GRAND TOTAL:", CurrencyUtil.format(bill.getGrandTotal())));
        sb.append("==================================\n");
        sb.append(centerText("Thank You! Visit Again")).append("\n");
        sb.append(centerText("www.thepaladar.com")).append("\n");
        
        receiptArea.setText(sb.toString());
    }
    
    private String centerText(String text) {
        int width = 34;
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < padding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
    }

    private void printReceipt() {
        try {
            boolean complete = receiptArea.print();
            if (complete) {
                JOptionPane.showMessageDialog(this, "Printing Completed", "Printer", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Printing Cancelled", "Printer", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException pe) {
            JOptionPane.showMessageDialog(this, "Printing Failed: " + pe.getMessage(), "Printer Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
