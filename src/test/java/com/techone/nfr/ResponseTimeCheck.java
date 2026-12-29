package com.techone.nfr;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TEST-01: measures NFR-1, the response time with 20 customers at the same time. Each customer signs
 * in, then keeps viewing the catalogue and ordering 1 unit of a random product, with no pause. The
 * requests of the 30-second warm-up aren't counted, those of the 5 minutes after it are. A response
 * time runs from sending the request to the last byte of the answer.
 *
 * <p>This is not a JUnit test: it needs the running app, with the 40 products of
 * {@code nfr-1-products.sql}, and takes 6 minutes. CI runs it in the test environment when someone
 * asks for it (docs/ci.md, "Response time check"). It only uses the JDK, so Java can run this file:
 *
 * <pre>java src/test/java/com/techone/nfr/ResponseTimeCheck.java http://localhost:4567</pre>
 *
 * <p>SEED_PASSWORD is the password of the seed accounts. WARM_UP_SECONDS and MEASURE_SECONDS make a
 * shorter trial, which doesn't count as a check of NFR-1. The report is Markdown, on standard output.
 * The exit code is 1 when NFR-1 isn't met.
 */
public final class ResponseTimeCheck {

    private static final int CUSTOMERS = 20;
    private static final int PRODUCTS = 40;
    private static final int LIMIT_MS = 2000;
    private static final double SHARE_WITHIN_LIMIT = 0.95;
    private static final Duration GIVE_UP_AFTER = Duration.ofSeconds(60);
    private static final int NO_ANSWER = 0;

    private static final Pattern PRODUCT_ID = Pattern.compile("\"id\":(\\d+)");
    private static final Pattern TOKEN = Pattern.compile("\"token\":\"([^\"]+)\"");

    private ResponseTimeCheck() {
    }

    public static void main(String[] args) throws Exception {
        String url = args[0];
        String password = System.getenv("SEED_PASSWORD");
        int warmUpSeconds = seconds("WARM_UP_SECONDS", 30);
        int measureSeconds = seconds("MEASURE_SECONDS", 300);

        requireTheProducts(url);
        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < CUSTOMERS; i++) {
            // The seed data has two customer accounts, so ten customers share each one. Everyone has
            // their own session and connection.
            customers.add(Customer.signIn(url, "customer" + (i % 2 + 1) + "@techone.test", password));
        }

        long start = System.nanoTime();
        long measureFrom = start + Duration.ofSeconds(warmUpSeconds).toNanos();
        long end = measureFrom + Duration.ofSeconds(measureSeconds).toNanos();
        List<Request> measured = new ArrayList<>();
        ExecutorService threads = Executors.newFixedThreadPool(CUSTOMERS);
        try {
            List<Future<List<Request>>> running = new ArrayList<>();
            for (Customer customer : customers) {
                running.add(threads.submit(() -> customer.shopUntil(end)));
            }
            for (Future<List<Request>> customer : running) {
                customer.get().stream().filter(request -> request.sentAt() >= measureFrom).forEach(measured::add);
            }
        } finally {
            threads.shutdownNow();
        }

