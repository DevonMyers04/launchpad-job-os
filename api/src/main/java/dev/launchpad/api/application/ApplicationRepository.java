package dev.launchpad.api.application;

import dev.launchpad.api.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    Optional<Application> findByIdAndUser(UUID id, User user);

    @Query("""
            select a from Application a
            where a.user = :user
              and (:status is null or a.status = :status)
              and (:processType is null or a.processType = :processType)
              and (:q is null
                    or lower(a.company) like lower(concat('%', cast(:q as string), '%'))
                    or lower(a.roleTitle) like lower(concat('%', cast(:q as string), '%')))
            """)
    Page<Application> search(@Param("user") User user,
                             @Param("status") ApplicationStatus status,
                             @Param("processType") ProcessType processType,
                             @Param("q") String q,
                             Pageable pageable);
}