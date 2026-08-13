package com.hotel.fooddelivery.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hotel.fooddelivery.dto.*;
import com.hotel.fooddelivery.entity.ChatMessage;
import com.hotel.fooddelivery.entity.ChatSession;
import com.hotel.fooddelivery.entity.User;
import com.hotel.fooddelivery.repository.ChatMessageRepository;
import com.hotel.fooddelivery.repository.ChatSessionRepository;
import com.hotel.fooddelivery.repository.UserRepository;
import com.hotel.fooddelivery.service.ModelService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ModelService modelService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    public ChatController(ModelService modelService) {
        this.modelService = modelService;
    }

    // Called when "New Chat" is clicked, or when the page loads/refreshes
    @PostMapping("/session/new")
    public ResponseEntity<?> newSession(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        ChatSession session = new ChatSession();
        session.setUser(user);
        session.setHeading("New Chat");
        session.setCreatedAt(LocalDateTime.now());
        chatSessionRepository.save(session);

        return ResponseEntity.ok(new ChatSessionSummary(
            session.getId(), session.getHeading(), null, session.getCreatedAt()));
    }

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody ChatRequest request, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        ChatSession session = chatSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Session not found"));

        List<MessageItem> history = request.getMessages();
        String reply = modelService.getReply(session.getId(), history);
        String lastUserMessage = history.get(history.size() - 1).getContent();

        boolean isFirstMessage = chatMessageRepository.countBySession_Id(session.getId()) == 0;
        if (isFirstMessage) {
            String title = modelService.generateTitle(lastUserMessage);
            session.setHeading(title);
            chatSessionRepository.save(session);
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setUser(user);
        chatMessage.setSession(session);
        chatMessage.setMessage(lastUserMessage);
        chatMessage.setBotReply(reply);
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessageRepository.save(chatMessage);

        return ResponseEntity.ok(new ChatResponse(reply));
    }

    // Sidebar list — one entry per conversation, only ones with actual messages
    @GetMapping("/sessions")
    public ResponseEntity<?> getSessions(Authentication authentication) {
        String email = authentication.getName();
        List<ChatSession> sessions = chatSessionRepository.findByUser_EmailOrderByCreatedAtDesc(email);

        List<ChatSessionSummary> result = sessions.stream()
            .filter(s -> chatMessageRepository.countBySession_Id(s.getId()) > 0)
            .map(s -> {
                List<ChatMessage> msgs = chatMessageRepository.findBySession_IdOrderByTimestampAsc(s.getId());
                String preview = msgs.isEmpty() ? "" : msgs.get(msgs.size() - 1).getBotReply();
                return new ChatSessionSummary(s.getId(), s.getHeading(), preview, s.getCreatedAt());
            }).toList();

        return ResponseEntity.ok(result);
    }

    // Full conversation for reopening a past chat
    @GetMapping("/session/{id}/messages")
    public ResponseEntity<?> getSessionMessages(@PathVariable Long id) {
        List<ChatMessage> msgs = chatMessageRepository.findBySession_IdOrderByTimestampAsc(id);
        List<ChatHistoryItem> result = msgs.stream()
            .map(m -> new ChatHistoryItem(m.getId(), m.getMessage(), m.getBotReply(), m.getTimestamp()))
            .toList();
        return ResponseEntity.ok(result);
    }
}