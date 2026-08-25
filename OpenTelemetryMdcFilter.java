package com.bank.defense.filter;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter tự động trích xuất traceId và spanId từ OpenTelemetry Context
 * nạp vào SLF4J MDC để tích hợp log tập trung.
 * Đảm bảo dọn dẹp MDC trong khối finally để chống rò rỉ ThreadLocal.
 */
@Component
public class OpenTelemetryMdcFilter implements Filter {

    public static final String TRACE_ID_KEY = "traceId";
    public static final String SPAN_ID_KEY = "spanId";
    public static final String DEFAULT_VALUE = "N/A";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            SpanContext currentSpanContext = Span.current().getSpanContext();

            if (currentSpanContext.isValid()) {
                MDC.put(TRACE_ID_KEY, currentSpanContext.getTraceId());
                MDC.put(SPAN_ID_KEY, currentSpanContext.getSpanId());
            } else {
                // Kiểm tra header HTTP nếu OTel chưa kích hoạt tự động
                if (request instanceof HttpServletRequest httpRequest) {
                    String traceParent = httpRequest.getHeader("traceparent");
                    if (traceParent != null && !traceParent.isBlank()) {
                        String[] parts = traceParent.split("-");
                        if (parts.length >= 3) {
                            MDC.put(TRACE_ID_KEY, parts[1]);
                            MDC.put(SPAN_ID_KEY, parts[2]);
                        }
                    }
                }
            }

            // Nếu vẫn trống thì set giá trị mặc định N/A
            if (MDC.get(TRACE_ID_KEY) == null) {
                MDC.put(TRACE_ID_KEY, DEFAULT_VALUE);
            }
            if (MDC.get(SPAN_ID_KEY) == null) {
                MDC.put(SPAN_ID_KEY, DEFAULT_VALUE);
            }

            chain.doFilter(request, response);

        } finally {
            // Rất quan trọng: Dọn dẹp MDC để giải phóng ThreadLocal khỏi Thread Pool
            MDC.remove(TRACE_ID_KEY);
            MDC.remove(SPAN_ID_KEY);
        }
    }
}
