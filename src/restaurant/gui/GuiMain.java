
package restaurant.gui;

import restaurant.model.*;
import restaurant.service.RestaurantService;

import javax.swing.SwingUtilities;

/**
 * Starts the Restaurant Ordering System Swing application.
 */
public class GuiMain {

    /**
     * Creates the menu and launches the GUI.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // Create the restaurant menu.
        Menu menu = new Menu();

        // Add food items.
        menu.addItem(new FoodItem(1, "Burger", 8.99));
        menu.addItem(new FoodItem(2, "Pizza", 12.99));

        // Add drinks.
        menu.addItem(new DrinkItem(3, "Soda", 2.50));
        menu.addItem(new DrinkItem(4, "Lemonade", 3.00));

        // Add desserts.
        menu.addItem(
                new DessertItem(5, "Chocolate Cake", 4.50, "Cake"));

        // Create the backend service.
        RestaurantService service =
                new RestaurantService(menu);

        // Launch Swing on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {

            MainFrame window = new MainFrame(service);
            window.setVisible(true);

        });
    }
}
