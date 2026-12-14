package com.college.stock.toc;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class TocEventPublisher {

    private static final int MAX_BUFFER = 500;

    private final AtomicLong sequence = new AtomicLong();
    private final Deque<TocEvent> buffer = new ConcurrentLinkedDeque<>();
    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public void publish(String action, String entityType, Object entityId,
                        Map<String, Object> payload) {
        TocEvent event = new TocEvent(
                sequence.incrementAndGet(),
                Instant.now(),
                action,
                entityType,
                entityId,
                payload == null ? Map.of() : payload
        );

        buffer.addLast(event);
        while (buffer.size() > MAX_BUFFER) {
            buffer.pollFirst();
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(event);
            } catch (Exception ex) {
                emitters.remove(emitter);
            }
        }
    }

    public List<TocEvent> replay() {
        return new ArrayList<>(buffer);
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> {
            emitters.remove(emitter);
            emitter.complete();
        });
        emitter.onError(ex -> emitters.remove(emitter));

        try {
            emitter.send(new TocEvent(0, Instant.now(), "REPLAY_START",
                    "system", null, Map.of()));
            for (TocEvent event : replay()) {
                emitter.send(event);
            }
            emitter.send(new TocEvent(0, Instant.now(), "REPLAY_END",
                    "system", null, Map.of()));
        } catch (Exception ignored) {
            emitters.remove(emitter);
        }

        return emitter;
    }
}