package com.graf.use_grafana.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AppLogMetrics {

  private static final Logger logger = LoggerFactory.getLogger(AppLogMetrics.class);
  private final Counter logLineCounter;

  public AppLogMetrics(MeterRegistry registry) {
    this.logLineCounter = registry.counter("app.log.lines");
  }

  public void info(String message, Object... args) {
    logger.info(message, args);
    logLineCounter.increment();
  }
}
