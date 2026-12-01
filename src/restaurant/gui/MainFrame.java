
package restaurant.gui;

import restaurant.model.*;
import restaurant.model.MenuItem;
import restaurant.service.RestaurantService;
import restaurant.service.PriceCalculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Main window for the Restaurant Ordering System.
 * Allows customers to view the menu, create orders,
 * add items, remove items, and submit orders.
 */
public class MainFrame extends JFrame {

    // Light theme colors
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color PANEL_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color TEXT_COLOR = new Color(31, 41, 55);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color SECONDARY_TEXT = new Color(107, 114, 128);

    // Backend objects
    private RestaurantService service;
    private PriceCalculator calculator;

    // Current customer order
    private Order currentOrder;

    // Menu components
    private DefaultListModel<MenuItem> menuModel;
    private JList<MenuItem> menuList;

    // Order components
    private DefaultListModel<OrderItem> cartModel;
    private JList<OrderItem> cartList;

    // Display labels
    private JLabel orderLabel;
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;

    // Quantity selection
    private JSpinner quantitySpinner;

    // Customization controls
    private JComboBox<String> sizeComboBox;

    private JCheckBox cheeseCheckBox;
    private JCheckBox baconCheckBox;
    private JCheckBox sauceCheckBox;

    private JCheckBox extraIceCheckBox;

    private JPanel customizationPanel;

    /**
     * Creates the main restaurant GUI.
     *
     * @param service the restaurant backend service
     */
    public MainFrame(RestaurantService service) {

        this.service = service;
        this.calculator = new PriceCalculator();

        setTitle("Restaurant Ordering System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set the main window background color.
        getContentPane().setBackground(BACKGROUND_COLOR);

        setLayout(new BorderLayout(15, 15));

        // Create the menu and cart models.
        menuModel = new DefaultListModel<>();
        cartModel = new DefaultListModel<>();

        // Load the existing menu items.
        loadMenu();

        // Add the main sections.
        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        // Add padding around the window.
        ((JPanel) getContentPane()).setBorder(
                new EmptyBorder(15, 15, 15, 15));
    }

    /**
     * Loads menu items from the backend.
     */
    private void loadMenu() {

        for (MenuItem item : service.getMenu().getItems()) {
            menuModel.addElement(item);
        }
    }

    /**
     * Creates the application heading.
     *
     * @return the header panel
     */
   
    
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout(15, 10));

        // Light theme background and spacing.
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("RESTAURANT ORDERING SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(TEXT_COLOR);

        JLabel subtitle = new JLabel(
                "Welcome! Select your favorite items.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(SECONDARY_TEXT);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(BACKGROUND_COLOR);
        textPanel.add(title);
        textPanel.add(subtitle);

        // Manage Orders button for restaurant staff.
        JButton manageOrdersButton = new JButton("Manage Orders");
        manageOrdersButton.setBackground(PRIMARY_COLOR);
        manageOrdersButton.setForeground(Color.WHITE);
        manageOrdersButton.setFocusPainted(false);
        manageOrdersButton.setFont(new Font("Arial", Font.BOLD, 13));

        manageOrdersButton.addActionListener(
                e -> showOrderManagementDialog());

        panel.add(textPanel, BorderLayout.CENTER);
        panel.add(manageOrdersButton, BorderLayout.EAST);

        return panel;
    }



    /**
     * Creates the main menu and order sections.
     *
     * @return the main application panel
     */

    private JPanel createMainPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBackground(BACKGROUND_COLOR);

        panel.add(createMenuPanel());
        panel.add(createOrderPanel());

        return panel;
    }


    /**
     * Creates the restaurant menu section.
     *
     * @return the menu panel
     */
   
    private JPanel createMenuPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel heading = new JLabel("RESTAURANT MENU");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setForeground(TEXT_COLOR);

        menuList = new JList<>(menuModel);
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Display each menu item's details.
        menuList.setCellRenderer((list, item, index,
                selected, focused) -> {

            JLabel label = new JLabel(item.displayDetails());
            label.setBorder(new EmptyBorder(10, 10, 10, 10));

            if (selected) {
                label.setBackground(new Color(219, 234, 254));
                label.setForeground(PRIMARY_COLOR);
                label.setOpaque(true);
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(TEXT_COLOR);
                label.setOpaque(true);
            }

            return label;
        });

        JScrollPane scrollPane = new JScrollPane(menuList);
        scrollPane.setBackground(Color.WHITE);
        menuList.setBackground(Color.WHITE);
        menuList.setForeground(TEXT_COLOR);

        // Create customization options.
        customizationPanel = createCustomizationPanel();

