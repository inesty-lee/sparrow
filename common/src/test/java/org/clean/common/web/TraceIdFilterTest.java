package org.clean.common.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void 未传traceId时自动生成并写入响应头() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/user/page");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        String traceId = response.getHeader(TraceIdFilter.TRACE_ID_HEADER);
        assertNotNull(traceId);
        assertEquals(32, traceId.length());
        // 请求结束后清理 MDC，避免线程复用串号
        assertNull(MDC.get(TraceIdFilter.TRACE_ID_MDC_KEY));
    }

    @Test
    void 复用上游传入的traceId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/user/page");
        request.addHeader(TraceIdFilter.TRACE_ID_HEADER, "upstream-trace-001");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals("upstream-trace-001", response.getHeader(TraceIdFilter.TRACE_ID_HEADER));
    }

    @Test
    void 超长traceId被截断() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/user/page");
        request.addHeader(TraceIdFilter.TRACE_ID_HEADER, "x".repeat(100));
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(64, response.getHeader(TraceIdFilter.TRACE_ID_HEADER).length());
    }
}
