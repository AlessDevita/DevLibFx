package fr.alessdevita.devlibfx.sbc.bridge.model;

/**
 * Cross-platform "best effort" system load snapshot.
 * All ratios are in [0..1] when known, otherwise -1.
 */
public class SystemLoad {

    private final double cpuLoad;
    private final long totalMemoryBytes;
    private final long usedMemoryBytes;
    private final long networkInBps;
    private final long networkOutBps;

    public SystemLoad(double cpuLoad, long totalMemoryBytes, long usedMemoryBytes) {
        this(cpuLoad, totalMemoryBytes, usedMemoryBytes, -1L, -1L);
    }

    public SystemLoad(double cpuLoad, long totalMemoryBytes, long usedMemoryBytes, long networkInBps, long networkOutBps) {
        this.cpuLoad = cpuLoad;
        this.totalMemoryBytes = totalMemoryBytes;
        this.usedMemoryBytes = usedMemoryBytes;
        this.networkInBps = networkInBps;
        this.networkOutBps = networkOutBps;
    }

    public double getCpuLoad() {
        return cpuLoad;
    }

    public long getTotalMemoryBytes() {
        return totalMemoryBytes;
    }

    public long getUsedMemoryBytes() {
        return usedMemoryBytes;
    }

    /**
     * Network inbound throughput in bytes/sec, or -1 when unknown.
     */
    public long getNetworkInBps() {
        return networkInBps;
    }

    /**
     * Network outbound throughput in bytes/sec, or -1 when unknown.
     */
    public long getNetworkOutBps() {
        return networkOutBps;
    }
}
