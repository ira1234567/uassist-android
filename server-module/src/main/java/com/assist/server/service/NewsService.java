package com.assist.server.service;

import com.assist.server.model.News;
import com.assist.server.model.User;
import com.assist.server.repo.NewsRepository;
import com.assist.server.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {
    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    public List<News> getNewsForUser(String firebaseUid, LocalDate date) {
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getCity() == null) {
            return List.of();
        }

        Long cityId = user.getCity().getId();

        if (date != null) {
            return newsRepository.findAllByCityIdAndPublishedAtBetween(
                    cityId, date.atStartOfDay(), date.atTime(LocalTime.MAX)
            );
        }
        return newsRepository.findAllByCityIdOrderByPublishedAtDesc(cityId);
    }
}
