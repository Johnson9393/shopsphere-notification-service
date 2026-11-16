package com.shopsphere.notification;

import com.amazonaws.services.schemaregistry.deserializers.avro.AWSKafkaAvroDeserializer;
import com.amazonaws.services.schemaregistry.utils.AWSSchemaRegistryConstants;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "shopsphere.kafka.enabled", havingValue = "true")
class MskConsumer implements Runnable {
    private final KafkaConsumer<String, GenericRecord> consumer;
    private volatile boolean running = true;

    MskConsumer(@Value("${shopsphere.kafka.bootstrap}") String bootstrap,
                @Value("${shopsphere.kafka.registry}") String registry,
                @Value("${shopsphere.kafka.region}") String region) {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "shopsphere-notification");
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, AWSKafkaAvroDeserializer.class.getName());
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put("security.protocol", "SASL_SSL");
        properties.put("sasl.mechanism", "AWS_MSK_IAM");
        properties.put("sasl.jaas.config", "software.amazon.msk.auth.iam.IAMLoginModule required;");
        properties.put("sasl.client.callback.handler.class", "software.amazon.msk.auth.iam.IAMClientCallbackHandler");
        properties.put(AWSSchemaRegistryConstants.AWS_REGION, region);
        properties.put(AWSSchemaRegistryConstants.REGISTRY_NAME, registry);
        properties.put(AWSSchemaRegistryConstants.AVRO_RECORD_TYPE, "GENERIC_RECORD");
        this.consumer = new KafkaConsumer<>(properties);
        this.consumer.subscribe(List.of("shopsphere.orders", "shopsphere.payments"));
        Thread thread = new Thread(this, "msk-consumer");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run() {
        while (running) {
            consumer.poll(Duration.ofSeconds(1)).forEach(record ->
                    NotificationController.RECEIVED.add(record.topic() + ":" + record.value()));
        }
    }

    @PreDestroy
    void stop() {
        running = false;
        consumer.wakeup();
    }
}
