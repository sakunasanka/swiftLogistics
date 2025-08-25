package com.swiftlogic.esb.Config;

import com.swiftlogic.esb.Interface.TransformationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
public class EsbConfig {

    // to receive incoming messages from web portal (kept for future use)
    @MessagingGateway
    public interface OrderGateway {
        @Gateway(requestChannel = "newOrderChannel")
        void processOrder(String orderData);
    }

    // REMOVED the conflicting orderProcessingFlow - messages now go directly to saga orchestration

    // Channel definitions for saga orchestration
    @Bean
    public MessageChannel transformationOrderChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel compensationChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel newOrderChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel startOrderProcessingChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel cmsCreateOrderChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel cmsOrderCreatedChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel wmsAddPackageChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel wmsPackageAddedChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel rosAddDeliveryPointsChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel rosDeliveryPointsAddedChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel compensateCmsChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel compensateWmsChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel compensateRosChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel orderUpdateChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel deliveryStatusChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel routeUpdateChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel orderCompletedChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel orderFailedChannel() {
        return new DirectChannel();
    }
}
