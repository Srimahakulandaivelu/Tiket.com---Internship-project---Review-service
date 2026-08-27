package com.example.reviewService.util;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CorrelationIdUtil {
    public static final String CORRELATION_ID = "correlationId";

    public String getOrCreate(){
        String correlationId = MDC.get(CORRELATION_ID);

        if(correlationId == null || correlationId.isBlank()){
            correlationId = UUID.randomUUID().toString();
            MDC.put(CORRELATION_ID, correlationId);
        }

        return correlationId;
    }

    public void set(String correlationId){
        if(correlationId != null && !correlationId.isBlank()){
            MDC.put(CORRELATION_ID, correlationId);
        }
    }

    public void clear(){
        MDC.remove(CORRELATION_ID);
    }
}
