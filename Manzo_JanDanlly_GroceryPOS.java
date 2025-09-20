/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author acer
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Vector;
public class Manzo_JanDanlly_GroceryPOS {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProductManager productManager = new ProductManager();
            productManager.preloadSampleProducts(50);
            InventoryManagementFrame inventoryFrame = new InventoryManagementFrame(productManager);
            inventoryFrame.setVisible(true);
            SalesPOSFrame salesFrame = new SalesPOSFrame(productManager);
            salesFrame.setVisible(true);
            productManager.addInventoryChangeListener(inventoryFrame::refreshInventoryTable);
            productManager.addInventoryChangeListener(salesFrame::refreshAvailableProducts);
        });
    }
}

class ProductManager {
    private ArrayList<String> productNames;
    private ArrayList<Double> productPrices;
    private ArrayList<Integer> productQuantities;
    private List<Runnable> inventoryChangeListeners;

    public ProductManager() {
        productNames = new ArrayList<>();
        productPrices = new ArrayList<>();
        productQuantities = new ArrayList<>();
        inventoryChangeListeners = new ArrayList<>();
    }

    public void addInventoryChangeListener(Runnable listener) {
        inventoryChangeListeners.add(listener);
    }

    private void notifyInventoryChange() {
        for (Runnable listener : inventoryChangeListeners) {
            listener.run();
        }
    }

    public void preloadSampleProducts(int count) {
            Random random = new Random();
            for (int i = 1; i <= count; i++) {
                productNames.add("Product " + i);
                productPrices.add(1.0 + (100.0 - 1.0) * random.nextDouble()); 
                productQuantities.add(10 + random.nextInt(91)); 
            }
            notifyInventoryChange(); 
        }
    public void addProduct(String name, double price, int quantity) {
        productNames.add(name);
        productPrices.add(price);
        productQuantities.add(quantity);
        notifyInventoryChange();
    }
    public void updateProduct(int index, String newName, double newPrice, int newQuantity) {
        if (index >= 0 && index < productNames.size()) {
            productNames.set(index, newName);
            productPrices.set(index, newPrice);
            productQuantities.set(index, newQuantity);
            notifyInventoryChange();
        }
    }
    public void deleteProduct(int index) {
        if (index >= 0 && index < productNames.size()) {
            productNames.remove(index);
            productPrices.remove(index);
            productQuantities.remove(index);
            notifyInventoryChange();
        }
    }
    public boolean decreaseProductQuantity(int index, int soldQuantity) {
        if (index >= 0 && index < productNames.size()) {
            int currentQuantity = productQuantities.get(index);
            if (currentQuantity >= soldQuantity) {
                productQuantities.set(index, currentQuantity - soldQuantity);
                notifyInventoryChange();
                return true;
            }
        }
        return false;
    }
    public String getProductName(int index) {
        return productNames.get(index);
    }
    public Double getProductPrice(int index) {
        return productPrices.get(index);
    }
    public Integer getProductQuantity(int index) {
        return productQuantities.get(index);
    }
    public int getProductCount() {
        return productNames.size();
    }
    public List<String> getAvailableProductNames() {
        List<String> availableNames = new ArrayList<>();
        for (int i = 0; i < productNames.size(); i++) {
            if (productQuantities.get(i) > 0) {
                availableNames.add(productNames.get(i));
            }
        }
        return availableNames;
    }
    public int findProductIndex(String name) {
        return productNames.indexOf(name);
    }
    class InventoryManagementFrame extends JFrame {
    private ProductManager productManager;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, nameField, priceField, quantityField;
    private JButton addButton, updateButton, deleteButton, searchButton, resetButton;

    public InventoryManagementFrame(ProductManager productManager) {
        this.productManager = productManager;
        setTitle("Inventory Management");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        initComponents();

        refreshInventoryTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10)); 

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Current Inventory"));

