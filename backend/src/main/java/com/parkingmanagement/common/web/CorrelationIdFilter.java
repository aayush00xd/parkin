package com.parkingmanagement.common.web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements Filter {
    public static final String HEADER="X-Correlation-ID";
    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain) throws IOException,ServletException{
        HttpServletRequest http=(HttpServletRequest)request;HttpServletResponse httpResponse=(HttpServletResponse)response;
        String correlationId=http.getHeader(HEADER);if(correlationId==null||correlationId.isBlank())correlationId=UUID.randomUUID().toString();
        MDC.put("correlationId",correlationId);httpResponse.setHeader(HEADER,correlationId);
        try{chain.doFilter(request,response);}finally{MDC.remove("correlationId");}
    }
}
