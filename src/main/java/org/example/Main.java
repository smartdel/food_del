package org.example;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.BicycleDriver;
import com.fooddelivery.domain.CarDriver;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.ElectricVehicleDriver;
import com.fooddelivery.domain.ExpressOrder;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.MotorcycleDriver;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Payment;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.ScheduledOrder;
import com.fooddelivery.domain.StandardOrder;
import com.fooddelivery.observer.CustomerObserver;
import com.fooddelivery.observer.DriverObserver;
import com.fooddelivery.observer.OrderNotificationSubject;
import com.fooddelivery.observer.RestaurantObserver;
import com.fooddelivery.repository.CustomerRepository;
import com.fooddelivery.repository.ManagerRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.service.DriverService;
import com.fooddelivery.service.LoginService;
import com.fooddelivery.service.NotificationService;
import com.fooddelivery.service.OrderStatusService;
import com.fooddelivery.service.PaymentService;
import com.fooddelivery.service.PricingService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.SmtpNotificationService;
import com.fooddelivery.strategy.ExpressDeliveryPricingStrategy;
import com.fooddelivery.strategy.FastestDriverStrategy;
import com.fooddelivery.strategy.NearestDriverStrategy;
import com.fooddelivery.strategy.NormalPricingStrategy;
import com.fooddelivery.strategy.PeakHourPricingStrategy;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicLong;


