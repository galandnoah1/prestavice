package com.galandnoah.prestavice.job;

import com.galandnoah.prestavice.common.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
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
public class JobService {
    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    // CREATE REQUEST
    public JobResponse create(JobRequest requestDTO) {

        Job job = jobMapper.toEntity(requestDTO);
        Job saved = jobRepository.save(job);
        log.info("Nouvelle requête créée avec l'id {}", saved.getId());
        return jobMapper.toResponse(saved);
    }

    // GET REQUEST BY CITY AND SERVICE
    @Transactional
    public List<JobResponse> getRequestByCityAndService(String city, String service) {
        return jobRepository.findByCityAndService(city, service)
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    // GET REQUEST BY CITY
    public List<JobResponse> getRequestByCity(String city) {
        return jobRepository.findByCity(city)
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    // GET REQUEST BY ID
    public JobResponse getRequestById( long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requête introuvable avec l'id : " + id));
        return jobMapper.toResponse(job);
    }

    // UPDATE REQUEST
    public JobResponse update( long id, JobRequest requestDTO) {
        Job existing = jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requête introuvable avec l'id : " + id));

        existing.setDescription(requestDTO.getDescription());
        existing.setService(requestDTO.getService());
        existing.setCity(requestDTO.getCity());
        existing.setAddress(requestDTO.getAddress());
        existing.setToCall(requestDTO.getToCall());

        Job updated = jobRepository.save(existing);
        log.info("Requête {} mise à jour", id);
        return jobMapper.toResponse(updated);
    }

    // DELETE REQUEST
    public void delete( long id) {
        if (!jobRepository.existsById(id)) {
            throw new EntityNotFoundException("Requête introuvable avec l'id : " + id);
        }
        jobRepository.deleteById(id);
        log.info("Requête {} supprimée", id);
    }

    // GET REQUEST BY SERVICE
    public List<JobResponse> getRequestByService(String service) {
        return jobRepository.findByService(service)
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    // GET ALL REQUESTS
    public List<JobResponse> getAllRequest() {
        return jobRepository.findAll()
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    // GET REQUEST PER USER
    @Transactional
    public List<JobResponse> getRequestPerUser( long userId) {
        return jobRepository.findByUserId(userId)
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Transactional
    public JobResponse markAsCompleted( long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requête introuvable avec l'id : " + id));

        long currentUserId = SecurityUtils.getCurrentUserId();
        if ((job.getUser().getId() != currentUserId) && !SecurityUtils.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez modifier que vos propres requêtes");
        }

        job.setIsActive(false);
        Job updated = jobRepository.save(job);
        log.info("Requête {} marquée comme terminée", id);

        return jobMapper.toResponse(updated);
    }
}
