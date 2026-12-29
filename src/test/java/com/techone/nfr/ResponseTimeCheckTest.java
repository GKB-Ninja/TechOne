package com.techone.nfr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.techone.nfr.ResponseTimeCheck.Request;
import com.techone.nfr.ResponseTimeCheck.Result;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TEST-01: {@link ResponseTimeCheck} counts right, so its verdict on NFR-1 can be trusted. */
class ResponseTimeCheckTest {

    /** 100 orders: this many take 2001 ms, the others exactly 2000 ms, all answered with 201. */
    private static List<Request> ordersWithSlow(int slow) {
        return new ArrayList<>(IntStream.range(0, 100).mapToObj(i -> order(i < slow ? 2001 : 2000, 201)).toList());
    }

    private static Request order(long millis, int status) {
        return new Request("POST /orders", 0, millis * 1_000_000, status);
    }

    private static Result resultOf(List<Request> requests) {
        return Result.of("POST /orders", 201, requests);
    }

    @Test
    @DisplayName("NFR-1: 95 of 100 requests within 2 seconds is enough, 94 is not")
    void at95PercentTheThresholdIsMet() {
        assertTrue(resultOf(ordersWithSlow(5)).passed());
        assertFalse(resultOf(ordersWithSlow(6)).passed());
    }

    @Test
    @DisplayName("NFR-1: one fast 5xx answer, one 409 or one request without an answer fails the check")
    void anyWrongAnswerFails() {
        for (int status : new int[] {503, 409, 0}) {
            List<Request> requests = ordersWithSlow(0);
            requests.set(0, order(5, status));

            Result result = resultOf(requests);

            assertFalse(result.passed(), "status " + status);
            assertEquals(status == 503 ? 1 : 0, result.serverErrors());
            assertEquals(status == 503 ? 0 : 1, result.otherWrongAnswers());
        }
    }

    @Test
    @DisplayName("NFR-1: the percentiles are taken from the requests of that endpoint only")
    void percentilesPerEndpoint() {
        List<Request> requests = new ArrayList<>(IntStream.rangeClosed(1, 200).mapToObj(i -> order(i, 201)).toList());
        requests.add(new Request("GET /products", 0, 9_000_000_000L, 200));

        Result result = resultOf(requests);

        assertEquals(200, result.requests());
        assertEquals(100, result.medianMs());
        assertEquals(190, result.p95Ms());
        assertEquals(200, result.slowestMs());
    }
}
