package com.micro.reciepient.service;
import com.micro.reciepient.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class NotificationService {

    public final List<String> buffer = Collections.synchronizedList(new ArrayList<>());
    private final RabbitTemplate rabbitTemplate;

    public NotificationService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRate = 5000)
    public void pollMessages() {
        log.info("Polling msg from RabbitMq");
        String msg;
        while ((msg = (String) rabbitTemplate.receiveAndConvert(RabbitMQConfig.QUEUE_NAME)) != null) {
            buffer.add(msg);
            log.info("Message added into memory");
        }
    }

    public List<String> drain() {
        List<String> copy;
        synchronized (buffer) {
            copy = new ArrayList<>(buffer);
            buffer.clear();
        }
        return copy;
    }
}
