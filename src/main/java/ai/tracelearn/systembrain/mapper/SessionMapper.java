package ai.tracelearn.systembrain.mapper;

import ai.tracelearn.systembrain.domain.AiAnalysis;
import ai.tracelearn.systembrain.domain.ExecutionAttempt;
import ai.tracelearn.systembrain.domain.Session;
import ai.tracelearn.systembrain.dto.AiAnalysisResponse;
import ai.tracelearn.systembrain.dto.ExecutionAttemptResponse;
import ai.tracelearn.systembrain.dto.SessionDetailResponse;
import ai.tracelearn.systembrain.dto.SessionStatusResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SessionMapper {

    /**
     * Lightweight status mapping — for polling.
     * Maps only: sessionId, status, retryCount, language, createdAt, updatedAt.
     * Excludes code, logs, analysis, attempts.
     */
    @Mapping(source = "id", target = "sessionId")
    SessionStatusResponse toStatusResponse(Session session);

    /**
     * Full detail mapping — for the analysis/detail tab.
     * Maps all fields including originalCode, originalLogs, aiAnalysis, attempts.
     */
    @Mapping(source = "id", target = "sessionId")
    SessionDetailResponse toDetailResponse(Session session);

    /**
     * Alias for toDetailResponse() — keeps call sites in OrchestrationService
     * and AsyncPipelineExecutor compiling without touching those files.
     * Points to SessionDetailResponse, SessionResponse class is gone.
     */
    @Mapping(source = "id", target = "sessionId")
    SessionDetailResponse toResponse(Session session);

    ExecutionAttemptResponse toExecutionResponse(ExecutionAttempt attempt);

    List<ExecutionAttemptResponse> toExecutionResponseList(List<ExecutionAttempt> attempts);

    AiAnalysisResponse toAnalysisResponse(AiAnalysis analysis);
}