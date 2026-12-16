package utils;

import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.List;

/** Polling assertions, used instead of fixed sleeps. */
public final class Eventually {

    private static final Duration POLL_INTERVAL = Duration.ofMillis(200);
    private static final Duration STABILITY_WINDOW = Duration.ofMillis(1500);

    private Eventually() {
    }

    /** Passes as soon as the assertion passes; rethrows the last failure on timeout. */
    public static void verify(Runnable assertion) {
        FluentWait<Runnable> wait = new FluentWait<>(assertion) {
            // By default a timeout hides the failed assertion, and the report would show an error instead of a failure.
            @Override
            protected RuntimeException timeoutException(String message, Throwable lastFailure) {
                if (lastFailure instanceof Error error) {
                    throw error;
                }
                if (lastFailure instanceof RuntimeException exception) {
                    throw exception;
                }
                return super.timeoutException(message, lastFailure);
            }
        };
        wait.withTimeout(Config.timeout())
                .pollingEvery(POLL_INTERVAL)
                .ignoreAll(List.of(AssertionError.class, StaleElementReferenceException.class,
                        NoSuchElementException.class, ElementNotInteractableException.class))
                .until(check -> {
                    check.run();
                    return true;
                });
    }

    /**
     * Passes only if the assertion holds for the whole window. Needed for "should NOT happen" checks,
     * which would otherwise pass in the instant before the unwanted change is rendered.
     */
    public static void staysTrue(Runnable assertion) {
        long deadline = System.nanoTime() + STABILITY_WINDOW.toNanos();
        do {
            assertion.run();
            pause();
        } while (System.nanoTime() < deadline);
    }

    private static void pause() {
        try {
            Thread.sleep(POLL_INTERVAL.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting", e);
        }
    }
}