        String[] columnNames = {"Name", "Price", "Quantity"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); 
        JScrollPane scrollPane = new JScrollPane(productTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow != -1) {
                    nameField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    priceField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    quantityField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                }
            }
        });

        add(tablePanel, BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Products"));
        searchField = new JTextField(20);
        searchButton = new JButton("Search");
        resetButton = new JButton("Reset Search");

        searchButton.addActionListener(e -> searchProducts());
        resetButton.addActionListener(e -> refreshInventoryTable()); 

        searchPanel.add(new JLabel("Product Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);
        add(searchPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 5)); 
        inputPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));
        nameField = new JTextField(20);
        priceField = new JTextField(20);
        quantityField = new JTextField(20);

        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantityField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Add Product");
        updateButton = new JButton("Update Product");
        deleteButton = new JButton("Delete Product");

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(inputPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);
    }

    public void refreshInventoryTable() {
        tableModel.setRowCount(0); 
        String searchText = searchField.getText().trim().toLowerCase();

        for (int i = 0; i < productManager.getProductCount(); i++) {
            String productName = productManager.getProductName(i);
            if (searchText.isEmpty() || productName.toLowerCase().contains(searchText)) {
                Object[] rowData = {
                        productName,
                        String.format("%.2f", productManager.getProductPrice(i)),
                        productManager.getProductQuantity(i)
                };
                tableModel.addRow(rowData);
            }
        }
        clearInputFields();
    }

    private void searchProducts() {
        refreshInventoryTable(); 
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String quantityStr = quantityField.getText().trim();

        if (name.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(quantityStr);

            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (quantity < 0) { 
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int i = 0; i < productManager.getProductCount(); i++) {
                if (productManager.getProductName(i).equalsIgnoreCase(name)) {
                    JOptionPane.showMessageDialog(this, "Product with this name already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            productManager.addProduct(name, price, quantity);
            JOptionPane.showMessageDialog(this, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearInputFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price or quantity. Please enter valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to update.", "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String oldName = tableModel.getValueAt(selectedRow, 0).toString(); 
        int productIndex = productManager.findProductIndex(oldName);

        if (productIndex == -1) {
            JOptionPane.showMessageDialog(this, "Product not found in manager. This should not happen.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String newName = nameField.getText().trim();
        String newPriceStr = priceField.getText().trim();
        String newQuantityStr = quantityField.getText().trim();

        if (newName.isEmpty() || newPriceStr.isEmpty() || newQuantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled for update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double newPrice = Double.parseDouble(newPriceStr);
            int newQuantity = Integer.parseInt(newQuantityStr);

            if (newPrice <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newQuantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int i = 0; i < productManager.getProductCount(); i++) {
                if (i != productIndex && productManager.getProductName(i).equalsIgnoreCase(newName)) {
                    JOptionPane.showMessageDialog(this, "Product with this name already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            productManager.updateProduct(productIndex, newName, newPrice, newQuantity);
            JOptionPane.showMessageDialog(this, "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearInputFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price or quantity. Please enter valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.", "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String productNameToDelete = tableModel.getValueAt(selectedRow, 0).toString();
        int productIndex = productManager.findProductIndex(productNameToDelete);

        if (productIndex == -1) {
            JOptionPane.showMessageDialog(this, "Product not found in manager. This should not happen.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + productNameToDelete + "'?", "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            productManager.deleteProduct(productIndex);
            JOptionPane.showMessageDialog(this, "Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearInputFields();
        }
    }

    private void clearInputFields() {
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        productTable.clearSelection(); 
    }
}

class SalesPOSFrame extends JFrame {
    private ProductManager productManager;
    private JComboBox<String> productComboBox;
    private JTextField quantityField;
    private JTextArea receiptArea;
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JLabel totalLabel;

    private static class CartItem {
        String productName;
        double price;
        int quantity;
        double subtotal;

        public CartItem(String productName, double price, int quantity) {
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
            this.subtotal = price * quantity;
        }
    }

    private ArrayList<CartItem> cartItems;

    public SalesPOSFrame(ProductManager productManager) {
        this.productManager = productManager;
        this.cartItems = new ArrayList<>();

        setTitle("Sales / POS System");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        initComponents();
        refreshAvailableProducts(); 
    }


    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel productSelectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        productSelectionPanel.setBorder(BorderFactory.createTitledBorder("Select Product"));

        productComboBox = new JComboBox<>();
        productComboBox.setPreferredSize(new Dimension(200, 30));
        quantityField = new JTextField(5);
        JButton addToCartButton = new JButton("Add to Cart");

        addToCartButton.addActionListener(e -> addToCart());

        productSelectionPanel.add(new JLabel("Product:"));
        productSelectionPanel.add(productComboBox);
        productSelectionPanel.add(new JLabel("Quantity:"));
        productSelectionPanel.add(quantityField);
        productSelectionPanel.add(addToCartButton);
        add(productSelectionPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        String[] cartColumnNames = {"Item", "Price", "Qty", "Subtotal"};
        cartTableModel = new DefaultTableModel(cartColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        JScrollPane cartScrollPane = new JScrollPane(cartTable);
        cartPanel.add(cartScrollPane, BorderLayout.CENTER);

        totalLabel = new JLabel("Total: $0.00", SwingConstants.RIGHT);
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        cartPanel.add(totalLabel, BorderLayout.SOUTH);
        centerPanel.add(cartPanel);

        JPanel receiptPanel = new JPanel(new BorderLayout());
        receiptPanel.setBorder(BorderFactory.createTitledBorder("Receipt"));
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); 
        JScrollPane receiptScrollPane = new JScrollPane(receiptArea);
        receiptPanel.add(receiptScrollPane, BorderLayout.CENTER);
        centerPanel.add(receiptPanel);

        add(centerPanel, BorderLayout.CENTER);

        JPanel controlButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton processSaleButton = new JButton("Process Sale");
        JButton clearCartButton = new JButton("Clear Cart");
        JButton printReceiptButton = new JButton("Print Receipt");

        processSaleButton.addActionListener(e -> processSale());
        clearCartButton.addActionListener(e -> clearCart());
        printReceiptButton.addActionListener(e -> printReceipt());

        controlButtonPanel.add(processSaleButton);
        controlButtonPanel.add(clearCartButton);
        controlButtonPanel.add(printReceiptButton);
        add(controlButtonPanel, BorderLayout.SOUTH);
    }

    public void refreshAvailableProducts() {
        productComboBox.removeAllItems();
        for (String productName : productManager.getAvailableProductNames()) {
            productComboBox.addItem(productName);
        }

        if (productComboBox.getItemCount() == 0) {
            quantityField.setEnabled(false);

        } else {
            quantityField.setEnabled(true);

        }
    }

    private void addToCart() {
        String selectedProductName = (String) productComboBox.getSelectedItem();
        String quantityStr = quantityField.getText().trim();

        if (selectedProductName == null || selectedProductName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a product.", "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a quantity.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int purchaseQuantity = Integer.parseInt(quantityStr);

            if (purchaseQuantity <= 0) {
                JOptionPane.showMessageDialog(this, "Purchase quantity must be a positive integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int productIndex = productManager.findProductIndex(selectedProductName);
            if (productIndex == -1) {
                JOptionPane.showMessageDialog(this, "Selected product not found in inventory.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int availableQuantity = productManager.getProductQuantity(productIndex);
            if (purchaseQuantity > availableQuantity) {
                JOptionPane.showMessageDialog(this, "Not enough stock. Available: " + availableQuantity, "Stock Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double price = productManager.getProductPrice(productIndex);
            CartItem newItem = new CartItem(selectedProductName, price, purchaseQuantity);

            boolean foundInCart = false;
            for (CartItem item : cartItems) {
                if (item.productName.equals(selectedProductName)) {
                    
                    if (item.quantity + purchaseQuantity > availableQuantity) {
                         JOptionPane.showMessageDialog(this, "Adding this quantity would exceed available stock. Available: " + availableQuantity, "Stock Error", JOptionPane.ERROR_MESSAGE);
                         return;
                    }
                    item.quantity += purchaseQuantity;
                    item.subtotal = item.price * item.quantity;
                    foundInCart = true;
                    break;
                }
            }

            if (!foundInCart) {
                cartItems.add(newItem);
            }

            updateCartDisplay();
            quantityField.setText(""); 
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity. Please enter a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCartDisplay() {
        cartTableModel.setRowCount(0); 
        double total = 0;
        for (CartItem item : cartItems) {
            Object[] rowData = {
                    item.productName,
                    String.format("%.2f", item.price),
                    item.quantity,
                    String.format("%.2f", item.subtotal)
            };
            cartTableModel.addRow(rowData);
            total += item.subtotal;
        }
        totalLabel.setText(String.format("Total: $%.2f", total));
        generateReceiptText();
    }

    private void generateReceiptText() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("----------------------------------------\n");
        receipt.append("          GROCERY STORE RECEIPT         \n");
        receipt.append("----------------------------------------\n");
        receipt.append(String.format("%-20s %8s %5s %8s\n", "Item", "Price", "Qty", "Total"));
        receipt.append("----------------------------------------\n");

        double grandTotal = 0;
        for (CartItem item : cartItems) {
            receipt.append(String.format("%-20s %8.2f %5d %8.2f\n",
                    item.productName, item.price, item.quantity, item.subtotal));
            grandTotal += item.subtotal;
        }
        receipt.append("----------------------------------------\n");
        receipt.append(String.format("%-34s %8.2f\n", "GRAND TOTAL:", grandTotal));
        receipt.append("----------------------------------------\n");
        receipt.append("        Thank You for Your Purchase!    \n");
        receipt.append("----------------------------------------\n");

        receiptArea.setText(receipt.toString());
    }

    private void processSale() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty. Add items before processing sale.", "Sale Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Iterator<CartItem> iterator = cartItems.iterator();
        boolean allProcessed = true;
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            int productIndex = productManager.findProductIndex(item.productName);

            if (productIndex == -1) {
                JOptionPane.showMessageDialog(this, "Product '" + item.productName + "' not found in inventory. Sale cancelled for this item.", "Error", JOptionPane.ERROR_MESSAGE);
                allProcessed = false;
                iterator.remove();
                continue;
            }

            if (!productManager.decreaseProductQuantity(productIndex, item.quantity)) {
                JOptionPane.showMessageDialog(this, "Failed to process sale for '" + item.productName + "'. Not enough stock.", "Sale Error", JOptionPane.ERROR_MESSAGE);
                allProcessed = false;
            } else {
                iterator.remove(); 
            }
        }

        if (allProcessed) {
            JOptionPane.showMessageDialog(this, "Sale processed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearCart(); 
        } else {

            updateCartDisplay();
            JOptionPane.showMessageDialog(this, "Some items could not be processed due to stock issues. Please review your cart.", "Partial Sale", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void clearCart() {
        cartItems.clear();
        updateCartDisplay();
        receiptArea.setText("");
        quantityField.setText("");
        JOptionPane.showMessageDialog(this, "Cart cleared.", "Cart", JOptionPane.INFORMATION_MESSAGE);
    }


    private void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D g2d = (Graphics2D) graphics;
                g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                
                double scaleX = pageFormat.getImageableWidth() / receiptArea.getWidth();
                double scaleY = pageFormat.getImageableHeight() / receiptArea.getHeight();
                double scale = Math.min(scaleX, scaleY);
                g2d.scale(scale, scale);

                receiptArea.printAll(g2d); 
                return Printable.PAGE_EXISTS;
            }
        });

        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "Receipt sent to printer successfully!", "Print Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error printing receipt: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Printing cancelled.", "Print Status", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    }
}

