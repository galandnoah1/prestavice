package com.galandnoah.prestavice.avis;

import com.galandnoah.prestavice.avis.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByArtisanId(long artisanId);

    List<Review> findByUserId(long userId);

    @Query("SELECT AVG(a.rating) FROM Review a WHERE a.artisan.id = :artisanId")
    Double findAverageRatingByArtisanId(@Param("artisanId") long artisanId);

    boolean existsByArtisanIdAndUserId(long artisanId, long userId);
}