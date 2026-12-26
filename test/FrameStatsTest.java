import dev.fpsoverdrive.core.FrameStats;

public class FrameStatsTest {
    static void near(double got, double want) {
        if (Math.abs(got - want) > 0.05) throw new AssertionError(got + " != " + want);
    }
    public static void main(String[] args) {
        var s = new FrameStats(1000);
        near(s.summarize().frames(), 0);
        for (int i = 0; i < 1000; i++) s.add(i % 100 == 0 ? 20 : 2);
        var r = s.summarize();
        near(r.avgFps(), 458.7); near(r.medianMs(), 2); near(r.p99Ms(), 2);
        near(r.low1Fps(), 50); near(r.low01Fps(), 50); near(r.spikes(), 10);
        for (int i = 0; i < 1000; i++) s.add(4); // overwrite the whole ring
        r = s.summarize();
        near(r.frames(), 1000); near(r.avgFps(), 250); near(r.spikes(), 0);
        System.out.println("FrameStats: all checks passed");
    }
}
