package com.rikkei.ss11.b3;

import com.rikkei.ss11.b3.filter.OpenTelemetryMdcFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class OpenTelemetryMdcFilterTest {

    @Test
    @DisplayName("OpenTelemetryMdcFilter injects traceId into MDC during request and clears it in finally block")
    void testMdcInjectionAndCleanup() throws ServletException, IOException {
        OpenTelemetryMdcFilter filter = new OpenTelemetryMdcFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Trace-Id", "TRACE_123456");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, res) -> {
            // Verify traceId is populated in MDC during execution
            assertEquals("TRACE_123456", MDC.get(OpenTelemetryMdcFilter.TRACE_ID_KEY));
        };

        filter.doFilter(request, response, chain);

        // Verify traceId is completely cleared after filter execution
        assertNull(MDC.get(OpenTelemetryMdcFilter.TRACE_ID_KEY));
    }
}
