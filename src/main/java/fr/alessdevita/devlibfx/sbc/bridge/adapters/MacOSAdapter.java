package fr.alessdevita.devlibfx.sbc.bridge.adapters;

/**
 * macOS-specific adapter.
 */
public class MacOSAdapter extends SystemAdapter {

    @Override
    protected long[] readNetworkBytesTotal() {
        // Best-effort via `netstat -ib` (Ibytes/Obytes per interface).
        try {
            Process p = new ProcessBuilder("sh", "-lc", "netstat -ib").start();
            String out = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            p.waitFor(2, java.util.concurrent.TimeUnit.SECONDS);

            String[] lines = out.split("\\R");
            if (lines.length == 0) return null;

            String header = null;
            for (String l : lines) {
                if (l == null) continue;
                String t = l.trim();
                if (t.isEmpty()) continue;
                if (t.toLowerCase().contains("ibytes") && t.toLowerCase().contains("obytes")) {
                    header = t;
                    break;
                }
            }
            if (header == null) return null;

            String[] h = header.split("\\s+");
            int iI = -1, iO = -1, iName = -1;
            for (int i = 0; i < h.length; i++) {
                String c = h[i].toLowerCase();
                if (c.equals("name")) iName = i;
                if (c.equals("ibytes")) iI = i;
                if (c.equals("obytes")) iO = i;
            }
            if (iI < 0 || iO < 0) return null;

            long rx = 0L;
            long tx = 0L;
            for (String l : lines) {
                if (l == null) continue;
                String t = l.trim();
                if (t.isEmpty()) continue;
                String[] cols = t.split("\\s+");
                if (cols.length <= Math.max(iI, iO)) continue;
                String name = (iName >= 0 && iName < cols.length) ? cols[iName] : "";
                if ("lo0".equals(name)) continue;
                if (!cols[iI].matches("\\d+")) continue;
                if (!cols[iO].matches("\\d+")) continue;
                rx += Long.parseLong(cols[iI]);
                tx += Long.parseLong(cols[iO]);
            }
            if (rx == 0L && tx == 0L) return null;
            return new long[]{rx, tx};
        } catch (Exception e) {
            return null;
        }
    }
}
