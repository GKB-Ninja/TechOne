package com.techone.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.techone.acceptance.RunningApp.Answer;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * UI-02: the real browser pages in the running app. {@code PageHandlerTest} uses its own small pages,
 * so only a test of the whole app shows that the customer and staff pages are there. What a page
 * does with the API's answers is checked by hand in a browser; the rules behind the answers are
 * tested at API level ({@link MainWorkflowTest}, {@link AccessProtectionTest}).
 */
class PagesTest {

    private static final Pattern PAGE_FILE = Pattern.compile("(?:src|href)=\"(/[^\"]+\\.(?:js|css))\"");
    private static final Pattern HEADING = Pattern.compile("<h2>([^<]+)</h2>");

    private static RunningApp app;

    @BeforeAll
    static void startTheApp() throws IOException {
        app = new RunningApp();
    }

    @AfterAll
    static void stopTheApp() {
        if (app != null) {
            app.close();
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/", "/staff.html"})
    @DisplayName("UI-02: the customer page and the staff page open without signing in, with every script and style sheet they name")
    void pageIsServedWithItsFiles(String path) throws Exception {
        Answer page = app.get(path, null);

        assertEquals(200, page.status(), path);
        List<String> files = allIn(page, PAGE_FILE);
        assertFalse(files.isEmpty(), path + " names no script or style sheet");
        for (String file : files) {
            assertEquals(200, app.get(file, null).status(), file);
        }
    }

    @Test
    @DisplayName("UI-02 (CH-3): the staff page has a part for each staff task, in the order the owner asked for")
    void staffPageHasEveryTaskInTheOwnersOrder() throws Exception {
        Answer page = app.get("/staff.html", null);

        assertEquals(List.of("Returns waiting for a decision", "Record a returned item",
                "Ship and deliver orders", "Change stock"), allIn(page, HEADING));
    }

    /** The first group of every match, in the order of the page. */
    private static List<String> allIn(Answer page, Pattern pattern) {
        return pattern.matcher(page.body()).results().map(match -> match.group(1)).toList();
    }
}
