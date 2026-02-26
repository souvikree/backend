package ai.tracelearn.systembrain.repository;

import ai.tracelearn.systembrain.domain.Session;
import ai.tracelearn.systembrain.domain.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {

    Page<Session> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    List<Session> findByStatus(SessionStatus status);

    List<Session> findByUserIdAndStatusIn(UUID userId, List<SessionStatus> statuses);

    long countByUserIdAndStatusIn(UUID userId, List<SessionStatus> statuses); // ✅ ADD THIS

    @Query("SELECT s FROM Session s WHERE s.createdAt < :cutoff AND s.status IN :statuses")
    List<Session> findStaleSessionsForCleanup(
            @Param("cutoff") Instant cutoff,
            @Param("statuses") List<SessionStatus> statuses
    );

    @Query("SELECT s FROM Session s WHERE s.status IN :statuses AND s.updatedAt < :cutoff")
    List<Session> findExpiredSessions(
            @Param("statuses") List<SessionStatus> statuses,
            @Param("cutoff") Instant cutoff
    );

    @Query("SELECT COUNT(s) FROM Session s WHERE s.user.id = :userId")
    long countByUserId(@Param("userId") UUID userId);

    long countByUserIdAndStatus(UUID userId, SessionStatus status);
}