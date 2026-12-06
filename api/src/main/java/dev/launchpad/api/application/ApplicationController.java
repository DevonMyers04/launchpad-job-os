package dev.launchpad.api.application;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> create(Authentication authentication,
                                                      @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.create(authentication.getName(), request));
    }

    @GetMapping
    public PagedModel<ApplicationResponse> list(Authentication authentication,
                                                @RequestParam(required = false) ApplicationStatus status,
                                                @RequestParam(required = false) ProcessType processType,
                                                @RequestParam(required = false) String q,
                                                @PageableDefault(size = 20, sort = "updatedAt",
                                                        direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(applicationService.list(authentication.getName(), status, processType, q, pageable));
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(Authentication authentication, @PathVariable UUID id) {
        return applicationService.get(authentication.getName(), id);
    }

    @PutMapping("/{id}")
    public ApplicationResponse update(Authentication authentication, @PathVariable UUID id,
                                      @Valid @RequestBody ApplicationRequest request) {
        return applicationService.update(authentication.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable UUID id) {
        applicationService.delete(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}