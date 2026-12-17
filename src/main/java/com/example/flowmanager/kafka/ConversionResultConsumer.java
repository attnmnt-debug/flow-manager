package com.example.flowmanager.kafka;


import com.example.flowmanager.dto.FileConversionResultEvent;
import com.example.flowmanager.service.ConversionResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConversionResultConsumer {

    private final ConversionResultService conversionResultService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${app.kafka.topics.converted}", groupId = "${spring.kafka.consumer.group-id}")
    public void onResultMessage(String rawMessage, Acknowledgment acknowledgment) {
        log.info("Получен результат конвертации из Kafka: {}", rawMessage);
        try {
            FileConversionResultEvent resultEvent = objectMapper.readValue(rawMessage, FileConversionResultEvent.class);
            conversionResultService.handleConversionResult(resultEvent);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Ошибка при обработке ответа конвертации: {}", rawMessage, e);
            throw new RuntimeException(e);
        }
    }
}
