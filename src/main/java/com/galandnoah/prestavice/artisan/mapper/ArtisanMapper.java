package com.galandnoah.prestavice.artisan.mapper;

import com.galandnoah.prestavice.artisan.dto.ArtisanResponse;
import com.galandnoah.prestavice.artisan.entity.Artisan;
import com.galandnoah.prestavice.auth.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ArtisanMapper {

    public static ArtisanResponse toResponse(Artisan artisan)
    {
        User user = artisan.getUser();
        return ArtisanResponse.builder()
                .id(artisan.getId())
                .bio(artisan.getBio())
                .lastname(user.getLastname())
                .firstname(user.getFirstname())
                .email(user.getEmail())
                .city(artisan.getCity())
                .service(artisan.getService())
                .phoneNumber(artisan.getPhoneNumber())
                .isCertified(artisan.getIsCertified())
                .build();
    }
}
