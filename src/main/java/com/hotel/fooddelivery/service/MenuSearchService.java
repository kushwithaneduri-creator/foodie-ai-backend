package com.hotel.fooddelivery.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotel.fooddelivery.entity.MenuItem;
import com.hotel.fooddelivery.repository.MenuItemRepository;

@Service
public class MenuSearchService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    public String searchByCategory(String category) {
        List<MenuItem> items = menuItemRepository.findByCategoryIgnoreCase(category);

        if (items.isEmpty()) {
            return "No menu items found for category: " + category;
        }

        return items.stream()
            .map(i -> i.getItemName() + " at " + i.getRestaurant().getName() +
                       " - ₹" + i.getPrice() + " (rating: " + i.getRestaurant().getRating() + ")")
            .collect(Collectors.joining("\n"));
    }
}