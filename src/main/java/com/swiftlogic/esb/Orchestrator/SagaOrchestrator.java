package com.swiftlogic.esb.Orchestrator;

import com.swiftlogic.esb.Interface.SagaStateRepository;
import com.swiftlogic.esb.Models.Order;
import com.swiftlogic.esb.Models.SagaState;
import com.swiftlogic.esb.Models.SagaStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SagaOrchestrator {

    private final SagaStateRepository sagaStateRepository;

    /**
     * Starts a new saga for an order.
     * @param order The order payload.
     * @return The unique sagaId for the new saga.
     */
    @Transactional
    public String startOrderProcessingSaga(Order order) {
        String sagaId = UUID.randomUUID().toString();
        SagaState sagaState = SagaState.builder()
                .sagaId(sagaId)
                .orderId(order.getOrderId())
                .status(SagaStatus.STARTED)
                .startedAt(LocalDateTime.now())
                .build();
        SagaState saved = sagaStateRepository.save(sagaState);
        log.info("[ SO ] Saga saved with id: {}", saved.getSagaId());
        log.info("[ SO ] Saga started with ID: {} for order: {}", sagaId, order.getOrderId());
        return sagaId;
    }

    /**
     * Updates the status of an existing saga.
     * @param sagaId The unique ID of the saga.
     * @param newStatus The new status to set.
     */
    @Transactional
    public void updateSagaStatus(String sagaId, SagaStatus newStatus) {
        sagaStateRepository.findById(sagaId).ifPresent(sagaState -> {
            sagaState.setStatus(newStatus);
            sagaStateRepository.save(sagaState);
            log.info("[ SO ] Saga {} status updated to {}", sagaId, newStatus);
        });
    }

    /**
     * Completes a saga successfully.
     * @param sagaId The unique ID of the saga.
     */
    @Transactional
    public void completeSaga(String sagaId) {
        sagaStateRepository.findById(sagaId).ifPresent(sagaState -> {
            sagaState.setStatus(SagaStatus.COMPLETED);
            sagaState.setCompletedAt(LocalDateTime.now());
            sagaStateRepository.save(sagaState);
            log.info("[ SO ]Saga {} completed successfully", sagaId);
        });
    }

    /**
     * Fails a saga and initiates compensation.
     * @param sagaId The unique ID of the saga.
     * @param failedStep The name of the microservice that failed.
     */
    @Transactional
    public void compensateSaga(String sagaId, String failedStep) {
        sagaStateRepository.findById(sagaId).ifPresent(sagaState -> {
            sagaState.setStatus(SagaStatus.FAILED);
            sagaState.setFailedAt(LocalDateTime.now());
            sagaState.setFailedStep(failedStep);
            sagaStateRepository.save(sagaState);
            log.warn("[ SO ] Saga {} failed at step: {}. Compensation logged - implement actual compensation logic as needed", sagaId, failedStep);

            // TODO: Implement actual compensation logic here
            // For now, we just log the compensation need
            // In a full implementation, you could:
            // - Call compensation methods directly on the adaptor clients
            // - Send compensation commands to external services
            // - Publish compensation events to Kafka
        });
    }
}
