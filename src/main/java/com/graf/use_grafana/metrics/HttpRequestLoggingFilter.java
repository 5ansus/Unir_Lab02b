package com.graf.use_grafana.metrics;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class HttpRequestLoggingFilter extends OncePerRequestFilter {

  private final AppLogMetrics appLogMetrics;

  public HttpRequestLoggingFilter(AppLogMetrics appLogMetrics) {
    this.appLogMetrics = appLogMetrics;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException {
    long startNanos = System.nanoTime();
    appLogMetrics.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());

    try {
      filterChain.doFilter(request, response);
    } finally {
      long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000;
      appLogMetrics.info(
        "Outgoing response: {} {} -> status={} latencyMs={}",
        request.getMethod(),
        request.getRequestURI(),
        response.getStatus(),
        elapsedMillis
      );
    }
  }
}
