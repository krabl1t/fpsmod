package dev.fpsoverdrive.core;

import java.util.Arrays;

/** Fixed-size window of frame times. No allocation after construction, except the result record. */
public final class FrameStats {
    public record Summary(int frames, double avgFps, double medianMs, double p99Ms,
                          double low1Fps, double low01Fps, int spikes) {}

    private final float[] ring, sorted;
    private int next, size;

    public FrameStats(int capacity) {
        ring = new float[capacity];
        sorted = new float[capacity];
    }

    public void add(float ms) {
        ring[next] = ms;
        next = (next + 1) % ring.length;
        if (size < ring.length) size++;
    }

    public Summary summarize() {
        if (size == 0) return new Summary(0, 0, 0, 0, 0, 0, 0);
        System.arraycopy(ring, 0, sorted, 0, size);
        Arrays.sort(sorted, 0, size);
        double total = 0;
        for (int i = 0; i < size; i++) total += sorted[i];
        double median = percentile(50);
        double limit = Math.max(2 * median, median + 4);
        int spikes = 0;
        for (int i = size - 1; i >= 0 && sorted[i] > limit; i--) spikes++;
        return new Summary(size, 1000 * size / total, median, percentile(99),
                lowFps(100), lowFps(1000), spikes);
    }

    /** Nearest-rank percentile of the sorted window. */
    private double percentile(double p) {
        int rank = (int) Math.ceil(p / 100 * size);
        return sorted[Math.max(0, rank - 1)];
    }

    /** FPS over the average of the slowest 1/divisor of frames (at least one). */
    private double lowFps(int divisor) {
        int n = (size + divisor - 1) / divisor;
        double sum = 0;
        for (int i = size - n; i < size; i++) sum += sorted[i];
        return 1000 * n / sum;
    }
}
