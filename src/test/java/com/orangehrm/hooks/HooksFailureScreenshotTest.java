package com.orangehrm.hooks;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** TASK-006 / AD-008: failure screenshot attached and driver quit, with no browser or network. */
public class HooksFailureScreenshotTest {

    private static final byte[] PNG = {1, 2, 3};

    private static class RecordingReport implements Hooks.ScenarioReport {
        final List<String> attachments = new ArrayList<>();
        final List<String> logs = new ArrayList<>();
        byte[] data;

        @Override
        public void attach(byte[] bytes, String mediaType, String name) {
            data = bytes;
            attachments.add(mediaType + "|" + name);
        }

        @Override
        public void log(String message) {
            logs.add(message);
        }
    }

    private static WebDriver stubDriver(boolean screenshotFails) {
        return (WebDriver) Proxy.newProxyInstance(HooksFailureScreenshotTest.class.getClassLoader(),
                new Class<?>[] {WebDriver.class, TakesScreenshot.class}, (proxy, method, args) -> {
                    if ("getScreenshotAs".equals(method.getName())) {
                        if (screenshotFails) {
                            throw new IllegalStateException("no screenshot");
                        }
                        return ((OutputType<?>) args[0]).convertFromPngBytes(PNG);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @Test
    public void failedScenarioAttachesScreenshotThenQuits() {
        RecordingReport report = new RecordingReport();
        AtomicInteger quits = new AtomicInteger();
        Hooks.finish(true, "TS", stubDriver(false), report, quits::incrementAndGet);
        assertEquals(List.of("image/png|failure-TS"), report.attachments);
        assertArrayEquals(PNG, report.data);
        assertEquals(1, quits.get());
    }

    @Test
    public void passedScenarioAttachesNothingButStillQuits() {
        RecordingReport report = new RecordingReport();
        AtomicInteger quits = new AtomicInteger();
        Hooks.finish(false, "TS", stubDriver(false), report, quits::incrementAndGet);
        assertTrue(report.attachments.isEmpty());
        assertEquals(1, quits.get());
    }

    @Test
    public void screenshotErrorIsLoggedAndDriverIsStillQuit() {
        RecordingReport report = new RecordingReport();
        AtomicInteger quits = new AtomicInteger();
        Hooks.finish(true, "TS", stubDriver(true), report, quits::incrementAndGet);
        assertTrue(report.attachments.isEmpty());
        assertEquals(1, report.logs.size());
        assertEquals(1, quits.get());
    }

    @Test
    public void missingDriverOnFailureStillRunsQuit() {
        RecordingReport report = new RecordingReport();
        AtomicInteger quits = new AtomicInteger();
        Hooks.finish(true, "TS", null, report, quits::incrementAndGet);
        assertTrue(report.attachments.isEmpty());
        assertEquals(1, quits.get());
    }
}
