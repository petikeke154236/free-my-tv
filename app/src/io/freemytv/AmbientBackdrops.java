package io.freemytv;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Curated daily scenic/ambient 1080p wallpapers (from Bing's public HPImageArchive feed, no API key needed).
 * Fetches up to 16 recent daily photos (idx=0&n=8 + idx=8&n=8) and keeps a rolling cache of up to 30 JPEGs
 * (~5 MB total) in cacheDir/ambient, adding new daily photos automatically and rotating every 5 minutes
 * when Prefs.ambient() is enabled and no own photos are active.
 */
final class AmbientBackdrops {
    private AmbientBackdrops() {}

    private static final String[] FEEDS = {
        "https://www.bing.com/HPImageArchive.aspx?format=js&idx=0&n=8&mkt=en-US",
        "https://www.bing.com/HPImageArchive.aspx?format=js&idx=8&n=8&mkt=en-US"
    };
    private static final int MAX_CACHED = 30;
    private static final long REFRESH_MS = 12L * 3_600_000L;
    private static final long ROTATE_MS = 300_000L; // 5 minutes
    private static final ExecutorService pool = Executors.newSingleThreadExecutor();
    private static volatile boolean fetching = false;
    private static volatile long lastFetch = 0;

    private static File dir(Context c) {
        return new File(c.getCacheDir(), "ambient");
    }

    static synchronized List<File> cachedFiles(Context c) {
        File d = dir(c);
        File[] arr = d.exists() ? d.listFiles((dir1, name) -> name.endsWith(".jpg") && !name.endsWith(".part")) : null;
        List<File> list = new ArrayList<>();
        if (arr != null) {
            Arrays.sort(arr);
            Collections.addAll(list, arr);
        }
        return list;
    }

    static synchronized File wanted(Context c, Runnable onReady) {
        if (!Prefs.ambient()) return null;
        File d = dir(c);
        File[] arr = d.exists() ? d.listFiles((dir1, name) -> name.endsWith(".jpg") && !name.endsWith(".part")) : null;
        List<File> list = new ArrayList<>();
        if (arr != null) {
            Arrays.sort(arr);
            Collections.addAll(list, arr);
        }
        long now = System.currentTimeMillis();
        if (!fetching && (list.isEmpty() || now - lastFetch > REFRESH_MS)) {
            fetching = true;
            Context app = c.getApplicationContext();
            pool.execute(() -> fetch(app, onReady));
        }
        if (list.isEmpty()) return null;
        int idx = (int) ((now / ROTATE_MS) % list.size());
        return list.get(idx);
    }

    private static void fetch(Context c, Runnable onReady) {
        boolean gotAny = false;
        boolean notifiedFirst = false;
        try {
            File d = dir(c);
            if (!d.exists()) d.mkdirs();
            for (String feed : FEEDS) {
                String json = httpGetText(feed);
                if (json == null) continue;
                JSONArray images = new JSONObject(json).optJSONArray("images");
                if (images == null) continue;
                for (int i = 0; i < images.length(); i++) {
                    JSONObject item = images.optJSONObject(i);
                    if (item == null) continue;
                    String rel = item.optString("url", "");
                    if (rel.isEmpty()) continue;
                    String date = item.optString("startdate", "").replaceAll("[^0-9]", "");
                    if (date.isEmpty()) date = String.valueOf(Math.abs(rel.hashCode()));
                    File target = new File(d, "ambient_" + date + ".jpg");
                    if (target.exists() && target.length() > 10_000L) {
                        gotAny = true;
                        continue;
                    }
                    String fullUrl = rel.startsWith("http") ? rel : "https://www.bing.com" + rel;
                    File part = new File(d, target.getName() + ".part");
                    if (download(fullUrl, part)) {
                        if (part.renameTo(target)) {
                            gotAny = true;
                            if (!notifiedFirst && onReady != null) {
                                notifiedFirst = true;
                                onReady.run();
                            }
                        } else {
                            part.delete();
                        }
                    }
                }
            }
            pruneOld(d);
            if (gotAny) {
                lastFetch = System.currentTimeMillis();
                if (onReady != null) onReady.run();
            }
        } catch (Exception e) {
            AppLog.w("ambient: fetch failed: " + e.getMessage());
        } finally {
            fetching = false;
        }
    }

    private static void pruneOld(File d) {
        File[] arr = d.listFiles((dir1, name) -> name.endsWith(".jpg") && !name.endsWith(".part"));
        if (arr == null || arr.length <= MAX_CACHED) return;
        Arrays.sort(arr); // oldest date first (ambient_YYYYMMDD.jpg)
        int toDelete = arr.length - MAX_CACHED;
        for (int i = 0; i < toDelete; i++) arr[i].delete();
    }

    private static String httpGetText(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) return null;
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int r;
                while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static boolean download(String urlStr, File dest) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(12000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) return false;
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 FileOutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[8192];
                int r;
                long total = 0;
                while ((r = in.read(buf)) != -1) {
                    out.write(buf, 0, r);
                    total += r;
                    if (total > 4_000_000L) return false;
                }
                return total > 10_000L;
            }
        } catch (Exception e) {
            dest.delete();
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
