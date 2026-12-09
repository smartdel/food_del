
package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fooddelivery.service.DateTimeService;
import com.fooddelivery.service.SystemDateTimeService;
/**
 * Represents a food delivery order in the Smart Food Delivery Management System.
 *
 * <p>An order belongs to a customer and a restaurant and contains a list of
 * order items. It manages order status, driver assignment, delivery fees,
 * discounts, order totals, and order placement and cancellation.</p>
 *
 * @author Farah
 * @version 1.0
 */
public class Order {
    /**
     * The unique identifier of the order.
     */
    private final long id;
    /**
     * The customer who placed the order.
     */
    private final Customer customer;
    /**
     * The current status of the order.
     */
    private OrderStatus orderStatus;
    /**
     * The restaurant responsible for preparing the order.
     */
    private  final Restaurant restaurant;
    /**
     * The list of items included in the order.
     */
    private final  List<OrderItem> orderitems;
    /**
     * The driver assigned to deliver the order.
     */
    private Driver assignedDriver;
    /**
     * Creates a new order with the specified identifier, customer, and restaurant.
     *
     * <p>The order is initialized with PENDING status and an empty list of
     * order items.</p>
     *
     * @param id the unique identifier of the order
     * @param customer the customer placing the order
     * @param restaurant the restaurant preparing the order
     * @throws IllegalArgumentException if the customer or restaurant is null
     */
    public Order(long id, Customer customer, Restaurant restaurant)
    {
        if (customer == null || restaurant == null)
        {
            throw new IllegalArgumentException("Customer and restaurant cannot be null");
        }

        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.orderStatus = OrderStatus.PENDING;
        this.orderitems = new ArrayList<>();
    }
    /**
     * Returns the identifier of this order.
     *
     * @return the order identifier
     */
    public long getid()
    {

        return id;
    }

    /**
     * Returns the customer associated with this order.
     *
     * @return the customer who placed the order
     */
    public Customer getCustomer()
    {

        return customer;
    }
    /**
     * Returns the restaurant associated with this order.
     *
     * @return the restaurant preparing the order
     */
    public Restaurant getRestaurant()
    {

        return restaurant;
    }
    /**
     * Returns the current status of this order.
     *
     * @return the current order status
     */
    public OrderStatus getOrderStatus()
    {

        return orderStatus;
    }
    /**
     * Returns an unmodifiable view of the items in this order.
     *
     * @return an unmodifiable list of order items
     */
    public List<OrderItem> getOrderitems()
    {

        return Collections.unmodifiableList(orderitems);
    }
    /**
     * Adds an item to this order.
     *
     * @param item the order item to add
     * @throws IllegalArgumentException if the item is null
     */
    public void addOrderItem(OrderItem item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("Order item cannot be null");
        }

