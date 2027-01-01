package il.home.salon;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Reads text from the web on a worker thread, and can be cut off from another. */
final class Web {
    volatile boolean cancelled;
    private volatile HttpURLConnection connection;

    String read(String url, int longest) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        connection = c;
        try {
            if (cancelled) throw new IOException("cancelled");
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestProperty("User-Agent", "home-screen/1.0"); // the default one names the TV model
            c.setRequestProperty("Connection", "close");
            int status = c.getResponseCode();
            if (status != 200) throw new IOException("status " + status);
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] part = new byte[4096];
            for (int n; (n = in.read(part)) >= 0; ) {
                if (cancelled) throw new IOException("cancelled");
                out.write(part, 0, n);
                if (out.size() > longest) throw new IOException("reply too long");
            }
            return out.toString("UTF-8");
        } finally {
            c.disconnect();
        }
    }

    void cancel() {
        cancelled = true;
        new Thread("web-cancel") { // closing a secure connection is itself network work
            @Override public void run() {
                HttpURLConnection c = connection;
                if (c != null) c.disconnect();
            }
        }.start();
    }
}
