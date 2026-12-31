package com.galandnoah.prestavice.artisan.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtisanResponse {
    private long id;
    private String lastname;
    private String firstname;
    private String email;
    private String phoneNumber;
    private String city;
    private String service;
    private String bio;
    @JsonProperty("is_certified")
    private Boolean isCertified;
}
