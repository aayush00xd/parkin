package com.parkingmanagement.common.web;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {
    @Test
    void addsCorrelationIdToResponseAndAcceptsProvidedHeader() throws Exception {
        CorrelationIdFilter filter=new CorrelationIdFilter();MockHttpServletRequest request=new MockHttpServletRequest();request.addHeader(CorrelationIdFilter.HEADER,"test-correlation");MockHttpServletResponse response=new MockHttpServletResponse();
        filter.doFilter(request,response,(req,res)->{});
        assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo("test-correlation");
    }
}
