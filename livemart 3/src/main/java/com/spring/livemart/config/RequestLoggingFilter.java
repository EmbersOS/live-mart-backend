package com.spring.livemart.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        System.err.println("DEBUG: Incoming request: " + req.getMethod() + " " + req.getRequestURI());
        chain.doFilter(request, response);
        System.err.println("DEBUG: Response status: " + ((HttpServletResponse) response).getStatus());
    }
}
