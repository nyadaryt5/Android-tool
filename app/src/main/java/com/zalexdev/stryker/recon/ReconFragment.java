package com.zalexdev.stryker.recon;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.zalexdev.stryker.R;
import com.zalexdev.stryker.utils.Core;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;

/**
 * Device Recon — host intelligence added in the EXTENDED build.
 *
 * The no-root half reads build fields and parses /proc/net directly
 * (arp, route, tcp listeners), which Android allows without any
 * privilege. The root half fans out read-only diagnostics through
 * Core.customCommand() (su), so rooted users get iptables, mounts,
 * getprop, package and socket dumps without leaving the app.
 */
public class ReconFragment extends Fragment {

    private Core core;
    private final Handler main = new Handler(Looper.getMainLooper());

    private TextView hostResult;
    private TextView rootResult;
    private volatile String lastHostReport = "";
    private volatile String lastRootReport = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recon, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        core = new Core(requireContext());

        hostResult = view.findViewById(R.id.recon_host_result);
        rootResult = view.findViewById(R.id.recon_root_result);

        view.findViewById(R.id.recon_refresh).setOnClickListener(v -> collectHostInfo());

        boolean rootless = core.isRootless();
        TextView hint = view.findViewById(R.id.recon_root_hint);
        if (rootless) {
            hint.setText("Rootless engine active — su diagnostics unavailable");
        }

        view.findViewById(R.id.recon_root_iptables).setOnClickListener(v ->
                runRoot("iptables -L -n -v", "iptables -L -n -v"));
        view.findViewById(R.id.recon_root_mounts).setOnClickListener(v ->
                runRoot("cat /proc/mounts", "cat /proc/mounts"));
        view.findViewById(R.id.recon_root_props).setOnClickListener(v ->
                runRoot("getprop", "getprop"));
        view.findViewById(R.id.recon_root_packages).setOnClickListener(v ->
                runRoot("pm list packages -3", "pm list packages -3"));
        view.findViewById(R.id.recon_root_netstat).setOnClickListener(v ->
                runRoot("cat /proc/net/tcp /proc/net/tcp6 /proc/net/udp /proc/net/udp6",
                        "cat /proc/net/tcp /proc/net/tcp6 /proc/net/udp /proc/net/udp6"));
        view.findViewById(R.id.recon_export).setOnClickListener(v -> exportReport());

