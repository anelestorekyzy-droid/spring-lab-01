package kz.iitu.springlab;

import kz.iitu.springlab.aspect.*;
import kz.iitu.springlab.audit.*;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AspectCoverageTest {

    private ProceedingJoinPoint joinPoint() {
        var jp = mock(ProceedingJoinPoint.class);
        var signature = mock(Signature.class);

        when(jp.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("test()");
        when(jp.getArgs()).thenReturn(new Object[]{1});

        return jp;
    }

    @Test
    void cacheMissAndHit() throws Throwable {
        var aspect = new CacheAspect();
        var jp = joinPoint();

        when(jp.proceed()).thenReturn("result");

        assertEquals("result", aspect.cacheResult(jp));
        assertEquals("result", aspect.cacheResult(jp));

        verify(jp, times(1)).proceed();
    }

    @Test
    void loggingAspect() {
        var aspect = new LoggingAspect();
        var jp = joinPoint();

        assertDoesNotThrow(() -> aspect.before(jp));
        assertDoesNotThrow(() ->
                aspect.afterReturning(jp, "result"));
        assertDoesNotThrow(() ->
                aspect.afterThrowing(jp,
                        new IllegalArgumentException("error")));
    }

    @Test
    void fastTiming() throws Throwable {
        var aspect = new TimingAspect();
        var jp = joinPoint();

        when(jp.proceed()).thenReturn("fast");

        assertEquals("fast", aspect.measure(jp));
    }

    @Test
    void slowTiming() throws Throwable {
        var aspect = new TimingAspect();
        var jp = joinPoint();

        when(jp.proceed()).thenAnswer(invocation -> {
            Thread.sleep(250);
            return "slow";
        });

        assertEquals("slow", aspect.measure(jp));
    }

    @Test
    void timingException() throws Throwable {
        var aspect = new TimingAspect();
        var jp = joinPoint();

        when(jp.proceed())
                .thenThrow(new IllegalStateException("error"));

        assertThrows(IllegalStateException.class,
                () -> aspect.measure(jp));
    }

    @Test
    void auditWithArguments() throws Throwable {
        var aspect = new AuditAspect();
        var jp = joinPoint();
        var audited = mock(Audited.class);

        when(audited.action()).thenReturn("CREATE");
        when(audited.logArguments()).thenReturn(true);
        when(jp.proceed()).thenReturn("success");

        assertEquals("success", aspect.audit(jp, audited));
    }

    @Test
    void auditWithoutArguments() throws Throwable {
        var aspect = new AuditAspect();
        var jp = joinPoint();
        var audited = mock(Audited.class);

        when(audited.action()).thenReturn("DELETE");
        when(audited.logArguments()).thenReturn(false);
        when(jp.proceed()).thenReturn("success");

        assertEquals("success", aspect.audit(jp, audited));
    }

    @Test
    void auditFailure() throws Throwable {
        var aspect = new AuditAspect();
        var jp = joinPoint();
        var audited = mock(Audited.class);

        when(audited.action()).thenReturn("DELETE");
        when(jp.proceed())
                .thenThrow(new IllegalArgumentException("error"));

        assertThrows(IllegalArgumentException.class,
                () -> aspect.audit(jp, audited));
    }
}
