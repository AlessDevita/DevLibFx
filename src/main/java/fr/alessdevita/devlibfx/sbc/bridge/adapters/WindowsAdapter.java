package fr.alessdevita.devlibfx.sbc.bridge.adapters;

/**
 * Windows-specific adapter. For now it uses default ProcessBuilder behavior.
 * You can extend this to manage services (sc.exe), suspend via native calls, etc.
 */
public class WindowsAdapter extends SystemAdapter {

    @Override
    protected long[] readNetworkBytesTotal() {
        // Best-effort using `netstat -e` which reports received/sent bytes since boot.
        // Note: output can be localized; parsing is heuristic.
        try {
            Process p = new ProcessBuilder("cmd", "/c", "netstat", "-e").start();
            String out = new String(p.getInputStream().readAllBytes(), java.nio.charset.Charset.defaultCharset());
            p.waitFor(2, java.util.concurrent.TimeUnit.SECONDS);

            // Look for the last line that has two large integers (received + sent).
            String[] lines = out.split("\\R");
            for (int i = lines.length - 1; i >= 0; i--) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                String[] nums = line.replaceAll("[^0-9 ]", " ").trim().split("\\s+");
                if (nums.length >= 2) {
                    // take last two numbers
                    long a = Long.parseLong(nums[nums.length - 2]);
                    long b = Long.parseLong(nums[nums.length - 1]);
                    if (a > 0 || b > 0) return new long[]{a, b};
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
