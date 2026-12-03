package kz.iitu.springlab.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@Profile("perf")
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow()
            throws InterruptedException {

        Thread.sleep(350);

        Thread thread = Thread.currentThread();

        return Map.of(
                "ok", true,
                "thread", thread.getName(),
                "virtual", thread.isVirtual()
        );
    }
}