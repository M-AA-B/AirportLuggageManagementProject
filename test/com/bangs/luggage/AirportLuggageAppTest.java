package com.bangs.luggage;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Simple integration test to verify that the JavaFX GUI
 * (AirportLuggageApp) can start without throwing exceptions.
 *
 * Note: This test must be run with the same JavaFX VM arguments
 * you use to launch the application, for example:
 *
 * --module-path "C:\\javafx-sdk-21.0.2\\lib" --add-modules javafx.controls,javafx.fxml
 */
public class AirportLuggageAppTest {

    private static final AtomicBoolean jfxStarted = new AtomicBoolean(false);

    @BeforeAll
    static void initJavaFx() throws Exception {
        if (jfxStarted.compareAndSet(false, true)) {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            // wait for JavaFX platform to start
            assertTrue(latch.await(5, TimeUnit.SECONDS), "JavaFX platform failed to start");
        }
    }

    @Test
    void appStartsWithoutException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                AirportLuggageApp app = new AirportLuggageApp();
                Stage stage = new Stage();
                app.start(stage);

                // simple sanity check: title is set
                assertEquals("Airport Luggage Management – GUI", stage.getTitle());
            } catch (Exception e) {
                fail("Exception while starting AirportLuggageApp: " + e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS), "GUI did not start in time");
    }
}
