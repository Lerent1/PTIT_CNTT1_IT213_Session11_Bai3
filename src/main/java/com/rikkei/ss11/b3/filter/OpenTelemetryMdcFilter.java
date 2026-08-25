package com.rikkei.ss11.b3.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class OpenTelemetryMdcFilter implements Filter {

    public static final String TRACE_ID_KEY = "traceId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            String headerTraceId = httpRequest.getHeader("X-Trace-Id");

            // Extract traceId from header or generate new OpenTelemetry traceId
            String traceId = (headerTraceId != null && !headerTraceId.isBlank())
                    ? headerTraceId
                    : UUID.randomUUID().toString().replace("-", "");

            MDC.put(TRACE_ID_KEY, traceId);
            chain.doFilter(request, response);
        } finally {
            // CRITICAL: Clean MDC to prevent ThreadPool memory leakage
            MDC.remove(TRACE_ID_KEY);
        }
    }
}
