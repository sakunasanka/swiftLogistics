package com.swiftlogic.esb.Flows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftlogic.esb.Adaptor.CmsAdaptorClient;
import com.swiftlogic.esb.Adaptor.RosAdaptorClient;
import com.swiftlogic.esb.Adaptor.WmsAdaptorClient;
import com.swiftlogic.esb.Interface.SagaStateRepository;
import com.swiftlogic.esb.Models.*;
import com.swiftlogic.esb.Models.Package;
import com.swiftlogic.esb.Orchestrator.SagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class IntegrationFlowServices {

    private final CmsAdaptorClient cmsAdaptorClient;
    private final WmsAdaptorClient wmsAdaptorClient;
    private final RosAdaptorClient rosAdaptorClient;
    private final KafkaTemplate<String, IntegrationMessage<?>> kafkaTemplate;
    private final SagaStateRepository sagaStateRepository;
    private final SagaOrchestrator sagaOrchestrator;

    private final ObjectMapper objectMapper = new ObjectMapper();

    //Entry point for new order processing
    @ServiceActivator(inputChannel = "newOrderChannel")
    @Transactional
    public void processNewOrder(Message<?> message) {
        log.info("Processing new order message, payload type: {}", message.getPayload().getClass().getSimpleName());

        Order order = null;
        String correlationId = null;

        try {
            Object payload = message.getPayload();

            if (payload instanceof IntegrationMessage) {
                IntegrationMessage<?> integrationMessage = (IntegrationMessage<?>) payload;
                correlationId = integrationMessage.getCorrelationId();

                Object innerPayload = integrationMessage.getPayload();
                if (innerPayload instanceof Order) {
                    order = (Order) innerPayload;
                } else if (innerPayload instanceof Map) {
                    order = objectMapper.convertValue(innerPayload, Order.class);
                }
            } else if (payload instanceof Map) {
                Map<?, ?> payloadMap = (Map<?, ?>) payload;
                log.info("Converting LinkedHashMap payload to Order. Keys: {}", payloadMap.keySet());

                if (payloadMap.containsKey("payload") && payloadMap.containsKey("correlationId")) {
                    correlationId = (String) payloadMap.get("correlationId");
                    Object innerPayload = payloadMap.get("payload");

                    if (innerPayload instanceof Order) {
                        order = (Order) innerPayload;
                    } else if (innerPayload instanceof Map) {
                        order = objectMapper.convertValue(innerPayload, Order.class);
                    }
                } else {
                    order = objectMapper.convertValue(payloadMap, Order.class);
                    correlationId = message.getHeaders().get("correlationId", String.class);
                }
            } else if (payload instanceof Order) {
                order = (Order) payload;
                correlationId = message.getHeaders().get("correlationId", String.class);
            }

            if (order == null) {
                log.error("Failed to extract Order from message payload. Payload: {}", payload);
                throw new IllegalArgumentException("Cannot extract Order from message payload");
            }

            // Add detailed validation and logging of the extracted order
            log.info("Successfully extracted order: {}", order);
            log.info("Order validation - orderId: {}, customerId: {}, , packages: {}",
                     order.getOrderId(), order.getCustomerId(), order.getCustomerId(),
                     order.getPackages() != null ? order.getPackages().size() : "null");

            // Validate and fix critical fields before proceeding
            if (order.getOrderId() == null || order.getOrderId().trim().isEmpty()) {
                log.error("Critical Error: Order has null or empty orderId! Order: {}", order);
                throw new IllegalArgumentException("Order must have a valid orderId");
            }

            // CALL SAGA ORCHESTRATION DIRECTLY - no more channel complexity!
            log.info("=== CALLING SAGA ORCHESTRATION DIRECTLY ===");
            processOrderSagaDirectly(order, correlationId);

        } catch (Exception e) {
            log.error("Failed to process new order message", e);
            throw new RuntimeException("Failed to process new order", e);
        }
    }

    // Direct saga orchestration method - no channels needed!
    private void processOrderSagaDirectly(Order order, String correlationId) {
        String sagaId = null;
        try {
            log.info("=== SAGA ORCHESTRATION STARTED ===");
            log.info("Processing order saga for orderId: {}", order.getOrderId());
            log.info("Order details: customerId={}, totalAmount={}, status={}",
                     order.getCustomerId(), order.getTotalAmount(), order.getStatus());

            // Initialize order status if it's null
            if (order.getStatus() == null) {
                order.setStatus(OrderStatus.CREATED);
                log.info("Initialized order status to CREATED for orderId: {}", order.getOrderId());
            }

            // Initialize null fields to avoid validation errors
            if (order.getCustomerId() == null) {
                order.setCustomerId("CUS-" + order.getOrderId());
                log.info("Set customerId from customerId: {}", order.getCustomerId());
            }
            if (order.getOrderDate() == null) {
                order.setOrderDate(java.time.Instant.now());
                log.info("Set orderDate to current time for orderId: {}", order.getOrderId());
            }

            // Start the saga
            sagaId = sagaOrchestrator.startOrderProcessingSaga(order);
            log.info("Saga started with ID: {}", sagaId);

            log.info("=== STARTING CMS STEP ===");
            // Process CMS step directly
            try {
                sagaOrchestrator.updateSagaStatus(sagaId, SagaStatus.CMS_ORDER_CREATED);
                // Set status BEFORE calling CMS to avoid null status error
                order.setStatus(OrderStatus.PROCESSING);
                cmsAdaptorClient.createOrder(order);
                publishOrderStatusUpdate(order, "Order registered in CMS");
                log.info("CMS step completed successfully");
            } catch (Exception e) {
                log.error("CMS step failed for saga: {}", sagaId, e);
                sagaOrchestrator.compensateSaga(sagaId, "CMS");
                return;
            }

            log.info("=== STARTING WMS STEP ===");
            // Process WMS step directly - handle each package individually
            try {
                sagaOrchestrator.updateSagaStatus(sagaId, SagaStatus.WMS_ADD_PACKAGE);
                order.setStatus(OrderStatus.IN_WAREHOUSE);

                // Process each package individually for WMS
                if (order.getPackages() != null && !order.getPackages().isEmpty()) {
                    for (Package pkg : order.getPackages()) {
                        log.info("Adding package {} to WMS for order {}", pkg.getPackageId(), order.getOrderId());
                        addPackageToWms(order, pkg);
                    }
                } else {
                    log.warn("No packages found in order {} for WMS processing", order.getOrderId());
                }

                publishOrderStatusUpdate(order, "Package(s) added to WMS");
                log.info("WMS step completed successfully");
            } catch (Exception e) {
                log.error("WMS step failed for saga: {}", sagaId, e);
                sagaOrchestrator.compensateSaga(sagaId, "WMS");
                return;
            }

            log.info("=== STARTING ROS STEP ===");
            // Process ROS step directly
            try {

                sagaOrchestrator.updateSagaStatus(sagaId, SagaStatus.ROS_ADD_DELIVERY_POINTS);
                // Set status BEFORE calling ROS
                RosRequest rosRequest = RosRequest.builder()
                                .orderId(order.getOrderId())
                                .address(order.getCustomerAddress())
                                .build();

                order.setStatus(OrderStatus.ROUTE_PLANNED);
                rosAdaptorClient.addDeliveryPoints(rosRequest);
                publishOrderStatusUpdate(order, "Delivery points added to ROS");
                log.info("ROS step completed successfully");
            } catch (Exception e) {
                log.error("ROS step failed for saga: {}", sagaId, e);
                sagaOrchestrator.compensateSaga(sagaId, "ROS");
                return;
            }

            // Complete the saga
            sagaOrchestrator.completeSaga(sagaId);
            log.info("=== SAGA COMPLETED SUCCESSFULLY: {} ===", sagaId);

        } catch (Exception e) {
            log.error("=== SAGA ORCHESTRATION FAILED for saga: {} ===", sagaId, e);
            if (sagaId != null) {
                sagaOrchestrator.compensateSaga(sagaId, "ORCHESTRATION_ERROR");
            }
        }
    }

    // Helper method to add individual package to WMS
    private void addPackageToWms(Order order, Package pkg) {
        try {
            // Create a simplified package object that WMS expects
            PackageRequest packageRequest = PackageRequest.builder()
                    .packageId(pkg.getPackageId())
                    .orderId(order.getOrderId())
                    .weight(pkg.getWeight())
                    .dimensions(pkg.getDimensions())
                    .customerId(order.getCustomerId())
                    .build();

            wmsAdaptorClient.addPackageRequest(packageRequest);
            log.info("Successfully added package {} to WMS", pkg.getPackageId());
        } catch (Exception e) {
            log.error("Failed to add package {} to WMS: {}", pkg.getPackageId(), e.getMessage());
            throw e;
        }
    }

    private void publishOrderStatusUpdate(Order order, String description) {
        log.info("[ IF ] Order status updated: {} - {}", order.getOrderId(), description);
    }
}
