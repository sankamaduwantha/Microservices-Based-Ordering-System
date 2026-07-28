package org.example.orderdepartment.kafka;


import com.base.base.dto.OrderEventDTO;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderProducer {

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderProducer.class);


    private final NewTopic orderTopic;
    private final KafkaTemplate<String, OrderEventDTO> kafkaTemplate; //<key,value>

    public OrderProducer(NewTopic orderTopic, KafkaTemplate<String, OrderEventDTO> kafkaTemplate) {
        this.orderTopic = orderTopic;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(OrderEventDTO orderEventDTO) {
        LOGGER.info("Attempting to send order event -> {}", orderEventDTO);

        try {
            Message<OrderEventDTO> message = MessageBuilder
                    .withPayload(orderEventDTO)
                    .setHeader(KafkaHeaders.TOPIC, orderTopic.name())
                    .build();

            CompletableFuture<SendResult<String, OrderEventDTO>> future = kafkaTemplate.send(message);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    LOGGER.info("Successfully sent message to topic '{}': {}",
                            orderTopic.name(), orderEventDTO);
                } else {
                    LOGGER.error("Failed to send message to topic '{}': {}. Error: {}",
                            orderTopic.name(), orderEventDTO, ex.getMessage());
                    LOGGER.error("IMPORTANT: Make sure Kafka is running on localhost:9092 and topic '{}' exists",
                            orderTopic.name());
                }
            });

        } catch (Exception e) {
            LOGGER.error("Exception while sending Kafka message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send Kafka message. Ensure Kafka is running.", e);
        }
    }




}
