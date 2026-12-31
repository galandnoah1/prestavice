package com.galandnoah.prestavice.job;

import com.galandnoah.prestavice.common.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Requests", description = "Gestion des demandes de service (requests)")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @Operation(summary = "Créer une nouvelle requête")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<Response<JobResponse>> create(@RequestBody JobRequest requestDTO) {
        log.info("POST /api/requests - création d'une requête pour userId={}", requestDTO.getUserId());

        JobResponse data = jobService.create(requestDTO);

        Response<JobResponse> response = Response.<JobResponse>builder()
                .responseCode(HttpStatus.CREATED.value())
                .responseMessage("Requête créée avec succès")
                .data(data)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une requête par son id")
    public ResponseEntity<Response<JobResponse>> getById(@PathVariable  long id) {
        log.info("GET /api/requests/{} - récupération par id", id);

        JobResponse data = jobService.getRequestById(id);

        Response<JobResponse> response = Response.<JobResponse>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requête récupérée avec succès")
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/city")
    @PreAuthorize("hasRole('ROLE_ARTISAN)")
    @Operation(summary = "Récupérer les requêtes par ville")
    public ResponseEntity<Response<List<JobResponse>>> getByCity(@RequestParam String city) {
        log.info("GET /api/requests/city/{} - récupération par ville", city);

        List<JobResponse> data = jobService.getRequestByCity(city);

        Response<List<JobResponse>> response = Response.<List<JobResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requêtes récupérées avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/service")
    @PreAuthorize("hasRole('ROLE_ARTISAN')")
    @Operation(summary = "Récupérer les requêtes par service")
    public ResponseEntity<Response<List<JobResponse>>> getByService(@RequestParam String service) {
        log.info("GET /api/requests/service/{} - récupération par service", service);

        List<JobResponse> data = jobService.getRequestByService(service);

        Response<List<JobResponse>> response = Response.<List<JobResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requêtes récupérées avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Récupérer les requêtes par ville et service")
    @PreAuthorize("hasRole('ROLE_ARTISAN')")
    public ResponseEntity<Response<List<JobResponse>>> getByCityAndService(
            @RequestParam String city,
            @RequestParam String service) {
        log.info("GET /api/requests/search?city={}&service={} - récupération par ville et service", city, service);

        List<JobResponse> data = jobService.getRequestByCityAndService(city, service);

        Response<List<JobResponse>> response = Response.<List<JobResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requêtes récupérées avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une requête existante")
    public ResponseEntity<Response<JobResponse>> update(
            @PathVariable  long id,
            @RequestBody JobRequest requestDTO) {
        log.info("PUT /api/requests/{} - mise à jour", id);

        JobResponse data = jobService.update(id, requestDTO);

        Response<JobResponse> response = Response.<JobResponse>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requête mise à jour avec succès")
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une requête")
    @PreAuthorize("hasRole('ROLE_ARTISAN')")
    public ResponseEntity<Response<Void>> delete(@PathVariable  long id) {
        log.info("DELETE /api/requests/{} - suppression", id);

        jobService.delete(id);

        Response<Void> response = Response.<Void>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requête supprimée avec succès")
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les requêtes")
    public ResponseEntity<Response<List<JobResponse>>> getAllRequest() {
        log.info("GET /api/requests - récupération de toutes les requêtes");

        List<JobResponse> data = jobService.getAllRequest();

        Response<List<JobResponse>> response = Response.<List<JobResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requêtes récupérées avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer les requêtes d'un utilisateur")
    public ResponseEntity<Response<List<JobResponse>>> getRequestPerUser(@PathVariable  long userId) {
        log.info("GET /api/requests/user/{} - récupération des requêtes de l'utilisateur", userId);

        List<JobResponse> data = jobService.getRequestPerUser(userId);

        Response<List<JobResponse>> response = Response.<List<JobResponse>>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requêtes récupérées avec succès")
                .data(data)
                .totalData((long) data.size())
                .build();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marquer une requête comme terminée")
    public ResponseEntity<Response<JobResponse>> markAsCompleted(@PathVariable  long id) {
        log.info("PATCH /api/v1/requests/{}/complete - marquage comme terminée", id);

        JobResponse data = jobService.markAsCompleted(id);

        Response<JobResponse> response = Response.<JobResponse>builder()
                .responseCode(HttpStatus.OK.value())
                .responseMessage("Requête marquée comme terminée")
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}