        // Update options whenever the customer selects an item.
        menuList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateCustomizationOptions();
            }
        });

        // Quantity selection.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        bottomPanel.add(new JLabel("Quantity:"));

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 99, 1));

        bottomPanel.add(quantitySpinner);

        JButton addButton = new JButton("Add to Order");

        // Apply light theme styling.
        addButton.setBackground(PRIMARY_COLOR);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setFont(new Font("Arial", Font.BOLD, 13));

        addButton.addActionListener(e -> addSelectedItem());

        bottomPanel.add(addButton);

        // Put customization and quantity controls together.
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(customizationPanel, BorderLayout.CENTER);
        southPanel.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }



    private JPanel createCustomizationPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(PANEL_COLOR);

        panel.setBorder(
                BorderFactory.createTitledBorder("Customize Your Item"));

        sizeComboBox = new JComboBox<>();

        cheeseCheckBox = new JCheckBox("Cheese (+$1.00)");
        baconCheckBox = new JCheckBox("Bacon (+$1.00)");
        sauceCheckBox = new JCheckBox("Extra Sauce (+$1.00)");

        extraIceCheckBox = new JCheckBox("Extra Ice");

        return panel;
    }


    private void updateCustomizationOptions() {

        MenuItem selectedItem = menuList.getSelectedValue();

        // Handle no selection.
        if (selectedItem == null) {
            customizationPanel.removeAll();
            customizationPanel.revalidate();
            customizationPanel.repaint();
            return;
        }
        // Reset customization selections for the new item.
        cheeseCheckBox.setSelected(false);
        baconCheckBox.setSelected(false);
        sauceCheckBox.setSelected(false);
        extraIceCheckBox.setSelected(false);

        customizationPanel.removeAll();

        if (selectedItem instanceof FoodItem) {

            customizationPanel.setBorder(
                    BorderFactory.createTitledBorder("Customize Food"));

            sizeComboBox.setModel(
                    new DefaultComboBoxModel<>(
                            new String[]{"Small", "Medium", "Large"}));

            sizeComboBox.setSelectedItem("Medium");            
            customizationPanel.add(new JLabel("Size:"));
            customizationPanel.add(sizeComboBox);

            customizationPanel.add(cheeseCheckBox);
            customizationPanel.add(baconCheckBox);
            customizationPanel.add(sauceCheckBox);

        } else if (selectedItem instanceof DrinkItem) {

            customizationPanel.setBorder(
                    BorderFactory.createTitledBorder("Customize Drink"));

            sizeComboBox.setModel(
                    new DefaultComboBoxModel<>(
                            new String[]{"Small", "Medium", "Large"}));

            
            sizeComboBox.setSelectedItem("Medium");                
            customizationPanel.add(new JLabel("Size:"));
            customizationPanel.add(sizeComboBox);

            customizationPanel.add(extraIceCheckBox);

        } else if (selectedItem instanceof DessertItem) {

            customizationPanel.setBorder(
                    BorderFactory.createTitledBorder("Customize Dessert"));

            sizeComboBox.setModel(
                    new DefaultComboBoxModel<>(
                            new String[]{"Regular", "Large"}));

            sizeComboBox.setSelectedItem("Regular");            
            customizationPanel.add(new JLabel("Serving Size:"));
            customizationPanel.add(sizeComboBox);
        }

        customizationPanel.revalidate();
        customizationPanel.repaint();
    }




    /**
     * Creates the current order and checkout section.
     *
     * @return the order panel
     */
    private JPanel createOrderPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        orderLabel = new JLabel("Current Order: Not Started");
        orderLabel.setFont(new Font("Arial", Font.BOLD, 18));
        orderLabel.setForeground(TEXT_COLOR);

        cartList = new JList<>(cartModel);
        cartList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        cartList.setCellRenderer((list, item, index,
                selected, focused) -> {

            JLabel label = new JLabel(item.displayDetails());
            label.setBorder(new EmptyBorder(10, 10, 10, 10));

            if (selected) {
            label.setBackground(new Color(219, 234, 254));
            label.setForeground(PRIMARY_COLOR);
            label.setOpaque(true);
        } else {
            label.setBackground(Color.WHITE);
            label.setForeground(TEXT_COLOR);
            label.setOpaque(true);
        }

            return label;
        });

        JScrollPane scrollPane = new JScrollPane(cartList);
        scrollPane.setBackground(Color.WHITE);
        cartList.setBackground(Color.WHITE);
        cartList.setForeground(TEXT_COLOR);

        // Buttons for managing the order.
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        JButton removeButton = new JButton("Remove Item");
        removeButton.setBackground(new Color(107, 114, 128));
        removeButton.setForeground(Color.WHITE);
        removeButton.setFocusPainted(false);
        removeButton.setFont(new Font("Arial", Font.BOLD, 13));
        removeButton.addActionListener(e -> removeSelectedItem());

        JButton submitButton = new JButton("Submit Order");
        submitButton.setBackground(PRIMARY_COLOR);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setFont(new Font("Arial", Font.BOLD, 13));
        submitButton.addActionListener(e -> submitOrder());

        buttonPanel.add(removeButton);
        buttonPanel.add(submitButton);

        // Price information.
        JPanel pricePanel = new JPanel(new GridLayout(3, 2, 5, 5));
        pricePanel.setBackground(PANEL_COLOR);
        pricePanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        subtotalLabel = new JLabel("$0.00");
        taxLabel = new JLabel("$0.00");
        subtotalLabel.setForeground(TEXT_COLOR);
        taxLabel.setForeground(TEXT_COLOR);
        totalLabel = new JLabel("$0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(PRIMARY_COLOR);

        JLabel subtotalText = new JLabel("Subtotal:");
        JLabel taxText = new JLabel("Tax (8.25%):");
        JLabel totalText = new JLabel("Total:");

        subtotalText.setForeground(TEXT_COLOR);
        taxText.setForeground(TEXT_COLOR);
        totalText.setForeground(TEXT_COLOR);
        totalText.setFont(new Font("Arial", Font.BOLD, 16));

        pricePanel.add(subtotalText);
        pricePanel.add(subtotalLabel);

        pricePanel.add(taxText);
        pricePanel.add(taxLabel);

        pricePanel.add(totalText);
        pricePanel.add(totalLabel);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 10));

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(pricePanel, BorderLayout.CENTER);

        panel.add(orderLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Adds the selected menu item to the current order.
     */
 
    private void addSelectedItem() {

        MenuItem selectedItem = menuList.getSelectedValue();

        // Validate menu selection.
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the menu.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();

        // Create a copy so the original menu item is not changed.
        MenuItem customizedItem = selectedItem.copy();

        // Get the selected size.
        String selectedSize = (String) sizeComboBox.getSelectedItem();

        // Apply food customization.
        if (customizedItem instanceof FoodItem) {

            FoodItem food = (FoodItem) customizedItem;

            double sizePrice = selectedSize.equals("Large") ? 2.00 : 0.00;

            food.setSize(selectedSize, sizePrice);

            if (cheeseCheckBox.isSelected()) {
                food.addTopping("Cheese");
            }

            if (baconCheckBox.isSelected()) {
                food.addTopping("Bacon");
            }

            if (sauceCheckBox.isSelected()) {
                food.addTopping("Extra Sauce");
            }
        }

        // Apply drink customization.
        else if (customizedItem instanceof DrinkItem) {

            DrinkItem drink = (DrinkItem) customizedItem;

            double sizePrice = selectedSize.equals("Large") ? 2.00 : 0.00;

            drink.setSize(selectedSize, sizePrice);
            drink.setExtraIce(extraIceCheckBox.isSelected());
        }

        // Apply dessert customization.
        else if (customizedItem instanceof DessertItem) {

            DessertItem dessert = (DessertItem) customizedItem;

            double sizePrice = selectedSize.equals("Large") ? 1.00 : 0.00;

            dessert.setServingSize(selectedSize, sizePrice);
        }

        // Create a new order when necessary.
        if (currentOrder == null) {
            currentOrder = service.createOrder();
        }

        // Add the customized item to the order.
        boolean added = service.addCustomizedItemToOrder(
                currentOrder.getOrderId(),
                customizedItem,
                quantity);

        if (added) {

            refreshCart();

            JOptionPane.showMessageDialog(
                    this,
                    "Customized item added successfully!");

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add this item.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * Removes the selected item from the current order.
     */
    private void removeSelectedItem() {

        if (currentOrder == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "There is no active order.");

            return;
        }

        int selectedIndex = cartList.getSelectedIndex();

        if (selectedIndex == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item to remove.");

            return;
        }

        boolean removed = service.removeItemFromOrder(
                currentOrder.getOrderId(),
                selectedIndex);

        if (removed) {
            refreshCart();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to remove the selected item.");
        }
    }

    /**
     * Refreshes the cart and recalculates order prices.
     */
    private void refreshCart() {

        cartModel.clear();

        if (currentOrder == null) {
            updateTotals();
            return;
        }

        for (OrderItem item : currentOrder.getOrderItems()) {
            cartModel.addElement(item);
        }

        orderLabel.setText(
                "Current Order: #" + currentOrder.getOrderId());

        updateTotals();
    }

    /**
     * Updates the subtotal, tax, and total labels.
     */
    private void updateTotals() {

        if (currentOrder == null) {

            subtotalLabel.setText("$0.00");
            taxLabel.setText("$0.00");
            totalLabel.setText("$0.00");

            return;
        }

        double subtotal =
                calculator.calculateSubtotal(currentOrder);

        double tax =
                calculator.calculateTax(currentOrder);

        double total =
                calculator.calculateTotal(currentOrder);

        subtotalLabel.setText(String.format("$%.2f", subtotal));
        taxLabel.setText(String.format("$%.2f", tax));
        totalLabel.setText(String.format("$%.2f", total));
    }

    /**
     * Submits the current order for preparation.
     */
    private void submitOrder() {

        if (currentOrder == null
                || currentOrder.getOrderItems().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please add items before submitting your order.",
                    "Empty Order",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Submit order #" + currentOrder.getOrderId()
                        + " for $" + String.format("%.2f",
                        calculator.calculateTotal(currentOrder)) + "?",
                "Confirm Order",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        int orderId = currentOrder.getOrderId();

        boolean updated = service.updateOrderStatus(
                orderId,
                OrderStatus.PREPARING);

        if (updated) {

            JOptionPane.showMessageDialog(
                    this,
                    "Order #" + orderId
                            + " submitted successfully!\n"
                            + "Status: PREPARING");

            // Clear the screen for the next customer.
            currentOrder = null;
            cartModel.clear();

            orderLabel.setText("Current Order: Not Started");

            updateTotals();
            quantitySpinner.setValue(1);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to submit the order.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOrderManagementDialog() {

        // Get all existing orders.
        ArrayList<Order> orders = service.getOrders();

        if (orders.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are currently no orders.",
                    "Order Management",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create a list to display orders.
        DefaultListModel<Order> orderModel = new DefaultListModel<>();

        for (Order order : orders) {
            orderModel.addElement(order);
        }

        JList<Order> orderList = new JList<>(orderModel);

        orderList.setCellRenderer((list, order, index, selected, focused) -> {

            JLabel label = new JLabel(
                    "Order #" + order.getOrderId()
                    + " - " + order.getStatus());

            label.setBorder(new EmptyBorder(8, 8, 8, 8));

            if (selected) {
                label.setBackground(new Color(210, 230, 255));
                label.setOpaque(true);
            }

            return label;
        });

        // Display order details.
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        // Select an order to see its details.
        orderList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                Order selectedOrder = orderList.getSelectedValue();

                if (selectedOrder != null) {

                    StringBuilder details = new StringBuilder();

                    details.append("Order ID: ")
                            .append(selectedOrder.getOrderId())
                            .append("\nStatus: ")
                            .append(selectedOrder.getStatus())
                            .append("\n\nItems:\n");

                    for (OrderItem item : selectedOrder.getOrderItems()) {
                        details.append(item.displayDetails()).append("\n");
                    }

                    details.append("\nTotal: $")
                            .append(String.format("%.2f",
                                    selectedOrder.getTotal()));

                    detailsArea.setText(details.toString());
                }
            }
        });

        // Select a new status.
        JComboBox<OrderStatus> statusComboBox =
                new JComboBox<>(OrderStatus.values());

        JButton updateButton = new JButton("Update Status");

        updateButton.addActionListener(e -> {

            Order selectedOrder = orderList.getSelectedValue();

            if (selectedOrder == null) {
                JOptionPane.showMessageDialog(
                        this, "Please select an order.");
                return;
            }

            OrderStatus newStatus =
                    (OrderStatus) statusComboBox.getSelectedItem();

            boolean updated = service.updateOrderStatus(
                    selectedOrder.getOrderId(), newStatus);

            if (updated) {

                JOptionPane.showMessageDialog(
                        this, "Order status updated successfully!");

                // Refresh the displayed orders.
                orderModel.clear();

                for (Order order : service.getOrders()) {
                    orderModel.addElement(order);
                }

                orderList.repaint();
            }
        });

        // Arrange the management window.
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));

        rightPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new FlowLayout());

        statusPanel.add(new JLabel("New Status:"));
        statusPanel.add(statusComboBox);
        statusPanel.add(updateButton);

        rightPanel.add(statusPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(orderList),
                rightPanel);

        splitPane.setDividerLocation(200);

        JDialog dialog = new JDialog(
                this, "Order Management", true);

        dialog.add(splitPane);
        dialog.setSize(750, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

}
