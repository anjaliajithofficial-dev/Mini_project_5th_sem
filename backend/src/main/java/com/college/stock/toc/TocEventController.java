package com.college.stock.toc;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/toc")
public class TocEventController {

    private final TocEventPublisher publisher;

    public TocEventController(TocEventPublisher publisher) {
        this.publisher = publisher;
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() {
        return publisher.subscribe();
    }

    @GetMapping("/replay")
    public List<TocEvent> replay() {
        return publisher.replay();
    }
}