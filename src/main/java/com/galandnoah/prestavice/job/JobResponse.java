package com.galandnoah.prestavice.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobResponse {
    private String description;
    private String title;
    private String service;
    private String city;
    private String address;
    private String toCall;
    private Boolean isActive;
    private long id;
    private long userId;
    private String username;
    private Timestamp createdAt;
}
