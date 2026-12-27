
package com.tomato.tomato_live.tracking.service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class TrackingService {

    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>>
            orderEmitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long orderId) {

        SseEmitter emitter = new SseEmitter(0L);

        orderEmitters
                .computeIfAbsent(orderId, id -> new CopyOnWriteArrayList<>())
                .add(emitter);

        emitter.onCompletion(() -> removeEmitter(orderId, emitter));
        emitter.onTimeout(() -> removeEmitter(orderId, emitter));
        emitter.onError(error -> removeEmitter(orderId, emitter));

        return emitter;
    }

    public void broadcast(Long orderId, Object data) {

        List<SseEmitter> emitters = orderEmitters.get(orderId);

        if (emitters == null) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name("tracking-update")
                                .data(data)
                );
            } catch (IOException exception) {
                emitter.completeWithError(exception);
                removeEmitter(orderId, emitter);
            }
        }
    }

    private void removeEmitter(Long orderId, SseEmitter emitter) {

        List<SseEmitter> emitters = orderEmitters.get(orderId);

        if (emitters != null) {
            emitters.remove(emitter);

            if (emitters.isEmpty()) {
                orderEmitters.remove(orderId);
            }
        }
    }
}
