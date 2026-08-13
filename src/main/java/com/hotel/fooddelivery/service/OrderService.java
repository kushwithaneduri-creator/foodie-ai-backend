package com.hotel.fooddelivery.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotel.fooddelivery.entity.MenuItem;
import com.hotel.fooddelivery.entity.Order;
import com.hotel.fooddelivery.entity.User;
import com.hotel.fooddelivery.repository.MenuItemRepository;
import com.hotel.fooddelivery.repository.OrderRepository;
import com.hotel.fooddelivery.repository.UserRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserRepository userRepository;

    public String placeOrder(String userEmail, String itemName, int quantity) {
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        if (userOpt.isEmpty()) return "Could not find your account.";

        List<MenuItem> matches = menuItemRepository.findAll().stream()
            .filter(m -> m.getItemName().equalsIgnoreCase(itemName))
            .toList();

        if (matches.isEmpty()) {
            return "Sorry, we don't have an item called '" + itemName + "' on the menu.";
        }

        MenuItem item = matches.get(0);

        Order order = new Order();
        order.setUser(userOpt.get());
        order.setMenuItem(item);
        order.setQuantity(quantity);
        order.setStatus("PLACED");
        order.setOrderedAt(LocalDateTime.now());
        orderRepository.save(order);

        double total = item.getPrice() * quantity;
        return "Order placed successfully! " + quantity + "x " + item.getItemName() +
               " from " + item.getRestaurant().getName() + " — total ₹" + total +
               ". Order ID: " + order.getId();
    }

    public String checkLatestOrderStatus(String userEmail) {
        Optional<Order> orderOpt = orderRepository.findTopByUser_EmailOrderByOrderedAtDesc(userEmail);

        if (orderOpt.isEmpty()) {
            return "You don't have any orders yet.";
        }

        Order order = orderOpt.get();
        return "Order #" + order.getId() + ": " + order.getQuantity() + "x " +
               order.getMenuItem().getItemName() + " — Status: " + order.getStatus();
    }
}