public final class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final AtomicLong ORDER_IDS = new AtomicLong(1001L);
    private static final AtomicLong CUSTOMER_IDS = new AtomicLong(2L);
    private static final List<Order> ALL_ORDERS = new ArrayList<>();
    private static final List<Payment> PAYMENTS = new ArrayList<>();
    private static final List<Driver> DRIVERS = new ArrayList<>();

    private static CustomerRepository customerRepository;
    private static ManagerRepository managerRepository;
    private static RestaurantRepository restaurantRepository;
    private static RestaurantService restaurantService;
    private static LoginService loginService;
    private static OrderNotificationSubject notificationSubject;
    private static OrderStatusService orderStatusService;
    private static DriverService driverService;
    private static PaymentService paymentService;
    private static NotificationService notificationService;

    private Main() { }

    public static void main(String[] args) {
        initializeApplication();
        System.out.println("============================================");
        System.out.println("    welcome to our FOOD DELIVERY application ");
        System.out.println("============================================");

        boolean running = true;
        while (running) {
            System.out.println("""
                    
                    MAIN MENU
                    1. Customer login
                    2. Register customer
                    3. Manager login
                    0. Exit""");
            switch (readInt("Choose: ")) {
                case 1 -> customerLogin();
                case 2 -> registerCustomer();
                case 3 -> managerLogin();
                case 0 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
        System.out.println("Thank you for using Smart Food Delivery.");
    }

    private static void initializeApplication() {
        customerRepository = new CustomerRepository();
        managerRepository = new ManagerRepository();
        restaurantRepository = new RestaurantRepository();

        customerRepository.add(new Customer(1L, "Demo Customer", "frhjbr9@gmail.com",
                "Customer123!", new Address("Main Street", "Nablus", "Nablus")));
        managerRepository.add(new com.fooddelivery.domain.Manager(1L, "Demo Manager",
                "s12324311@stu.najah.edu", "Manager123!"));

        Restaurant khamees = new Restaurant(1L, "Olive Kitchen", true, "Nablus", 10.0, 32.2211, 35.2544);
        khamees.addMenuItem(new MenuItem(1L, "Chicken Burger", "Grilled chicken burger", 18.0, true));
        khamees.addMenuItem(new MenuItem(2L, "Falafel Wrap", "Falafel with salad", 12.0, true));
        khamees.addMenuItem(new MenuItem(3L, "Cola", "Cold drink", 4.0, true));
        khamees.addMenuItem(new MenuItem(4L, "Unavailable Special", "Currently unavailable", 25.0, false));
        restaurantRepository.add(khamees);
        Restaurant coocivar = new Restaurant(1L, "coffee cookivar ", true, "Nablus", 5.0, 32.2211, 35.2544);
        restaurantRepository.add(coocivar);

        Restaurant meramiya = new Restaurant(2L, "merameya Cafe", false, "Nablus", 0.0, 32.2230, 35.2500);
        meramiya.addMenuItem(new MenuItem(5L, "Coffee", "Hot coffee", 8.0, true));
        restaurantRepository.add(meramiya);

        RestaurantService service = new RestaurantService(restaurantRepository);
        restaurantService = service;
        loginService = new LoginService(customerRepository, managerRepository);

        notificationSubject = new OrderNotificationSubject();
        notificationService = createNotificationService();
        notificationSubject.attach(new CustomerObserver(notificationService));
        notificationSubject.attach(new DriverObserver(notificationService));
        notificationSubject.attach(new RestaurantObserver(notificationService));
        orderStatusService = new OrderStatusService(notificationSubject);
        driverService = new DriverService(new NearestDriverStrategy(), notificationSubject);
        paymentService = new PaymentService();

        DRIVERS.add(new BicycleDriver(1L, "Rami Bicycle", "0591111111", 32.2215, 35.2548));
        DRIVERS.add(new MotorcycleDriver(2L, "Lina Motorcycle", "0590000002", 32.2205, 35.2530));
        DRIVERS.add(new CarDriver(3L, "Omar Car", "0590000003", 32.2240, 35.2580));
        DRIVERS.add(new ElectricVehicleDriver(4L, "Sara Electric", "0590000004", 32.2220, 35.2560, 20.0));
    }

    private static NotificationService createNotificationService() {
        SmtpNotificationService smtp = null;
        if (Boolean.parseBoolean(System.getenv("FOODDELIVERY_ENABLE_EMAIL"))) {
            try {
                smtp = new SmtpNotificationService();
                System.out.println("SMTP email notifications enabled.");
            } catch (RuntimeException exception) {
                System.out.println("Email is enabled but SMTP configuration is incomplete: " + exception.getMessage());
                System.out.println("Notifications will be printed to the console only.");
            }
        }
        final SmtpNotificationService emailSender = smtp;
        return (recipient, message) -> {
            System.out.println("[NOTIFICATION to " + recipient + "] " + message);
            if (emailSender != null && recipient != null
                    && recipient.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                try {
                    emailSender.sendNotification(recipient, message);
                    System.out.println("Email accepted by SMTP transport for " + recipient);
                } catch (RuntimeException exception) {
                    System.out.println("Email delivery failed for " + recipient + ": " + exception.getMessage());
                }
            }
        };
    }

    private static void customerLogin() {
        try {
            Customer customer = loginService.loginCustomer(readLine("Email: "), readLine("Password: "));
            System.out.println("Welcome, " + customer.getName() + "!");
            customerMenu(customer);
        } catch (IllegalArgumentException exception) {
            System.out.println("Login failed: " + exception.getMessage());
        }
    }

    private static void registerCustomer() {
        try {
            String name = readLine("Full name: ");
            String email = readLine("Email: ");
            if (customerRepository.findByEmail(email) != null) {
                System.out.println("An account with that email already exists.");
                return;
            }
            String password = readLine("Password: ");
            Address address = readAddress();
            long id = CUSTOMER_IDS.getAndIncrement();
            customerRepository.add(new Customer(id, name, email, password, address));
            System.out.println("Account created. You can now log in.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not register: " + exception.getMessage());
        }
    }

    private static void managerLogin() {
        try {
            com.fooddelivery.domain.Manager manager = loginService.loginManager(
                    readLine("Manager email: "), readLine("Password: "));
            System.out.println("Welcome, manager " + manager.getName() + "!");
            managerMenu();
        } catch (IllegalArgumentException exception) {
            System.out.println("Login failed: " + exception.getMessage());
        }
    }

    private static void customerMenu(Customer customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nCUSTOMER MENU\n1. View open restaurants\n2. View restaurant menu\n3. Place order\n4. View my orders\n5. Cancel pending order\n6. Pay for order (cash)\n7. Track order\n8. Update delivery address\n0. Log out");
            try {
                switch (readInt("Choose: ")) {
                    case 1 -> showOpenRestaurants();
                    case 2 -> viewMenu();
                    case 3 -> placeOrder(customer);
                    case 4 -> showCustomerOrders(customer);
                    case 5 -> cancelOrder(customer);
                    case 6 -> payForOrder(customer);
                    case 7 -> trackOrder(customer);
                    case 8 -> customer.setAddress(readAddress());
                    case 0 -> loggedIn = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
        }
    }

    private static void showOpenRestaurants() {
        System.out.println("\nOPEN RESTAURANTS");
        restaurantService.getOpenRestaurants().forEach(restaurant ->
                System.out.printf("ID %d | %s | minimum order %.2f | zone %s%n",
                        restaurant.getId(), restaurant.getName(), restaurant.getMinimumOrderValue(), restaurant.getDeliveryZone()));
    }

    private static void viewMenu() {
        showOpenRestaurants();
        Restaurant restaurant = restaurantRepository.findById((long) readInt("Restaurant ID: "));
        if (restaurant == null || !restaurant.isOpen()) {
            System.out.println("Restaurant not found or currently closed.");
            return;
        }
        System.out.println("\nMENU — " + restaurant.getName());
        restaurantService.getAvailableMenuItems(restaurant.getId()).forEach(item ->
                System.out.printf("ID %d | %-24s | %.2f | %s%n", item.getId(), item.getName(), item.getPrice(), item.getDescription()));
    }

    private static void placeOrder(Customer customer) {
        showOpenRestaurants();
        Restaurant restaurant = restaurantRepository.findById((long) readInt("Restaurant ID: "));
        if (restaurant == null || !restaurant.isOpen()) throw new IllegalArgumentException("Choose an open restaurant.");

        System.out.println("Order type: 1. Standard  2. Express  3. Scheduled");
        int type = readInt("Choose type: ");
        Order order;
        long id = ORDER_IDS.getAndIncrement();
        if (type == 1) order = new StandardOrder(id, customer, restaurant);
        else if (type == 2) order = new ExpressOrder(id, customer, restaurant);
        else if (type == 3) {
            try {
                LocalDateTime time = LocalDateTime.parse(readLine("Future delivery time (YYYY-MM-DDTHH:MM): "));
                order = new ScheduledOrder(id, customer, restaurant, time);
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Use date/time format YYYY-MM-DDTHH:MM.");
            }
        } else throw new IllegalArgumentException("Invalid order type.");

        List<MenuItem> menu = restaurantService.getAvailableMenuItems(restaurant.getId());
        System.out.println("Available items (enter item ID 0 when finished):");
        menu.forEach(item -> System.out.printf("%d. %s — %.2f%n", item.getId(), item.getName(), item.getPrice()));
        while (true) {
            int itemId = readInt("Item ID (0 to finish): ");
            if (itemId == 0) break;
            MenuItem item = menu.stream().filter(candidate -> candidate.getId() == itemId).findFirst().orElse(null);
            if (item == null) {
                System.out.println("That item is not available in this menu.");
                continue;
            }
            int quantity = readInt("Quantity: ");
            order.addOrderItem(new OrderItem(item, quantity));
        }

        order.placeOrder();
        ALL_ORDERS.add(order);
        System.out.printf("Order #%d created. Status: %s. Items subtotal: %.2f%n", order.getid(), order.getOrderStatus(), order.getTotal());
        notifyCustomer(order, "Your order #" + order.getid() + " has been placed. Status: PENDING.");
    }

    private static void showCustomerOrders(Customer customer) {
        if (customer.getOrders().isEmpty()) {
            System.out.println("You have no orders yet.");
            return;
        }
        customer.getOrders().forEach(Main::printOrder);
    }

    private static void cancelOrder(Customer customer) {
        Order order = findCustomerOrder(customer, readLong("Order ID to cancel: "));
        if (order == null) throw new IllegalArgumentException("Order not found for this customer.");
        order.cancelOrder();
        notifyCustomer(order, "Your order #" + order.getid() + " was cancelled.");
        System.out.println("Order cancelled.");
    }

    private static void payForOrder(Customer customer) {
        Order order = findCustomerOrder(customer, readLong("Order ID to pay: "));
        if (order == null) throw new IllegalArgumentException("Order not found for this customer.");
        if (order.getOrderStatus() == OrderStatus.CANCELLED) throw new IllegalStateException("Cancelled orders cannot be paid.");
        if (PAYMENTS.stream().anyMatch(payment -> payment.getOrderId().equals(order.getid())
                && payment.getStatus() == com.fooddelivery.domain.PaymentStatus.PAID)) {
            throw new IllegalStateException("This order has already been paid.");
        }
        // ExpressOrder contributes its one-time express fee; pricing strategy handles distance pricing.
        Restaurant restaurant = order.getRestaurant();
        LocalTime currentTime = LocalTime.now();
        boolean peakHour = restaurant.isPeakHourNow(currentTime);
        PricingService pricing = new PricingService(peakHour
                ? new PeakHourPricingStrategy(restaurant.getPeakHourMultiplier())
                : new NormalPricingStrategy());
        System.out.println("Current time: " + currentTime.withSecond(0).withNano(0));
        System.out.println(peakHour
                ? "INFO: Peak-hour pricing is active for this restaurant right now."
                : "INFO: Peak-hour pricing is not active right now.");
        if (restaurant.isPromotionEnabled()) {
            System.out.printf("INFO: This restaurant currently offers %.1f%% off food items.%n", restaurant.getPromotionPercent());
        } else {
            System.out.println("INFO: No food-item promotion is currently active at this restaurant.");
        }
        double distance = readDouble("Delivery distance in kilometres: ");
        double total = pricing.calculateFinalTotal(order, distance,
                restaurant.isPromotionEnabled(), restaurant.getPromotionPercent());
        System.out.printf("Items: %.2f | Delivery fee: %.2f | Express fee: %.2f | Promotion discount: %.2f | Final total: %.2f%n",
                order.getTotal(), order.getDeliveryFee(), order.getTypeSpecificFee(), order.getDiscount(), total);
        String confirm = readLine("Confirm cash payment? (yes/no): ");
        if (!"yes".equalsIgnoreCase(confirm.trim())) return;
        Payment payment = paymentService.processPayment(order.getid(), total, "CASH");
        PAYMENTS.add(payment);
        System.out.println("Payment recorded: " + payment.getStatus() + " (payment ID " + payment.getId() + ").");
        notifyCustomer(order, "Cash payment received for order #" + order.getid() + ". Amount: " + String.format("%.2f", total));
    }


    private static void trackOrder(Customer customer) {
        Order order = findCustomerOrder(customer, readLong("Order ID: "));
        if (order == null) throw new IllegalArgumentException("Order not found for this customer.");
        printOrder(order);
        if (order.getAssignedDriver() != null) {
            System.out.println("Driver: " + order.getAssignedDriver().getName() + " (" + order.getAssignedDriver().getVehicleType() + ")");
        }
    }

    private static void managerMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\nMANAGER MENU\n1. View all orders\n2. Update order status\n3. Assign delivery driver\n4. View drivers\n5. Open/close restaurant\n6. View all restaurants\n7. Manage menu item\n8. View payment records\n9. Configure restaurant pricing\n0. Log out");
            try {
                switch (readInt("Choose: ")) {
                    case 1 -> ALL_ORDERS.forEach(Main::printOrder);
                    case 2 -> updateOrderStatus();
                    case 3 -> assignDriver();
                    case 4 -> DRIVERS.forEach(driver -> System.out.printf("%d | %s | %s | %s%n", driver.getId(), driver.getName(), driver.getVehicleType(), driver.getStatus()));
                    case 5 -> toggleRestaurant();
                    case 6 -> restaurantRepository.findAll().forEach(restaurant -> System.out.printf("%d | %s | %s%n", restaurant.getId(), restaurant.getName(), restaurant.isOpen() ? "OPEN" : "CLOSED"));
                    case 7 -> manageMenuItem();
                    case 8 -> viewPayments();
                    case 9 -> configureRestaurantPricing();
                    case 0 -> loggedIn = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
        }
    }

    private static void updateOrderStatus() {
        Order order = findOrder(readLong("Order ID: "));
        if (order == null) throw new IllegalArgumentException("Order not found.");
        System.out.println("Current status: " + order.getOrderStatus());
        System.out.println("Next lifecycle statuses: CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED");
        OrderStatus status;
        try {
            status = OrderStatus.valueOf(readLine("New status: ").trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown order status.");
        }
        orderStatusService.updateOrderStatus(order, status);
        if (status == OrderStatus.DELIVERED && order.getAssignedDriver() != null) {
            order.getAssignedDriver().setStatus(com.fooddelivery.domain.DriverStatus.AVAILABLE);
        }
        System.out.println("Order status updated to " + order.getOrderStatus());
    }

    private static void assignDriver() {
        Order order = findOrder(readLong("Order ID: "));
        if (order == null) throw new IllegalArgumentException("Order not found.");
        if (order.getOrderStatus() == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot assign a driver to a cancelled or delivered order.");
        }
        if (order.getAssignedDriver() != null) {
            throw new IllegalStateException("This order already has an assigned driver.");
        }
        System.out.println("Strategy: 1. Nearest driver  2. Fastest driver");
        int strategy = readInt("Choose strategy: ");
        driverService.setStrategy(strategy == 2 ? new FastestDriverStrategy() : new NearestDriverStrategy());
        Driver driver = driverService.assignDriverToOrder(order, DRIVERS);
        System.out.println("Assigned " + driver.getName() + " (" + driver.getVehicleType() + ") to order #" + order.getid());
    }

    private static void toggleRestaurant() {
        restaurantRepository.findAll().forEach(restaurant -> System.out.printf("%d | %s | %s%n", restaurant.getId(), restaurant.getName(), restaurant.isOpen() ? "OPEN" : "CLOSED"));
        Restaurant restaurant = restaurantRepository.findById(readLong("Restaurant ID: "));
        if (restaurant == null) throw new IllegalArgumentException("Restaurant not found.");
        restaurant.setOpen(!restaurant.isOpen());
        System.out.println(restaurant.getName() + " is now " + (restaurant.isOpen() ? "OPEN" : "CLOSED"));
    }


    private static void configureRestaurantPricing() {
        restaurantRepository.findAll().forEach(restaurant -> System.out.printf(
                "%d | %s | Peak pricing: %s (%s-%s, x%.2f) | Promotion: %s (%.1f%%)%n",
                restaurant.getId(), restaurant.getName(),
                restaurant.isPeakHourPricingEnabled() ? "ON" : "OFF",
                restaurant.getPeakHourStart(), restaurant.getPeakHourEnd(), restaurant.getPeakHourMultiplier(),
                restaurant.isPromotionEnabled() ? "ON" : "OFF", restaurant.getPromotionPercent()));
        Restaurant restaurant = restaurantRepository.findById(readLong("Restaurant ID to configure: "));
        if (restaurant == null) throw new IllegalArgumentException("Restaurant not found.");
        System.out.println("1. Configure peak-hour pricing  2. Configure food promotion");
        int choice = readInt("Choose setting: ");
        if (choice == 1) {
            boolean enabled = "yes".equalsIgnoreCase(readLine("Enable peak-hour pricing? (yes/no): "));
            LocalTime start = parseTime(readLine("Peak start time (HH:MM): "));
            LocalTime end = parseTime(readLine("Peak end time (HH:MM): "));
            double multiplier = readDouble("Peak-hour delivery multiplier (e.g. 1.5): ");
            restaurant.configurePeakHourPricing(enabled, start, end, multiplier);
            System.out.println("Peak-hour pricing updated for " + restaurant.getName() + ".");
        } else if (choice == 2) {
            boolean enabled = "yes".equalsIgnoreCase(readLine("Enable promotion? (yes/no): "));
            double percent = readDouble("Discount percentage on food items (0-100): ");
            restaurant.configurePromotion(enabled, percent);
            System.out.println("Promotion settings updated for " + restaurant.getName() + ".");
        } else {
            System.out.println("No changes made.");
        }
    }

    private static LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Use 24-hour HH:MM time format, for example 18:30.");
        }
    }

    private static void manageMenuItem() {
        restaurantRepository.findAll().forEach(restaurant -> {
            System.out.println("Restaurant " + restaurant.getId() + ": " + restaurant.getName());
            restaurant.getMenuItems().forEach(item -> System.out.printf("  %d | %s | %.2f | %s%n",
                    item.getId(), item.getName(), item.getPrice(), item.isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
        });
        Restaurant restaurant = restaurantRepository.findById(readLong("Restaurant ID: "));
        if (restaurant == null) throw new IllegalArgumentException("Restaurant not found.");
        long itemId = readLong("Menu item ID: ");
        MenuItem item = restaurant.getMenuItems().stream()
                .filter(candidate -> candidate.getId() == itemId).findFirst().orElse(null);
        if (item == null) throw new IllegalArgumentException("Menu item not found in that restaurant.");
        System.out.println("1. Change price  2. Toggle availability");
        int choice = readInt("Choose: ");
        if (choice == 1) {
            double price = readDouble("New price: ");
            item.setPrice(price);
            System.out.println("Menu item price updated.");
        } else if (choice == 2) {
            item.setAvailable(!item.isAvailable());
            System.out.println("Menu item is now " + (item.isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
        } else {
            System.out.println("No changes made.");
        }
    }

    private static void viewPayments() {
        if (PAYMENTS.isEmpty()) {
            System.out.println("No payments recorded yet.");
            return;
        }
        PAYMENTS.forEach(payment -> System.out.printf("Payment #%d | Order #%d | %.2f | %s | %s | %s%n",
                payment.getId(), payment.getOrderId(), payment.getAmount(), payment.getPaymentMethod(),
                payment.getStatus(), payment.getTimestamp()));
    }

    private static void printOrder(Order order) {
        System.out.printf("Order #%d | Customer: %s | Restaurant: %s | Status: %s | Items: %.2f | Delivery: %.2f | Final: %.2f%n",
                order.getid(), order.getCustomer().getName(), order.getRestaurant().getName(), order.getOrderStatus(),
                order.getTotal(), order.getDeliveryFee(), order.getFinalTotal());
        order.getOrderitems().forEach(item -> System.out.printf("   %dx %s = %.2f%n", item.getQuantity(), item.getMenuItem().getName(), item.getSubtotal()));
    }

    private static void notifyCustomer(Order order, String message) {
        notificationSubject.notifyObservers(order, message);
    }

    private static Order findCustomerOrder(Customer customer, long id) {
        return customer.getOrders().stream().filter(order -> order.getid() == id).findFirst().orElse(null);
    }

    private static Order findOrder(long id) {
        return ALL_ORDERS.stream().filter(order -> order.getid() == id).findFirst().orElse(null);
    }

    private static Address readAddress() {
        return new Address(readLine("Street: "), readLine("City: "), readLine("Delivery zone (demo zone: Nablus): "));
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException exception) { System.out.println("Enter a whole number."); }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            try { return Long.parseLong(readLine(prompt)); }
            catch (NumberFormatException exception) { System.out.println("Enter a valid ID."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt));
                if (!Double.isFinite(value)) throw new NumberFormatException();
                return value;
            } catch (NumberFormatException exception) { System.out.println("Enter a finite valid number."); }
        }
    }
}
