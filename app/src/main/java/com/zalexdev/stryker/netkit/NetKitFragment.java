package com.zalexdev.stryker.netkit;

import android.annotation.SuppressLint;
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

import com.google.android.material.textfield.TextInputEditText;
import com.zalexdev.stryker.R;
import com.zalexdev.stryker.utils.Core;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.net.ssl.HttpsURLConnection;

/**
 * Net Toolkit — root-free network utilities added in the EXTENDED build.
 * Everything here runs in plain Java (sockets, datagrams, HttpURLConnection),
 * so it works identically on rooted chroot devices, rootless QEMU VMs and
 * completely un-rooted installs with no engine started at all.
 */
public class NetKitFragment extends Fragment {

    private static final String TOP_100 = "7,9,13,21,22,23,25,26,37,53,79,80,81,88,106,110,111," +
            "113,119,135,139,143,144,161,179,199,211,222,254,255,256,389,427,443,444,445,464,465," +
            "500,502,512,513,514,515,548,554,587,593,623,631,636,646,648,666,667,668,683,687,691," +
            "700,808,843,873,902,990,993,995,1025,1026,1027,1028,1029,1129,1433,1434,1720,1723," +
            "1755,2000,2001,2049,2121,2717,3000,3128,3306,3389,3986,4899,5000,5009,5051,5060," +
            "5101,5190,5357,5432,5631,5666,5800,5900,6000,6001,6646,7070,8000,8008,8009,8080,8081," +
            "8443,8888,9100,9999,10000,32768,49152,49153,49154,49155,49156,49157";

    private static final String WEB_DB = "21,22,25,53,80,110,143,443,465,587,993,995,1433,1434," +
            "3306,3389,5432,6379,8080,8443,9200,9300,11211,27017";

    private Core core;
    private final Handler main = new Handler(Looper.getMainLooper());

    private TextInputEditText scanHost;
    private TextInputEditText scanPorts;
    private TextView scanStatus;
    private TextView scanResult;
    private volatile boolean scanRunning = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_netkit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        core = new Core(requireContext());

        scanHost = view.findViewById(R.id.netkit_scan_host);
        scanPorts = view.findViewById(R.id.netkit_scan_ports);
        scanStatus = view.findViewById(R.id.netkit_scan_status);
        scanResult = view.findViewById(R.id.netkit_scan_result);

        view.findViewById(R.id.netkit_ports_top100).setOnClickListener(
                v -> scanPorts.setText(TOP_100));
        view.findViewById(R.id.netkit_ports_web).setOnClickListener(
                v -> scanPorts.setText(WEB_DB));
        view.findViewById(R.id.netkit_ports_all).setOnClickListener(
                v -> scanPorts.setText("1-1024"));
        view.findViewById(R.id.netkit_scan_run).setOnClickListener(v -> startScan());
        view.findViewById(R.id.netkit_scan_export).setOnClickListener(v -> exportScan());

        TextInputEditText dnsHost = view.findViewById(R.id.netkit_dns_host);
        TextInputEditText dnsServer = view.findViewById(R.id.netkit_dns_server);
        TextView dnsResult = view.findViewById(R.id.netkit_dns_result);
        view.findViewById(R.id.netkit_dns_a).setOnClickListener(
                v -> dnsQuery(dnsHost, dnsServer, 1, "A", dnsResult));
        view.findViewById(R.id.netkit_dns_aaaa).setOnClickListener(
                v -> dnsQuery(dnsHost, dnsServer, 28, "AAAA", dnsResult));
        view.findViewById(R.id.netkit_dns_mx).setOnClickListener(
                v -> dnsQuery(dnsHost, dnsServer, 15, "MX", dnsResult));
        view.findViewById(R.id.netkit_dns_txt).setOnClickListener(
                v -> dnsQuery(dnsHost, dnsServer, 16, "TXT", dnsResult));
        view.findViewById(R.id.netkit_dns_ptr).setOnClickListener(
                v -> ptrQuery(dnsHost, dnsServer, dnsResult));

        TextInputEditText whoisQuery = view.findViewById(R.id.netkit_whois_query);
        TextView whoisResult = view.findViewById(R.id.netkit_whois_result);
        view.findViewById(R.id.netkit_whois_run).setOnClickListener(
                v -> whoisLookup(whoisQuery, whoisResult));

        TextInputEditText httpUrl = view.findViewById(R.id.netkit_http_url);
        TextView httpResult = view.findViewById(R.id.netkit_http_result);
        view.findViewById(R.id.netkit_http_run).setOnClickListener(
                v -> httpInspect(httpUrl, httpResult));

