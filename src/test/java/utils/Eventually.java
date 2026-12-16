package utils;

import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;

import java.time.Duration;

/** Polling assertions, used instead of fixed sleeps. */
public final class Eventually {

    private static final long POLL_MILLIS = 200;
    private static final Duration STABILITY_WINDOW = Duration.ofMillis(1500);

    private Eventually() {
    }

    /** Passes as soon as the assertion passes; rethrows the last failure on timeout. */
    public static void verify(Runnable assertion) {
        long deadline = System.nanoTime() + Config.timeout().toNanos();
        while (true) {
            try {
                assertion.run();
                return;
            } catch (AssertionError | StaleElementReferenceException | NoSuchElementException
                     | ElementNotInteractableException failure) {
                if (System.nanoTime() > deadline) {
                    throw failure;
                }
                pause();
            }
        }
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
            Thread.sleep(POLL_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting", e);
        }
    }
}
