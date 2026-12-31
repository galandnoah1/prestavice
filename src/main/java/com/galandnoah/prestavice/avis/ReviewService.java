package com.galandnoah.prestavice.avis;

import com.galandnoah.prestavice.avis.dto.ReviewResponse;
import com.galandnoah.prestavice.avis.dto.ReviewRequest;
import com.galandnoah.prestavice.avis.entity.Review;
import com.galandnoah.prestavice.common.Response;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;

    // CREATE AVIS
    @Transactional
    public Response<ReviewResponse> create(ReviewRequest request) {
        log.info("Création d'un avis pour l'artisan {}", request.getArtisanId());

        if (reviewRepository.existsByArtisanIdAndUserId(request.getArtisanId(), request.getUserId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous avez déjà laissé un avis pour cet artisan");
        }

        Review review = reviewMapper.toEntity(request);
        Review saved = reviewRepository.save(review);
        log.info("Avis {} créé avec succès", saved.getId());

        return Response.<ReviewResponse>builder()
                .responseCode(HttpStatus.CREATED.value())
                .responseMessage("Avis créé avec succès")
                .data(reviewMapper.toResponse(saved))
                .build();
    }
    // GET AVIS BY ARTISAN
    @Transactional
    public Response<List<ReviewResponse>> getByArtisan( long artisanId) {
        List<ReviewResponse> data = reviewRepository.findByArtisanId(artisanId)
                .stream()
                .map(reviewMapper::toResponse)
                .toList();

        return Response.<List<ReviewResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Avis récupérés avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();
    }

    // GET AVIS BY USER
    @Transactional
    public Response<List<ReviewResponse>> getByUser( long userId) {
        List<ReviewResponse> data = reviewRepository.findByUserId(userId)
                .stream()
                .map(reviewMapper::toResponse)
                .toList();

        return Response.<List<ReviewResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Avis récupérés avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();
    }

    // GET AVERAGE RATING FOR ARTISAN
    public Response<Double> getAverageRating( long artisanId) {
        Double average = reviewRepository.findAverageRatingByArtisanId(artisanId);

        return Response.<Double>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Note moyenne calculée avec succès")
                .data(average != null ? average : 0.0)
                .build();
    }

    // DELETE AVIS
    public void delete( long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Avis introuvable");
        }
        reviewRepository.deleteById(id);
        log.info("Avis {} supprimé", id);
    }
}