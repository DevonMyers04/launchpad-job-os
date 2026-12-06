package dev.launchpad.api.application;

import dev.launchpad.api.auth.AuthService;
import dev.launchpad.api.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final AuthService authService;

    public ApplicationService(ApplicationRepository applicationRepository, AuthService authService) {
        this.applicationRepository = applicationRepository;
        this.authService = authService;
    }

    @Transactional
    public ApplicationResponse create(String ownerEmail, ApplicationRequest request) {
        User owner = authService.getByEmail(ownerEmail);
        Application application = new Application(owner, request.company().trim(), request.roleTitle().trim());
        apply(request, application);
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> list(String ownerEmail, ApplicationStatus status,
                                          ProcessType processType, String q, Pageable pageable) {
        User owner = authService.getByEmail(ownerEmail);
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return applicationRepository.search(owner, status, processType, query, pageable)
                .map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse get(String ownerEmail, UUID id) {
        return ApplicationResponse.from(findOwned(ownerEmail, id));
    }

    @Transactional
    public ApplicationResponse update(String ownerEmail, UUID id, ApplicationRequest request) {
        Application application = findOwned(ownerEmail, id);
        application.setCompany(request.company().trim());
        application.setRoleTitle(request.roleTitle().trim());
        apply(request, application);
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional
    public void delete(String ownerEmail, UUID id) {
        applicationRepository.delete(findOwned(ownerEmail, id));
    }

    private Application findOwned(String ownerEmail, UUID id) {
        User owner = authService.getByEmail(ownerEmail);
        return applicationRepository.findByIdAndUser(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private void apply(ApplicationRequest request, Application application) {
        application.setLocation(request.location());
        application.setJobUrl(request.jobUrl());
        application.setSource(request.source() != null ? request.source() : ApplicationSource.OTHER);
        application.setStatus(request.status() != null ? request.status() : ApplicationStatus.SAVED);
        application.setProcessType(request.processType() != null ? request.processType() : ProcessType.UNKNOWN);
        application.setSalaryRange(request.salaryRange());
        application.setDateApplied(request.dateApplied());
        application.setDeadlineAt(request.deadlineAt());
        application.setDeadlineLabel(request.deadlineLabel());
        application.setNotes(request.notes());
    }
}