package kz.iitu.springlab.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
@Profile("perf")
@RequestMapping("/api/perf")
public class ReactiveBenchmarkController {

    @GetMapping("/delay")
    public Mono<Map<String, Object>> delay() {
        return Mono.delay(Duration.ofMillis(350))
                .map(value -> result("Mono.delay"));
    }

    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking() {
        return Mono.fromCallable(() -> {
            Thread.sleep(350);
            return result("blocking");
        });
    }

    @GetMapping("/elastic")
    public Mono<Map<String, Object>> elastic() {
        return Mono.fromCallable(() -> {
            Thread.sleep(350);
            return result("boundedElastic");
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private Map<String, Object> result(String mode) {
        return Map.of(
                "ok", true,
                "mode", mode,
                "thread", Thread.currentThread().getName(),
                "virtual", Thread.currentThread().isVirtual()
        );
    }
}
