package com.demo.exception;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UnhandledExceptionFilter implements Filter {

    private static final Logger LOGGER = LogManager.getLogger(UnhandledExceptionFilter.class);

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse servletResponse,
            FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        try {
            chain.doFilter(request, response);
        } catch (Exception exception) {
            LOGGER.error("Unhandled exception while processing request", exception);

            if (response.isCommitted()) {
                rethrow(exception);
            }

            response.reset();
            response.setHeader("Cache-Control", "no-store");
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void rethrow(Exception exception) throws IOException, ServletException {
        if (exception instanceof IOException ioException) {
            throw ioException;
        }
        if (exception instanceof ServletException servletException) {
            throw servletException;
        }
        if (exception instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }
        throw new ServletException("Unhandled exception while processing request", exception);
    }
}
