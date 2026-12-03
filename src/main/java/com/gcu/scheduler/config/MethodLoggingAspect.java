package com.gcu.scheduler.config;

import java.security.Principal;
import java.time.temporal.Temporal;
import java.util.Collection;
import java.util.Optional;
import java.util.StringJoiner;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Interceptor (Spring AOP aspect) that writes an entry and an exit log line for
 * every public method of the three application layers:
 * <ul>
 *   <li>controllers (presentation layer, {@code com.gcu.scheduler.controller})</li>
 *   <li>business services ({@code com.gcu.scheduler.service})</li>
 *   <li>data services / DAO repositories ({@code com.gcu.scheduler.repository})</li>
 * </ul>
 * Each line is written with the logger of the class being called, so the log
 * shows which class and method ran, its arguments, its result, and how long it
 * took. Exceptions are logged on the way out and then re-thrown unchanged.
 * <p>
 * Using one aspect instead of hand-written log lines keeps the logging the same
 * in every method, and it also covers the Spring Data repositories, which are
 * interfaces and so cannot hold log statements of their own.
 * <p>
 * Arguments are summarised, not dumped: simple values (ids, dates, emails) are
 * shown, while forms and entities are shown by type only, so passwords and
 * patient details are never written to the log.
 */
@Aspect
@Component
public class MethodLoggingAspect {

    /** Longest text value written to the log before it is shortened. */
    private static final int MAX_TEXT = 60;

    /**
     * Creates the aspect; Spring applies it to the three layers at startup.
     */
    public MethodLoggingAspect() {
        // nothing to set up
    }

    /** Any method of a class in the controller package. */
    @Pointcut("within(com.gcu.scheduler.controller..*)")
    public void controllerLayer() {
        // pointcut signature only
    }

    /** Any method of a class in the business service package. */
    @Pointcut("within(com.gcu.scheduler.service..*)")
    public void businessLayer() {
        // pointcut signature only
    }

    /**
     * Any method called on one of the application's Spring Data repositories,
     * including inherited methods such as findById() and save().
     */
    @Pointcut("bean(*Repository)")
    public void dataLayer() {
        // pointcut signature only
    }

    /**
     * Logs entry, exit, and failure around a controller, business service, or
     * data service method.
     *
     * @param joinPoint the method being called
     * @return whatever the method returns
     * @throws Throwable whatever the method throws (re-thrown unchanged)
     */
    @Around("controllerLayer() || businessLayer() || dataLayer()")
    public Object logEntryAndExit(ProceedingJoinPoint joinPoint) throws Throwable {
        Class<?> owner = applicationClass(joinPoint);
        String method = owner.getSimpleName() + "." + joinPoint.getSignature().getName() + "()";
        Logger log = LoggerFactory.getLogger(owner);

        log.info("Entering {} args=[{}]", method, describeArgs(joinPoint.getArgs()));
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("Exiting {} result={} in {} ms", method, describe(result),
                    System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            log.warn("Exiting {} with {}: {} in {} ms", method, ex.getClass().getSimpleName(),
                    ex.getMessage(), System.currentTimeMillis() - start);
            throw ex;
        }
    }

    /**
     * For repository calls the declaring type is often a Spring Data base
     * interface (CrudRepository), so the application's own repository
     * interface is taken from the proxy instead. The log line is then written
     * under that class's name.
     *
     * @param joinPoint the method being called
     * @return the application class or interface that owns the method
     */
    private Class<?> applicationClass(ProceedingJoinPoint joinPoint) {
        Class<?> declaringType = joinPoint.getSignature().getDeclaringType();
        if (declaringType.getPackageName().startsWith("com.gcu.scheduler")) {
            return declaringType;
        }
        Object proxy = joinPoint.getThis();
        if (proxy != null) {
            for (Class<?> iface : proxy.getClass().getInterfaces()) {
                if (iface.getPackageName().startsWith("com.gcu.scheduler.repository")) {
                    return iface;
                }
            }
        }
        return declaringType;
    }

    /**
     * Joins the summaries of all method arguments into one string.
     *
     * @param args the method arguments
     * @return comma-separated argument summaries
     */
    private String describeArgs(Object[] args) {
        StringJoiner joiner = new StringJoiner(", ");
        for (Object arg : args) {
            joiner.add(describe(arg));
        }
        return joiner.toString();
    }

    /**
     * Turns a value into a short, safe log string.
     *
     * @param value an argument or return value
     * @return the value for simple types, a size for collections, or the type name
     */
    private String describe(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof CharSequence text) {
            String s = text.toString();
            return s.length() > MAX_TEXT ? s.substring(0, MAX_TEXT) + "..." : s;
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof Enum<?>
                || value instanceof Temporal) {
            return value.toString();
        }
        if (value instanceof Principal principal) {
            return "user=" + principal.getName();
        }
        if (value instanceof Collection<?> collection) {
            return value.getClass().getSimpleName() + "(size=" + collection.size() + ")";
        }
        if (value instanceof Optional<?> optional) {
            return optional.map(v -> "Optional[" + v.getClass().getSimpleName() + "]").orElse("Optional.empty");
        }
        return value.getClass().getSimpleName();
    }
}
