package com.hotel.fooddelivery.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.hotel.fooddelivery.entity.FaqEntry;

@Repository
public interface FaqRepository extends JpaRepository<FaqEntry, Long> {

    @Query("SELECT DISTINCT f FROM FaqEntry f WHERE " +
           "LOWER(f.question) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(f.keywords) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<FaqEntry> searchExact(@Param("query") String query);

    default List<FaqEntry> search(String query) {
        List<FaqEntry> exact = searchExact(query);
        if (!exact.isEmpty()) return exact;

        for (String word : query.split("\\s+")) {
            if (word.length() < 3) continue;
            List<FaqEntry> partial = searchExact(word);
            if (!partial.isEmpty()) return partial;
        }
        return List.of();
    }
}