        List<Result> results = List.of(
                Result.of("GET /products", 200, measured),
                Result.of("POST /orders", 201, measured));
        System.out.println(report(results, warmUpSeconds, measureSeconds));
        System.exit(results.stream().allMatch(Result::passed) ? 0 : 1);
    }

    private static int seconds(String name, int standard) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? standard : Integer.parseInt(value);
    }

    /** With other data the check would measure something else, for example refused orders. */
    private static void requireTheProducts(String url) throws IOException, InterruptedException {
        HttpResponse<String> catalogue = HttpClient.newHttpClient()
                .send(HttpRequest.newBuilder(URI.create(url + "/products")).build(), HttpResponse.BodyHandlers.ofString());
        long products = PRODUCT_ID.matcher(catalogue.body()).results().count();
        if (products != PRODUCTS) {
            throw new IllegalStateException("Expected " + PRODUCTS + " products but found " + products
                    + ". Load src/test/resources/nfr/nfr-1-products.sql into a fresh database first.");
        }
    }

    static String report(List<Result> results, int warmUpSeconds, int measureSeconds) {
        StringBuilder text = new StringBuilder("## NFR-1 response time: "
                + (results.stream().allMatch(Result::passed) ? "met" : "NOT met") + "\n\n");
        text.append("%d customers at the same time, %d products, %d s measured after a %d s warm-up.%n%n"
                .formatted(CUSTOMERS, PRODUCTS, measureSeconds, warmUpSeconds));
        text.append("| Endpoint | Requests | Within 2 s | Median | 95th percentile | Slowest | 5xx | Other wrong answers |\n");
        text.append("|---|---|---|---|---|---|---|---|\n");
        for (Result result : results) {
            text.append(String.format(Locale.ROOT, "| `%s` | %d | %.2f %% | %.0f ms | %.0f ms | %.0f ms | %d | %d |%n",
                    result.endpoint(), result.requests(), 100 * result.shareWithinLimit(), result.medianMs(),
                    result.p95Ms(), result.slowestMs(), result.serverErrors(), result.otherWrongAnswers()));
        }
        text.append("\nThreshold: at least 95 % of each endpoint's requests answered within 2 seconds, and none with a 5xx error.");
        return text.toString().replace("\r\n", "\n");
    }

    /** One request: when it was sent, how long the answer took, and its status (0 without an answer). */
    record Request(String endpoint, long sentAt, long nanos, int status) {

        double millis() {
            return nanos / 1_000_000.0;
        }
    }

    /** What was measured for one endpoint. */
    record Result(String endpoint, int requests, double shareWithinLimit, double medianMs, double p95Ms,
            double slowestMs, long serverErrors, long otherWrongAnswers) {

        static Result of(String endpoint, int expectedStatus, List<Request> all) {
            List<Request> mine = all.stream().filter(request -> request.endpoint().equals(endpoint)).toList();
            if (mine.isEmpty()) {
                throw new IllegalStateException("No " + endpoint + " request was measured");
            }
            double[] millis = mine.stream().mapToDouble(Request::millis).sorted().toArray();
            long within = mine.stream()
                    .filter(request -> request.status() != NO_ANSWER && request.millis() <= LIMIT_MS).count();
            long serverErrors = mine.stream().filter(request -> request.status() >= 500).count();
            long wrong = mine.stream().filter(request -> request.status() != expectedStatus).count();
            return new Result(endpoint, mine.size(), (double) within / mine.size(), percentile(millis, 50),
                    percentile(millis, 95), millis[millis.length - 1], serverErrors, wrong - serverErrors);
        }

        /**
         * NFR-1's threshold. Another wrong answer, such as 409 or none at all, fails the check too:
         * then it didn't measure what the requirement describes.
         */
        boolean passed() {
            return shareWithinLimit >= SHARE_WITHIN_LIMIT && serverErrors == 0 && otherWrongAnswers == 0;
        }
    }

    /** The smallest value that at least this percentage of the sorted values doesn't exceed. */
    static double percentile(double[] sorted, int percent) {
        return sorted[Math.ceilDiv(sorted.length * percent, 100) - 1];
    }

    /** One virtual customer with their own session and connection. */
    private record Customer(String url, HttpClient client, String token) {

        static Customer signIn(String url, String email, String password) throws IOException, InterruptedException {
            HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
            HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(url + "/sign-in"))
                    .POST(HttpRequest.BodyPublishers.ofString(
                            "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                    .build(), HttpResponse.BodyHandlers.ofString());
            Matcher token = TOKEN.matcher(answer.body());
            if (!token.find()) {
                throw new IllegalStateException("Could not sign in " + email + ": " + answer.statusCode());
            }
            return new Customer(url, client, token.group(1));
        }

        /** Views the catalogue and orders 1 unit of a random product, again and again until this time. */
        List<Request> shopUntil(long end) throws InterruptedException {
            List<Request> requests = new ArrayList<>();
            String[] products = {};
            while (System.nanoTime() < end) {
                StringBuilder catalogue = new StringBuilder();
                requests.add(send("GET /products", HttpRequest.newBuilder(URI.create(url + "/products")), catalogue));
                String[] seen = PRODUCT_ID.matcher(catalogue).results().map(id -> id.group(1)).toArray(String[]::new);
                products = seen.length > 0 ? seen : products;
                if (products.length == 0) {
                    continue;
                }
                String product = products[ThreadLocalRandom.current().nextInt(products.length)];
                requests.add(send("POST /orders", HttpRequest.newBuilder(URI.create(url + "/orders"))
                        .header("Authorization", "Bearer " + token)
                        .POST(HttpRequest.BodyPublishers.ofString(
                                "{\"lines\":[{\"productId\":" + product + ",\"quantity\":1}]}")), new StringBuilder()));
            }
            return requests;
        }

        private Request send(String endpoint, HttpRequest.Builder request, StringBuilder body)
                throws InterruptedException {
            HttpRequest ready = request.timeout(GIVE_UP_AFTER).build();
            long sentAt = System.nanoTime();
            int status;
            try {
                HttpResponse<String> answer = client.send(ready, HttpResponse.BodyHandlers.ofString());
                status = answer.statusCode();
                body.append(answer.body());
            } catch (IOException e) {
                status = NO_ANSWER;
            }
            return new Request(endpoint, sentAt, System.nanoTime() - sentAt, status);
        }
    }
}
