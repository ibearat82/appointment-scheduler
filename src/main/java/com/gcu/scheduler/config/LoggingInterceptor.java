package com.gcu.scheduler.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor (Interceptor design pattern) that logs every web request on the
 * way in and its status and duration on the way out. Method-level entry/exit
 * logging for controllers, services, and repositories is done by
 * {@link MethodLoggingAspect}; both write through SLF4J, so on Azure the lines
 * are also sent to Loggly.
 */
@Component
public class LoggingInterceptor implements HandlerInterceptor {

    /** Logger for request in/out lines. */
    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);
    /** Request attribute that holds the start time, used to work out the duration. */
    private static final String START_ATTR = "requestStartMillis";

    /**
     * Creates the interceptor; Spring registers it through WebConfig.
     */
    public LoggingInterceptor() {
        // nothing to set up
    }

    /**
     * Logs the request before the controller runs and records the start time.
     *
     * @param request  the incoming request (method, URL, and logged-in user are logged)
     * @param response the response (not used here)
     * @param handler  the controller method that will handle the request
     * @return always true so the request continues
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_ATTR, System.currentTimeMillis());
        String user = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
        log.info("Request in : {} {} (user={})", request.getMethod(), request.getRequestURI(), user);
        return true;
    }

    /**
     * Logs the response status and how long the request took, plus the
     * exception if the request failed.
     *
     * @param request  the finished request
     * @param response the response whose status is logged
     * @param handler  the controller method that handled the request
     * @param ex       the exception thrown by the handler, or null if none
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        Object start = request.getAttribute(START_ATTR);
        long elapsed = start instanceof Long s ? System.currentTimeMillis() - s : -1;
        log.info("Request out: {} {} -> {} in {} ms", request.getMethod(), request.getRequestURI(),
                response.getStatus(), elapsed);
        if (ex != null) {
            log.error("Request failed: {}", ex.getMessage(), ex);
        }
    }
}
