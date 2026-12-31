package com.galandnoah.prestavice.job;

import com.galandnoah.prestavice.auth.entity.User;
import com.galandnoah.prestavice.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


@Component
@RequiredArgsConstructor
public class JobMapper {
    private final UserRepository userRepository;

    public Job toEntity(JobRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .service(request.getService())
                .city(request.getCity())
                .address(request.getAddress())
                .toCall(request.getToCall())
                .isActive(true)
                .user(user)
                .build();
    }

    public JobResponse toResponse(Job job) {

        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .service(job.getService())
                .city(job.getCity())
                .address(job.getAddress())
                .toCall(job.getToCall())
                .isActive(job.getIsActive())
                .createdAt(job.getCreatedAt())
                .userId(job.getUser().getId())
                .username(job.getUser().getFirstname() + " " + job.getUser().getLastname())
                .build();
    }
}