        orderitems.add(item);
    }
    /**
     * Calculates the subtotal of all items in this order.
     *
     * @return the sum of the subtotals of all order items
     */
    public double getTotal()
    {
        double total = 0.0;

        for (OrderItem item : orderitems)
        {
            total += item.getSubtotal();
        }

        return total;
    }

    /**
     * Returns the driver assigned to this order.
     *
     * @return the assigned driver, or null if no driver has been assigned
     */
    public Driver getAssignedDriver()
    {

        return assignedDriver;
    }
    /**
     * The delivery fee charged for the order.
     */
    private double deliveryFee = 0.0;
    /**
     * The discount applied to the order.
     */
    private double discount = 0.0;
    /**
     * Returns the delivery fee for this order.
     *
     * @return the delivery fee
     */
    public double getDeliveryFee()
    {

        return deliveryFee;
    }
    /**
     * Sets the delivery fee for this order.
     *
     * @param deliveryFee the delivery fee, which must be finite and non-negative
     * @throws IllegalArgumentException if the fee is negative, NaN, or infinite
     */
    public void setDeliveryFee(double deliveryFee)
    {
        if (!Double.isFinite(deliveryFee) || deliveryFee < 0.0) {
            throw new IllegalArgumentException("Delivery fee must be finite and non-negative");
        }

        this.deliveryFee = deliveryFee;
    }
    /**
     * Returns the discount applied to this order.
     *
     * @return the discount amount
     */
    public double getDiscount()
    {

        return discount;
    }
    /**
     * Sets the discount applied to this order.
     *
     * @param discount the discount amount, which must be finite and non-negative
     * @throws IllegalArgumentException if the discount is negative, NaN, or infinite
     */
    public void setDiscount(double discount)
    {
        if (!Double.isFinite(discount) || discount < 0.0) {
            throw new IllegalArgumentException("Discount must be finite, non-negative, and no greater than the item subtotal");
        }
        this.discount = discount;
    }
    /**
     * Calculates the final total of the order.
     *
     * <p>The final total includes the item subtotal, delivery fee, and
     * type-specific fee, minus the discount.</p>
     *
     * @return the final order total
     */
    public double getFinalTotal()
    {

        return getTotal() + deliveryFee + getTypeSpecificFee() - discount;
    }
    /**
     * Assigns a delivery driver to this order.
     *
     * @param assignedDriver the driver assigned to the order
     * @throws IllegalArgumentException if the driver is null
     */
    public void setAssignedDriver(Driver assignedDriver)
    {
        if (assignedDriver == null) {
            throw new IllegalArgumentException("Assigned driver cannot be null");
        }
        this.assignedDriver = assignedDriver;
    }
    /**
     * Updates the order status if the requested transition is valid.
     *
     * <p>The permitted transitions are:</p>
     * <ul>
     *     <li>PENDING to CONFIRMED or CANCELLED</li>
     *     <li>CONFIRMED to PREPARING</li>
     *     <li>PREPARING to READY</li>
     *     <li>READY to OUT_FOR_DELIVERY</li>
     *     <li>OUT_FOR_DELIVERY to DELIVERED</li>
     * </ul>
     *
     * @param newStatus the requested new status
     * @throws IllegalArgumentException if the new status is null
     * @throws IllegalStateException if the current order is delivered or
     *         cancelled, or the requested transition is invalid
     */

    public void updateStatus(OrderStatus newStatus)
    {
        if (newStatus == null)
        {
            throw new IllegalArgumentException("New status cannot be null");
        }

        if (this.orderStatus == OrderStatus.DELIVERED)
        {
            throw new IllegalStateException("Delivered orders cannot be modified");
        }

        if (this.orderStatus == OrderStatus.CANCELLED)
        {
            throw new IllegalStateException("Cancelled orders cannot be modified");
        }

        boolean isValidTransition = switch (this.orderStatus)
        {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PREPARING;
            case PREPARING -> newStatus == OrderStatus.READY;
            case READY -> newStatus == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };

        if (!isValidTransition)
        {
            throw new IllegalStateException("Invalid status transition from " + this.orderStatus + " to " + newStatus);
        }

        this.orderStatus = newStatus;
    }
    /**
     * Places the order using the system's current date and time service.
     *
     * @throws IllegalArgumentException if the order fails validation
     */
    public void placeOrder()
    {

        placeOrder(new SystemDateTimeService());
    }
    /**
     * Validates and places the order using the specified date and time service.
     *
     * <p>The method validates type-specific rules, order items, the delivery
     * address, delivery zone, subtotal, minimum order value, menu item
     * availability, and restaurant menu membership. If validation succeeds,
     * the order is added to the customer's order list if it is not already
     * present.</p>
     *
     * @param dateTimeService the service used for date and time-dependent rules
     * @throws IllegalArgumentException if any order validation fails
     */
    public void placeOrder(DateTimeService dateTimeService)
    {
        validateTypeSpecificRules(dateTimeService);
        if (!restaurant.isOpen())
        {
            throw new IllegalArgumentException(
                    "Cannot place an order because the restaurant is closed"
            );
        }

        if (orderitems.isEmpty())
        {
            throw new IllegalArgumentException("Order cannot be empty");
        }
        Address address = customer.getAddress();

        if (address == null
                || address.getStreet() == null
                || address.getStreet().trim().isEmpty()
                || address.getCity() == null
                || address.getCity().trim().isEmpty()
                || address.getZone() == null
                || address.getZone().trim().isEmpty())
        {
            throw new IllegalArgumentException("Invalid delivery address");
        }

        if (restaurant.getDeliveryZone() == null
                || !restaurant.getDeliveryZone().equalsIgnoreCase(address.getZone().trim()))
        {
            throw new IllegalArgumentException("Restaurant does not deliver to this zone");
        }
        if (!Double.isFinite(getTotal()) || getTotal() < 0.0) {
            throw new IllegalArgumentException("Order total must be finite and non-negative");
        }
        if (getTotal() < restaurant.getMinimumOrderValue())
        {
            throw new IllegalArgumentException("Order is below the minimum order value");
        }

        for (OrderItem item : orderitems)
        {
            if (!item.getMenuItem().isAvailable())
            {
                throw new IllegalArgumentException("Cannot order an unavailable menu item");
            }

            if (!restaurant.getMenuItems()
                    .contains(item.getMenuItem()))
            {
                throw new IllegalArgumentException("Menu item does not belong to this restaurant");
            }
        }
        if (!customer.getOrders().contains(this))
        {
            customer.addOrder(this);
        }
    }
    /**
     * Cancels this order if its current status is PENDING.
     *
     * @throws IllegalStateException if the order is not pending
     */
    public void cancelOrder()
    {
        if (orderStatus == OrderStatus.PENDING)
        {
            this.orderStatus = OrderStatus.CANCELLED;
        }
        else
        {
            throw new IllegalStateException("Only pending orders can be cancelled");
        }
    }
    /**
     * Returns the additional fee associated with the order type.
     *
     * <p>The base implementation returns zero. Subclasses can override this
     * method to provide additional fees for specialized order types.</p>
     *
     * @return the type-specific fee
     */
    public double getTypeSpecificFee()
    {

        return 0.0;
    }
    /**
     * Validates rules specific to the order type.
     *
     * <p>The base implementation does not apply additional rules.
     * Subclasses can override this method to validate their own requirements.</p>
     *
     * @param dateTimeService the service used for date and time-dependent rules
     */
    public void validateTypeSpecificRules(DateTimeService dateTimeService)
    {
        // No additional type-specific rules for a standard order.

    }
}

