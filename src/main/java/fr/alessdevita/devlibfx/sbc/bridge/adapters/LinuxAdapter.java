package fr.alessdevita.devlibfx.sbc.bridge.adapters;

/**
 * Linux-specific adapter.
 */
public class LinuxAdapter extends SystemAdapter {

    @Override
    protected long[] readNetworkBytesTotal() {
        // /proc/net/dev provides per-interface RX/TX bytes since boot.
        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of("/proc/net/dev"));
            long rx = 0L;
            long tx = 0L;
            for (String line : lines) {
                if (line == null) continue;
                if (!line.contains(":")) continue;
                String[] parts = line.trim().split(":");
                if (parts.length < 2) continue;
                String iface = parts[0].trim();
                if (iface.equals("lo")) continue;
                String[] cols = parts[1].trim().split("\\s+");
                if (cols.length < 9) continue;
                long rxb = Long.parseLong(cols[0]);
                long txb = Long.parseLong(cols[8]);
                rx += Math.max(0L, rxb);
                tx += Math.max(0L, txb);
            }
            if (rx == 0L && tx == 0L) return null;
            return new long[]{rx, tx};
        } catch (Exception e) {
            return null;
        }
    }
}
