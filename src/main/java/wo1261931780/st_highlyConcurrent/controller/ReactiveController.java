package wo1261931780.st_highlyConcurrent.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * WebFlux 并发演示接口。
 *
 * <ul>
 *   <li>GET /api/hello?name=xxx：立即返回，作为并发压测基准</li>
 *   <li>GET /api/delay/{ms}：延迟响应，验证非阻塞事件循环在慢请求下仍能承载并发</li>
 *   <li>GET /api/stream?count=n：SSE 流式返回 1..n</li>
 * </ul>
 */
@RestController
public class ReactiveController {

    @GetMapping("/api/hello")
    public Mono<Map<String, Object>> hello(@RequestParam(defaultValue = "world") String name) {
        return Mono.just(Map.of(
                "message", "Hello, " + name,
                "timestamp", System.currentTimeMillis()));
    }

    @GetMapping("/api/delay/{ms}")
    public Mono<Map<String, Object>> delay(@PathVariable long ms) {
        long bounded = Math.min(Math.max(ms, 0L), 5000L);
        return Mono.delay(Duration.ofMillis(bounded))
                .map(ignored -> Map.of(
                        "delayedMs", bounded,
                        "timestamp", System.currentTimeMillis()));
    }

    @GetMapping(value = "/api/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Integer> stream(@RequestParam(defaultValue = "5") int count) {
        int n = Math.min(Math.max(count, 0), 100);
        return Flux.range(1, n).delayElements(Duration.ofMillis(10));
    }
}
