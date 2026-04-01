package com.graf.use_grafana.modules.hello;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import com.graf.use_grafana.metrics.AppLogMetrics;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
public class HelloController {
  private final Counter requestCounter;
  private final Timer requestLatencyTimer;
  private final DistributionSummary requestLatencyHistogram;
  private final AppLogMetrics appLogMetrics;

  public HelloController(MeterRegistry registry, AppLogMetrics appLogMetrics) {
    this.requestCounter = registry.counter("app.requests");
    this.requestLatencyTimer = Timer.builder("app.request.latency")
      .description("Request latency in seconds")
      .publishPercentiles(0.5, 0.95, 0.99)
      .register(registry);
    this.requestLatencyHistogram = DistributionSummary.builder("app.request.latency.histogram")
      .description("Request latency distribution in milliseconds")
      .baseUnit("milliseconds")
      .publishPercentiles(0.5, 0.95, 0.99)
      .register(registry);
    this.appLogMetrics = appLogMetrics;
  }

  @GetMapping("/hello")
  public String sayHello() {
    long startNanos = System.nanoTime();
    try {
      requestCounter.increment();
      appLogMetrics.info("Handling /hello business logic");
      return "Hello, World!";
    } finally {
      long elapsedNanos = System.nanoTime() - startNanos;
      requestLatencyTimer.record(elapsedNanos, TimeUnit.NANOSECONDS);
      requestLatencyHistogram.record(elapsedNanos / 1_000_000.0);
    }
  }
}
