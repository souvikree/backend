package ai.tracelearn.systembrain.service;

import ai.tracelearn.systembrain.domain.*;
import ai.tracelearn.systembrain.dto.SessionDetailResponse;
import ai.tracelearn.systembrain.dto.SessionStatusResponse;
import ai.tracelearn.systembrain.exception.ResourceNotFoundException;
import ai.tracelearn.systembrain.mapper.SessionMapper;
import ai.tracelearn.systembrain.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SessionMapper sessionMapper;

    @Transactional
    public Session createSession(User user, String language, String workspacePath,
                                  String originalCode, String originalLogs, String originalFilename) {
        Session session = Session.builder()
                .user(user)
                .language(language.toLowerCase())
                .status(SessionStatus.CREATED)
                .retryCount(0)
                .workspacePath(workspacePath)
                .originalCode(originalCode)
                .originalLogs(originalLogs)
                .originalFilename(originalFilename)
                .build();

        session = sessionRepository.save(session);
        log.info("Session created: {} for user: {}", session.getId(), user.getId());
        return session;
    }

    @Transactional(readOnly = true)
    public Session getSessionEntity(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", sessionId.toString()));
    }

    /**
     * Lightweight status fetch — for polling during pipeline execution.
     * Returns only sessionId, status, retryCount, language, timestamps.
     */
    @Transactional(readOnly = true)
    public SessionStatusResponse getSessionStatus(UUID sessionId) {
        Session session = getSessionEntity(sessionId);
        return sessionMapper.toStatusResponse(session);
    }

    /**
     * Full detail fetch — for the analysis/detail view.
     * Returns all fields including originalCode, originalLogs, aiAnalysis, attempts.
     */
    @Transactional(readOnly = true)
    public SessionDetailResponse getSessionDetail(UUID sessionId) {
        Session session = getSessionEntity(sessionId);
        return sessionMapper.toDetailResponse(session);
    }

    /**
     * Used by SessionController.getSessionResponse() — maps to full detail.
     * Kept so existing call sites outside the controller don't break.
     */
    @Transactional(readOnly = true)
    public SessionDetailResponse getSessionResponse(UUID sessionId) {
        return getSessionDetail(sessionId);
    }

    /**
     * List view returns lightweight status — no code blobs in paginated lists.
     */
    @Transactional(readOnly = true)
    public Page<SessionStatusResponse> getUserSessions(UUID userId, Pageable pageable) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(sessionMapper::toStatusResponse);
    }

    @Transactional
    public void updateSessionStatus(UUID sessionId, SessionStatus status) {
        Session session = getSessionEntity(sessionId);
        session.setStatus(status);
        sessionRepository.save(session);
        log.info("Session {} status updated to {}", sessionId, status);
    }

    @Transactional
    public void incrementRetryCount(UUID sessionId) {
        Session session = getSessionEntity(sessionId);
        session.setRetryCount(session.getRetryCount() + 1);
        sessionRepository.save(session);
        log.info("Session {} retry count incremented to {}", sessionId, session.getRetryCount());
    }

    @Transactional(readOnly = true)
    public int getRetryCount(UUID sessionId) {
        return getSessionEntity(sessionId).getRetryCount();
    }
}