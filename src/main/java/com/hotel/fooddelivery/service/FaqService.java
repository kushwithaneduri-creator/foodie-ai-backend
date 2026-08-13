package com.hotel.fooddelivery.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotel.fooddelivery.entity.FaqEntry;
import com.hotel.fooddelivery.repository.FaqRepository;

@Service
public class FaqService {

    @Autowired
    private FaqRepository faqRepository;

    public String search(String query) {
        List<FaqEntry> matches = faqRepository.search(query);

        if (matches.isEmpty()) {
            return "No matching FAQ entry found for: " + query;
        }

        return matches.stream()
            .map(f -> "Q: " + f.getQuestion() + "\nA: " + f.getAnswer())
            .collect(Collectors.joining("\n\n"));
    }
}