package com.galandnoah.prestavice.avis;

import com.galandnoah.prestavice.artisan.entity.Artisan;
import com.galandnoah.prestavice.artisan.repository.ArtisanRepository;
import com.galandnoah.prestavice.auth.entity.User;
import com.galandnoah.prestavice.auth.repository.UserRepository;
import com.galandnoah.prestavice.avis.dto.ReviewResponse;
import com.galandnoah.prestavice.avis.dto.ReviewRequest;
import com.galandnoah.prestavice.avis.entity.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class ReviewMapper {

    private final ArtisanRepository artisanRepository;
    private final UserRepository userRepository;

    public Review toEntity(ReviewRequest request) {
        Artisan artisan = artisanRepository.findById(request.getArtisanId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artisan introuvable"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        return Review.builder()
                .rating(request.getRating())
                .comment(request.getComment())
                .artisan(artisan)
                .user(user)
                .build();
    }

    public ReviewResponse toResponse(Review review) {
        Artisan artisan = review.getArtisan();
        User artisanUser = artisan.getUser();

        return ReviewResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .artisanId(artisan.getId())
                .artisanFirstname(artisanUser.getFirstname())
                .artisanLastname(artisanUser.getLastname())
                .artisanService(artisan.getService())
                .userId(review.getUser().getId())
                .username(review.getUser().getFirstname() + " " + review.getUser().getLastname())
                .createdAt(review.getCreatedAt())
                .build();
    }
}