package com.galandnoah.prestavice.job;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCityAndService(String city, String service);
    Optional<Job> findByCity(String city);
    Optional<Job> findByService(String service);
    List<Job> findByUserId(long userId);
}
