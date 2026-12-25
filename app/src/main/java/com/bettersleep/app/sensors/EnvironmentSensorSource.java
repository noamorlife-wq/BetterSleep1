package com.bettersleep.app.sensors;

/**
 * Abstraction for room environment data so future BLE/hardware sensors
 * can plug in cleanly without ever conflating manual estimates with real readings.
 */
public interface EnvironmentSensorSource {
    boolean isLiveHardwareConnected();
    String getSourceLabel();
    RoomReading readCurrent();

    final class RoomReading {
        public final boolean measured;
        public final int temperatureChoice;
        public final int lightChoice;
        public final int noiseChoice;
        public final int screenChoice;
        public final int caffeineChoice;

        public RoomReading(boolean measured, int temperatureChoice, int lightChoice,
                           int noiseChoice, int screenChoice, int caffeineChoice) {
            this.measured = measured;
            this.temperatureChoice = temperatureChoice;
            this.lightChoice = lightChoice;
            this.noiseChoice = noiseChoice;
            this.screenChoice = screenChoice;
            this.caffeineChoice = caffeineChoice;
        }
    }
}
