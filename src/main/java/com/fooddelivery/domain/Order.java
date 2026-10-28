
package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fooddelivery.service.DateTimeService;
import com.fooddelivery.service.SystemDateTimeService;

public class Order {

    private long id;
    private Customer customer;
    private OrderStatus orderStatus;
    private Restaurant restaurant;
    private List<OrderItem> orderitems;
    private Driver assignedDriver;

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

    public long getid()
    {

        return id;
    }

    public Customer getCustomer()
    {

        return customer;
    }

    public Restaurant getRestaurant()
    {

        return restaurant;
    }

    public OrderStatus getOrderStatus()
    {

        return orderStatus;
    }

    public List<OrderItem> getOrderitems()
    {

        return Collections.unmodifiableList(orderitems);
    }

    public void addOrderItem(OrderItem item)
    {
        if (item == null)
        {
            throw new IllegalArgumentException("Order item cannot be null");
        }

        orderitems.add(item);
    }

    public double getTotal()
    {
        double total = 0.0;

        for (OrderItem item : orderitems)
        {
            total += item.getSubtotal();
        }

        return total;
    }

    public Driver getAssignedDriver()
    {

        return assignedDriver;
    }

    private double deliveryFee = 0.0;
    private double discount = 0.0;

    public double getDeliveryFee()
    {

        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee)
    {
        if (!Double.isFinite(deliveryFee) || deliveryFee < 0.0) {
            throw new IllegalArgumentException("Delivery fee must be finite and non-negative");
        }

        this.deliveryFee = deliveryFee;
    }

    public double getDiscount()
    {

        return discount;
    }

    public void setDiscount(double discount)
    {
        if (!Double.isFinite(discount) || discount < 0.0) {
            throw new IllegalArgumentException("Discount must be finite, non-negative, and no greater than the item subtotal");
        }
        this.discount = discount;
    }

    public double getFinalTotal()
    {

        return getTotal() + deliveryFee + getTypeSpecificFee() - discount;
    }

    public void setAssignedDriver(Driver assignedDriver)
    {
        if (assignedDriver == null) {
            throw new IllegalArgumentException("Assigned driver cannot be null");
        }
        this.assignedDriver = assignedDriver;
    }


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
    public void placeOrder()
    {
        placeOrder(new SystemDateTimeService());
    }

    public void placeOrder(DateTimeService dateTimeService)
    {
        validateTypeSpecificRules(dateTimeService);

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
    public double getTypeSpecificFee()
    {
        return 0.0;
    }

    public void validateTypeSpecificRules(DateTimeService dateTimeService)
    {

    }
}

