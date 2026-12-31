package com.galandnoah.prestavice.avis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponse {
    private long id;
    private Integer rating;
    private String comment;
    private long artisanId;
    private String artisanFirstname;
    private String artisanLastname;
    private String artisanService;
    private long userId;
    private String username;
    private Timestamp createdAt;
}