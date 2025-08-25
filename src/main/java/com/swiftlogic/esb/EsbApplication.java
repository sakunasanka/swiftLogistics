package com.swiftlogic.esb;

import com.swiftlogic.esb.Config.EsbConfig;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ApplicationContext;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.SubscribableChannel;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@SpringBootApplication
@EnableIntegration
@EnableKafka
@EnableAsync
@EnableFeignClients
@EnableTransactionManagement
@IntegrationComponentScan
public class EsbApplication {

	public static void main(String[] args) {
		SpringApplication.run(EsbApplication.class, args);
	}

}
