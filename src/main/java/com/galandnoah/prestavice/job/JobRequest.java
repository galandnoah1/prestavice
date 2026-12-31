package com.galandnoah.prestavice.job;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobRequest {
    private long userId;
    private String title;
    private String description;
    private String service;
    private String city;
    private String address;
    private String toCall;
}
