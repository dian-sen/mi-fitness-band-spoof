package io.github.dian_sen.bandspoof;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/** Test-only host adapter: every lookup asks os.stat for a fresh device/inode pair. */
final class HostFileIdentity {
    static final ScopedResourceCleanup.KeyReader READER = HostFileIdentity::read;
    private static Process process;
    private static BufferedReader output;
    private static BufferedWriter input;
    private static long lookups;
    private HostFileIdentity() { }

    static synchronized Object read(Path path, BasicFileAttributes attributes) throws IOException {
        String python = System.getProperty("cleanup80.python");
        String script = System.getProperty("cleanup80.statScript");
        if (python == null || script == null) {
            if (attributes.fileKey() == null) throw new IOException("Configure cleanup80 host stat adapter; fileKey unavailable");
            return attributes.fileKey();
        }
        if (process == null) {
            process = new ProcessBuilder(python, "-u", script).redirectError(ProcessBuilder.Redirect.INHERIT).start();
            input = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
            output = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            Runtime.getRuntime().addShutdownHook(new Thread(HostFileIdentity::close, "cleanup80-host-stat-close"));
        }
        String request = Base64.getEncoder().encodeToString(path.toAbsolutePath().toString().getBytes(StandardCharsets.UTF_8));
        input.write(request); input.newLine(); input.flush();
        String answer = output.readLine();
        if (answer == null || !answer.matches("[0-9]+:[1-9][0-9]*")) {
            throw new IOException("Fresh host file identity unavailable: " + answer);
        }
        lookups++;
        return answer;
    }

    private static synchronized void close() {
        if (process == null) return;
        try {
            input.write("CLOSE"); input.newLine(); input.flush(); input.close();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                System.err.println("cleanup80 host stat adapter did not exit after CLOSE; process preserved");
            }
        } catch (IOException failure) {
            System.err.println("cleanup80 host stat close failed: " + failure.getClass().getSimpleName());
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
        }
        System.out.println("cleanup80-host-stat freshLookups=" + lookups);
    }
}