        collectHostInfo();
    }

    private void post(Runnable r) {
        main.post(() -> {
            if (isAdded()) r.run();
        });
    }

    /* ================================================================
     * NO-ROOT HOST PROFILE
     * ================================================================ */

    private void collectHostInfo() {
        hostResult.setText("collecting…");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("== DEVICE ==\n");
            sb.append("  manufacturer: ").append(Build.MANUFACTURER).append('\n');
            sb.append("  model:        ").append(Build.MODEL).append('\n');
            sb.append("  device:       ").append(Build.DEVICE).append('\n');
            sb.append("  product:      ").append(Build.PRODUCT).append('\n');
            sb.append("  hardware:     ").append(Build.HARDWARE).append('\n');
            sb.append("  board:        ").append(Build.BOARD).append('\n');
            sb.append("  fingerprint:  ").append(Build.FINGERPRINT).append('\n');
            sb.append("  android:      ").append(Build.VERSION.RELEASE)
                    .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
            if (Build.VERSION.SDK_INT >= 23) {
                sb.append("  security patch: ").append(Build.VERSION.SECURITY_PATCH).append('\n');
            }
            sb.append("  abis:         ");
            String[] abis = Build.SUPPORTED_ABIS;
            for (int i = 0; i < abis.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(abis[i]);
            }
            sb.append('\n');
            sb.append("  selinux:      ").append(selinuxState()).append('\n');
            sb.append("  rootless VM:  ").append(core.isRootless() ? "yes (QEMU engine)" : "no")
                    .append('\n');

            sb.append("\n== INTERFACES ==\n");
            try {
                Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
                while (ifs.hasMoreElements()) {
                    NetworkInterface ni = ifs.nextElement();
                    StringBuilder line = new StringBuilder("  " + ni.getName() + "  ");
                    line.append(ni.isUp() ? "UP" : "down").append(' ');
                    if (ni.isLoopback()) line.append("LOOP ");
                    try {
                        line.append("mtu=").append(ni.getMTU()).append(' ');
                    } catch (Exception ignored) {
                    }
                    byte[] mac = null;
                    try {
                        mac = ni.getHardwareAddress();
                    } catch (Exception ignored) {
                    }
                    if (mac != null && mac.length == 6) {
                        line.append("mac=").append(String.format(Locale.US,
                                "%02x:%02x:%02x:%02x:%02x:%02x",
                                mac[0], mac[1], mac[2], mac[3], mac[4], mac[5])).append(' ');
                    }
                    for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                        line.append('\n').append("      ").append(addr.getHostAddress());
                    }
                    sb.append(line).append('\n');
                }
            } catch (Exception e) {
                sb.append("  error: ").append(e.getClass().getSimpleName()).append('\n');
            }

            sb.append("\n== ARP TABLE (/proc/net/arp) ==\n");
            appendProc(sb, "/proc/net/arp", 60);

            sb.append("\n== ROUTES (/proc/net/route) ==\n");
            appendRoutes(sb);

            sb.append("\n== LISTENING TCP (/proc/net/tcp*) ==\n");
            appendListeners(sb, "/proc/net/tcp");
            appendListeners(sb, "/proc/net/tcp6");

            final String report = sb.toString();
            lastHostReport = report;
            post(() -> hostResult.setText(report));
        }, "recon-host").start();
    }

    private String selinuxState() {
        try {
            FileInputStream fis = new FileInputStream("/sys/fs/selinux/enforce");
            int b = fis.read();
            fis.close();
            return b == '1' ? "enforcing" : "permissive";
        } catch (Exception e) {
            return "unknown (unprivileged read blocked)";
        }
    }

    private static void appendProc(StringBuilder sb, String path, int maxLines) {
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(path)));
            String line;
            int n = 0;
            while ((line = r.readLine()) != null && n++ < maxLines) {
                sb.append("  ").append(line.trim()).append('\n');
            }
            r.close();
            if (n == 0) sb.append("  (empty)\n");
        } catch (Exception e) {
            sb.append("  unreadable: ").append(e.getClass().getSimpleName()).append('\n');
        }
    }

    private static void appendRoutes(StringBuilder sb) {
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/net/route")));
            String line = r.readLine(); // header
            int n = 0;
            while ((line = r.readLine()) != null && n++ < 40) {
                String[] f = line.trim().split("\\s+");
                if (f.length < 8) continue;
                sb.append("  ").append(f[0])
                        .append("  dst=").append(hexIp(f[1]))
                        .append("  gw=").append(hexIp(f[2]))
                        .append("  mask=").append(hexIp(f[7]))
                        .append("  flags=").append(f[3])
                        .append('\n');
            }
            r.close();
            if (n == 0) sb.append("  (none)\n");
        } catch (Exception e) {
            sb.append("  unreadable: ").append(e.getClass().getSimpleName()).append('\n');
        }
    }

    private static void appendListeners(StringBuilder sb, String path) {
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(path)));
            String line = r.readLine(); // header
            int n = 0;
            while ((line = r.readLine()) != null) {
                String[] f = line.trim().split("\\s+");
                if (f.length < 4) continue;
                if (f[3].equals("0A")) { // TCP_LISTEN
                    sb.append("  LISTEN ").append(hexIp(f[1])).append('\n');
                    if (++n >= 60) break;
                }
            }
            r.close();
        } catch (Exception ignored) {
        }
    }

    /** /proc hex addresses are little-endian per 32-bit word. */
    private static String hexIp(String hex) {
        try {
            if (hex.length() == 8) {
                long v = Long.parseLong(hex, 16);
                return (v & 0xFF) + "." + ((v >> 8) & 0xFF) + "." + ((v >> 16) & 0xFF) + "." + ((v >> 24) & 0xFF);
            }
            if (hex.length() == 32) {
                // IPv6: 4 little-endian words
                StringBuilder sb = new StringBuilder();
                for (int w = 3; w >= 0; w--) {
                    String word = hex.substring(w * 8, w * 8 + 8);
                    for (int b = 3; b >= 0; b--) {
                        sb.append(String.format(Locale.US, "%02x",
                                Integer.parseInt(word.substring(b * 2, b * 2 + 2), 16)));
                        if (b == 2 && w > 0) sb.append(':');
                    }
                    if (w > 0) sb.append(':');
                }
                return sb.toString();
            }
        } catch (Exception ignored) {
        }
        return hex;
    }

    /* ================================================================
     * ROOT DEEP-DIVE
     * ================================================================ */

    private void runRoot(final String cmd, final String title) {
        if (core.isRootless()) {
            core.toaster("Rootless engine — su not available");
            return;
        }
        rootResult.setText("$ " + title + "\nrunning…");
        new Thread(() -> {
            String out;
            try {
                ArrayList<String> lines = core.customCommand(cmd, true);
                StringBuilder sb = new StringBuilder("$ " + title + "\n");
                int shown = 0;
                for (String l : lines) {
                    sb.append(l).append('\n');
                    if (++shown >= 400) {
                        sb.append("… (truncated at 400 lines)\n");
                        break;
                    }
                }
                out = sb.toString();
            } catch (Exception e) {
                out = "$ " + title + "\nerror: " + e.getClass().getSimpleName();
            }
            lastRootReport = out;
            final String f = out;
            post(() -> rootResult.setText(f));
        }, "recon-root").start();
    }

    /* ================================================================
     * EXPORT
     * ================================================================ */

    private void exportReport() {
        final String host = lastHostReport;
        final String root = lastRootReport;
        if (host == null || host.isEmpty()) {
            core.toaster("Refresh first");
            return;
        }
        new Thread(() -> {
            try {
                File dir = new File(core.getShareRoot());
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "recon-" + stamp() + ".txt");
                FileOutputStream fos = new FileOutputStream(out);
                fos.write(("StrykerOSS Device Recon — " + new Date() + "\n\n").getBytes("UTF-8"));
                fos.write(host.getBytes("UTF-8"));
                if (root != null && !root.isEmpty()) {
                    fos.write("\n== ROOT DUMP ==\n".getBytes("UTF-8"));
                    fos.write(root.getBytes("UTF-8"));
                }
                fos.close();
                post(() -> core.toaster("Report saved: " + out.getAbsolutePath()));
            } catch (Exception e) {
                post(() -> core.toaster("Export failed: " + e.getClass().getSimpleName()));
            }
        }, "recon-export").start();
    }

    @SuppressLint("SimpleDateFormat")
    private static String stamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
    }
}
