package com.hotel.fooddelivery.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.hotel.fooddelivery.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_EmailOrderByOrderedAtDesc(String email);
    Optional<Order> findTopByUser_EmailOrderByOrderedAtDesc(String email);
}