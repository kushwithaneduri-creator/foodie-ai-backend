package com.hotel.fooddelivery.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.hotel.fooddelivery.entity.ChatMessage;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByUser_EmailOrderByTimestampAsc(String email);
    List<ChatMessage> findBySession_IdOrderByTimestampAsc(Long sessionId);
    int countBySession_Id(Long sessionId);
}