        TextInputEditText subnetInput = view.findViewById(R.id.netkit_subnet_input);
        TextView subnetResult = view.findViewById(R.id.netkit_subnet_result);
        view.findViewById(R.id.netkit_subnet_run).setOnClickListener(
                v -> subnetCalc(subnetInput, subnetResult));
    }

    private void post(Runnable r) {
        main.post(() -> {
            if (isAdded()) r.run();
        });
    }

    /* ================================================================
     * TCP PORT SCANNER — connect scan with banner grab, thread pool.
     * ================================================================ */

    private void startScan() {
        if (scanRunning) {
            core.toaster("Scan already running…");
            return;
        }
        final String host = text(scanHost);
        final List<Integer> ports = parsePorts(text(scanPorts));
        if (host.isEmpty()) {
            core.toaster("Enter a target host");
            return;
        }
        if (ports.isEmpty()) {
            core.toaster("Enter ports (e.g. 22,80 or 1-1024)");
            return;
        }
        if (ports.size() > 4096) {
            core.toaster("Max 4096 ports per scan");
            return;
        }
        scanRunning = true;
        scanResult.setText("");
        new Thread(() -> {
            final long start = System.currentTimeMillis();
            final TreeMap<Integer, String> open = new TreeMap<>();
            final AtomicInteger done = new AtomicInteger(0);
            ExecutorService pool = Executors.newFixedThreadPool(Math.min(32, Math.max(8, ports.size())));
            for (final int port : ports) {
                pool.submit(() -> {
                    Socket s = null;
                    try {
                        s = new Socket();
                        s.connect(new java.net.InetSocketAddress(host, port), 450);
                        String banner = grabBanner(s);
                        synchronized (open) {
                            open.put(port, banner);
                        }
                        post(() -> scanResult.append(String.format(Locale.US,
                                "  %5d/tcp  OPEN%s%n", port,
                                banner.isEmpty() ? "" : "   banner: " + banner)));
                    } catch (Exception ignored) {
                    } finally {
                        if (s != null) try {
                            s.close();
                        } catch (Exception ignored) {
                        }
                        int d = done.incrementAndGet();
                        if (d % 25 == 0 || d == ports.size()) {
                            post(() -> scanStatus.setText("scanning… " + d + "/" + ports.size()));
                        }
                    }
                });
            }
            pool.shutdown();
            try {
                pool.awaitTermination(20, TimeUnit.MINUTES);
            } catch (InterruptedException ignored) {
            }
            final long ms = System.currentTimeMillis() - start;
            post(() -> {
                scanRunning = false;
                String head = "== " + host + " · " + ports.size() + " ports probed in "
                        + (ms / 1000) + "s · " + open.size() + " open ==\n";
                scanStatus.setText("done: " + open.size() + " open port(s)");
                scanResult.setText(head + scanResult.getText().toString());
            });
        }, "netkit-scan").start();
    }

    private String grabBanner(Socket s) {
        try {
            s.setSoTimeout(600);
            byte[] buf = new byte[128];
            int n = s.getInputStream().read(buf);
            if (n > 0) {
                String b = new String(buf, 0, n, "UTF-8").replaceAll("[\\r\\n\\t]+", " ").trim();
                return b.length() > 80 ? b.substring(0, 80) : b;
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private void exportScan() {
        final String content = text(scanResult);
        if (content.isEmpty()) {
            core.toaster("Nothing to export yet");
            return;
        }
        core.copyToClipBoard(content);
        new Thread(() -> {
            try {
                File dir = new File(core.getShareRoot());
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "netkit-scan-" + stamp() + ".txt");
                FileOutputStream fos = new FileOutputStream(out);
                fos.write(content.getBytes("UTF-8"));
                fos.close();
                post(() -> core.toaster("Copied + saved: " + out.getAbsolutePath()));
            } catch (Exception e) {
                post(() -> core.toaster("Copied to clipboard (file save failed)"));
            }
        }, "netkit-export").start();
    }

    private static List<Integer> parsePorts(String spec) {
        List<Integer> out = new ArrayList<>();
        if (spec == null || spec.trim().isEmpty()) return out;
        for (String part : spec.split(",")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            try {
                if (p.contains("-")) {
                    String[] r = p.split("-");
                    int a = Integer.parseInt(r[0].trim());
                    int b = Integer.parseInt(r[1].trim());
                    for (int i = Math.min(a, b); i <= Math.max(a, b) && out.size() < 5000; i++)
                        if (i > 0 && i < 65536) out.add(i);
                } else {
                    int v = Integer.parseInt(p);
                    if (v > 0 && v < 65536) out.add(v);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    /* ================================================================
     * DNS — minimal raw UDP resolver (no root, no chroot).
     * ================================================================ */

    private void dnsQuery(final TextInputEditText hostField, final TextInputEditText serverField,
                          final int qtype, final String label, final TextView out) {
        final String name = text(hostField);
        final String server = text(serverField).isEmpty() ? "8.8.8.8" : text(serverField);
        if (name.isEmpty()) {
            core.toaster("Enter a hostname");
            return;
        }
        out.setText("querying " + server + " …");
        new Thread(() -> {
            String result;
            try {
                List<String> answers = dnsResolve(server, name, qtype);
                if (answers.isEmpty()) {
                    result = label + " " + name + " → NXDOMAIN / no records";
                } else {
                    StringBuilder sb = new StringBuilder(label + " " + name + " @" + server + "\n");
                    for (String a : answers) sb.append("  ").append(a).append('\n');
                    result = sb.toString().trim();
                }
            } catch (Exception e) {
                result = "DNS error: " + e.getClass().getSimpleName() + " " + safe(e.getMessage());
            }
            final String f = result;
            post(() -> out.setText(f));
        }, "netkit-dns").start();
    }

    private void ptrQuery(final TextInputEditText ipField, final TextInputEditText serverField,
                          final TextView out) {
        final String ip = text(ipField);
        final String server = text(serverField).isEmpty() ? "8.8.8.8" : text(serverField);
        String[] octets = ip.split("\\.");
        if (octets.length != 4) {
            core.toaster("PTR needs an IPv4 address");
            return;
        }
        final String arpa = octets[3] + "." + octets[2] + "." + octets[1] + "." + octets[0]
                + ".in-addr.arpa";
        out.setText("querying PTR …");
        new Thread(() -> {
            String result;
            try {
                List<String> answers = dnsResolve(server, arpa, 12);
                result = answers.isEmpty()
                        ? "PTR " + ip + " → no records"
                        : "PTR " + ip + " → " + answers.get(0);
            } catch (Exception e) {
                result = "DNS error: " + e.getClass().getSimpleName();
            }
            final String f = result;
            post(() -> out.setText(f));
        }, "netkit-ptr").start();
    }

    /** RFC 1035 query/response in ~90 lines. Supports A, NS, PTR, MX, TXT, AAAA. */
    private static List<String> dnsResolve(String server, String qname, int qtype) throws Exception {
        int id = (int) (Math.random() * 65535);
        byte[] q = buildQuery(id, qname, qtype);
        DatagramSocket sock = new DatagramSocket();
        try {
            sock.setSoTimeout(4000);
            InetAddress srv = InetAddress.getByName(server);
            sock.send(new DatagramPacket(q, q.length, srv, 53));
            byte[] buf = new byte[1500];
            DatagramPacket in = new DatagramPacket(buf, buf.length);
            sock.receive(in);
            return parseResponse(Arrays.copyOf(buf, in.getLength()), qtype);
        } finally {
            sock.close();
        }
    }

    private static byte[] buildQuery(int id, String name, int type) throws Exception {
        java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
        b.write((id >> 8) & 0xFF);
        b.write(id & 0xFF);
        b.write(0x01); // RD
        b.write(0x00);
        b.write(0x00);
        b.write(0x01); // QDCOUNT
        b.write(0x00);
        b.write(0x00);
        b.write(0x00);
        b.write(0x00);
        b.write(0x00);
        b.write(0x00);
        for (String label : name.split("\\.")) {
            byte[] l = label.getBytes("UTF-8");
            b.write(l.length);
            b.write(l);
        }
        b.write(0);
        b.write((type >> 8) & 0xFF);
        b.write(type & 0xFF);
        b.write(0x00);
        b.write(0x01); // IN
        return b.toByteArray();
    }

    private static List<String> parseResponse(byte[] p, int wanted) throws Exception {
        List<String> out = new ArrayList<>();
        int ancount = ((p[6] & 0xFF) << 8) | (p[7] & 0xFF);
        int off = 12;
        off = skipName(p, off) + 4; // skip question
        for (int i = 0; i < ancount && off < p.length; i++) {
            off = skipName(p, off);
            int type = ((p[off] & 0xFF) << 8) | (p[off + 1] & 0xFF);
            int rdlen = ((p[off + 8] & 0xFF) << 8) | (p[off + 9] & 0xFF);
            int rdata = off + 10;
            if (type == wanted) {
                switch (type) {
                    case 1: // A
                        out.add((p[rdata] & 0xFF) + "." + (p[rdata + 1] & 0xFF) + "."
                                + (p[rdata + 2] & 0xFF) + "." + (p[rdata + 3] & 0xFF));
                        break;
                    case 28: // AAAA
                        StringBuilder ip6 = new StringBuilder();
                        for (int k = 0; k < 16; k += 2) {
                            if (k > 0) ip6.append(':');
                            ip6.append(String.format(Locale.US, "%02x%02x",
                                    p[rdata + k] & 0xFF, p[rdata + k + 1] & 0xFF));
                        }
                        out.add(ip6.toString());
                        break;
                    case 15: // MX
                        int pref = ((p[rdata] & 0xFF) << 8) | (p[rdata + 1] & 0xFF);
                        out.add(pref + " " + readName(p, rdata + 2).name);
                        break;
                    case 16: // TXT
                        StringBuilder txt = new StringBuilder();
                        int k = rdata;
                        while (k < rdata + rdlen) {
                            int len = p[k] & 0xFF;
                            txt.append(new String(p, k + 1, Math.min(len, rdata + rdlen - k - 1), "UTF-8"));
                            k += len + 1;
                        }
                        out.add(txt.toString());
                        break;
                    default: // NS, PTR, CNAME…
                        out.add(readName(p, rdata).name);
                }
            }
            off = rdata + rdlen;
        }
        return out;
    }

    /** Reads a (possibly compressed) name; returns name + offset just past it. */
    private static NameRef readName(byte[] p, int off) {
        StringBuilder sb = new StringBuilder();
        int jumped = -1;
        int guard = 0;
        while (off < p.length && guard++ < 64) {
            int len = p[off] & 0xFF;
            if (len == 0) {
                off++;
                break;
            }
            if ((len & 0xC0) == 0xC0) {
                if (jumped < 0) jumped = off + 2;
                off = ((len & 0x3F) << 8) | (p[off + 1] & 0xFF);
                continue;
            }
            try {
                sb.append(new String(p, off + 1, len, "UTF-8")).append('.');
            } catch (Exception ignored) {
            }
            off += len + 1;
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '.') sb.setLength(sb.length() - 1);
        return new NameRef(sb.toString(), jumped >= 0 ? jumped : off);
    }

    private static int skipName(byte[] p, int off) {
        return readName(p, off).end;
    }

    private static final class NameRef {
        final String name;
        final int end;

        NameRef(String name, int end) {
            this.name = name;
            this.end = end;
        }
    }

    /* ================================================================
     * WHOIS — IANA referral chain over port 43.
     * ================================================================ */

    private void whoisLookup(final TextInputEditText field, final TextView out) {
        final String query = text(field);
        if (query.isEmpty()) {
            core.toaster("Enter a domain or IP");
            return;
        }
        out.setText("looking up " + query + " …");
        new Thread(() -> {
            String result;
            try {
                String iana = whoisRaw("whois.iana.org", query);
                String refer = null;
                for (String line : iana.split("\n")) {
                    String l = line.toLowerCase(Locale.US).trim();
                    if (l.startsWith("refer:")) {
                        refer = l.substring(6).trim();
                        break;
                    }
                }
                result = refer == null ? iana : whoisRaw(refer, query);
                if (result.length() > 6000) result = result.substring(0, 6000) + "\n… (truncated)";
            } catch (Exception e) {
                result = "whois error: " + e.getClass().getSimpleName() + " " + safe(e.getMessage());
            }
            final String f = result;
            post(() -> out.setText(f));
        }, "netkit-whois").start();
    }

    private static String whoisRaw(String server, String query) throws Exception {
        Socket s = new Socket(server, 43);
        try {
            s.setSoTimeout(6000);
            OutputStream o = s.getOutputStream();
            o.write((query + "\r\n").getBytes("UTF-8"));
            o.flush();
            BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } finally {
            s.close();
        }
    }

    /* ================================================================
     * HTTP / TLS INSPECTOR — status, headers, redirect chain, cert.
     * ================================================================ */

    private void httpInspect(final TextInputEditText field, final TextView out) {
        String raw = text(field);
        if (raw.isEmpty()) {
            core.toaster("Enter a URL");
            return;
        }
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) raw = "https://" + raw;
        final String url = raw;
        out.setText("fetching " + url + " …");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            try {
                String current = url;
                for (int hop = 0; hop < 6; hop++) {
                    HttpURLConnection c = (HttpURLConnection) new URL(current).openConnection();
                    c.setConnectTimeout(6000);
                    c.setReadTimeout(6000);
                    c.setInstanceFollowRedirects(false);
                    c.setRequestProperty("User-Agent", "StrykerOSS-NetKit/6.1");
                    c.setRequestMethod("GET");
                    int code = c.getResponseCode();
                    sb.append("[").append(hop).append("] ")
                            .append(c.getURL()).append(" → HTTP ").append(code).append('\n');
                    if (c instanceof HttpsURLConnection) {
                        try {
                            Certificate[] certs = c.getServerCertificates();
                            if (certs.length > 0 && certs[0] instanceof X509Certificate) {
                                X509Certificate x = (X509Certificate) certs[0];
                                sb.append("    TLS cert: ").append(x.getSubjectDN().getName()).append('\n');
                                sb.append("    issuer:   ").append(x.getIssuerDN().getName()).append('\n');
                                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                                sb.append("    valid:    ").append(f.format(x.getNotBefore()))
                                        .append(" … ").append(f.format(x.getNotAfter())).append('\n');
                            }
                        } catch (Exception e) {
                            sb.append("    TLS cert: unavailable (").append(e.getClass().getSimpleName()).append(")\n");
                        }
                    }
                    for (Map.Entry<String, List<String>> h : c.getHeaderFields().entrySet()) {
                        if (h.getKey() != null)
                            sb.append("    ").append(h.getKey()).append(": ").append(h.getValue()).append('\n');
                    }
                    String loc = c.getHeaderField("Location");
                    c.disconnect();
                    if (code >= 300 && code < 400 && loc != null) {
                        current = loc.startsWith("http") ? loc
                                : new URL(new URL(current), loc).toString();
                        continue;
                    }
                    break;
                }
            } catch (Exception e) {
                sb.append("error: ").append(e.getClass().getSimpleName())
                        .append(" ").append(safe(e.getMessage()));
            }
            final String f = sb.toString();
            post(() -> out.setText(f));
        }, "netkit-http").start();
    }

    /* ================================================================
     * SUBNET CALCULATOR — CIDR math on long ints.
     * ================================================================ */

    private void subnetCalc(final TextInputEditText field, final TextView out) {
        final String input = text(field);
        try {
            String[] parts = input.split("/");
            long ip = ipToLong(parts[0].trim());
            int prefix = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 32;
            if (prefix < 0 || prefix > 32) throw new IllegalArgumentException("bad prefix");
            long mask = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
            long net = ip & mask;
            long bcast = net | (~mask & 0xFFFFFFFFL);
            long hosts = bcast - net - 1;
            StringBuilder sb = new StringBuilder();
            sb.append("CIDR:        ").append(longToIp(ip)).append('/').append(prefix).append('\n');
            sb.append("Network:     ").append(longToIp(net)).append('\n');
            sb.append("Netmask:     ").append(longToIp(mask)).append('\n');
            sb.append("Wildcard:    ").append(longToIp(~mask & 0xFFFFFFFFL)).append('\n');
            sb.append("Broadcast:   ").append(longToIp(bcast)).append('\n');
            if (prefix <= 30) {
                sb.append("First host:  ").append(longToIp(net + 1)).append('\n');
                sb.append("Last host:   ").append(longToIp(bcast - 1)).append('\n');
                sb.append("Usable:      ").append(hosts).append(" hosts\n");
            } else {
                sb.append("Usable:      ").append(prefix == 31 ? "2 (P2P, RFC 3021)" : "1 (host route)").append('\n');
            }
            sb.append("Total addrs: ").append((1L << (32 - prefix)));
            out.setText(sb.toString());
        } catch (Exception e) {
            out.setText("Parse error — expected form like 192.168.1.5/24");
        }
    }

    private static long ipToLong(String ip) {
        String[] o = ip.split("\\.");
        if (o.length != 4) throw new IllegalArgumentException("bad ip");
        long v = 0;
        for (String s : o) v = (v << 8) | (Long.parseLong(s.trim()) & 0xFF);
        return v;
    }

    private static String longToIp(long v) {
        return ((v >> 24) & 0xFF) + "." + ((v >> 16) & 0xFF) + "." + ((v >> 8) & 0xFF) + "." + (v & 0xFF);
    }

    /* ================================================================ */

    @SuppressLint("SimpleDateFormat")
    private static String stamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
    }

    private static String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString().trim();
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
