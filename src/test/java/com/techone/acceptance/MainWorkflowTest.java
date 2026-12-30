package com.techone.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.techone.AtOnce;
import com.techone.acceptance.RunningApp.Answer;
import com.techone.user.Role;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TEST-01: the acceptance scenarios AT-1 to AT-7 in {@code docs/test-report.md}; AT-7 came with
 * RETURN-06. They follow the main workflow (order, delivery, return, decision, restock) through the
 * HTTP API of the running app and its PostgreSQL database. Everything is checked as the customer
 * and the staff see it, in the API's answers. The products are Accessories, which can be returned
 * until the end of day 14, except in AT-7, whose laptop can be returned until the end of day 30
 * (CH-1).
 */
class MainWorkflowTest {

    private static final String DELIVERY_DAY = "2027-03-01T10:00:00+03:00";
    private static final String DAY_4 = "2027-03-05T12:00:00+03:00";

    private static RunningApp app;
    private static String staff;

    private String customer;

    @BeforeAll
    static void startTheApp() throws Exception {
        app = new RunningApp();
        staff = app.signInNew(Role.STAFF);
    }

    @AfterAll
    static void stopTheApp() {
        if (app != null) {
            app.close();
        }
    }

    @BeforeEach
    void newCustomerOnTheDeliveryDay() throws Exception {
        app.timeIs(DELIVERY_DAY);
        customer = app.signInNew(Role.CUSTOMER);
    }

    @Test
    @DisplayName("AT-1: an item is ordered, delivered, returned, approved and restocked once, and the customer follows every step")
    void goodItemGoesBackInStock() throws Exception {
        long product = app.database().newProduct(3);

        Answer placed = order(customer, line(product, 1));
        assertEquals(201, placed.status());
        assertEquals("PAID", placed.field("status"));
        assertEquals(2, stockOf(product));

        deliver(placed);
        Answer orders = app.get("/orders", customer);
        assertEquals(1, orders.list().size());
        assertEquals("DELIVERED", onlyOne(orders).get("status").getAsString());
        // SR-14. RETURN-06 moves the field from the order to its line, so only its value is checked.
        assertTrue(orders.body().contains("\"lastReturnDay\":\"2027-03-15\""), orders.body());

        app.timeIs(DAY_4);
        Answer requested = requestReturn(onlyLineOf(orders));
        assertEquals(201, requested.status());
        assertEquals("REQUESTED", requested.field("status"));
        long id = idOf(requested);
        assertTrue(isWaiting(id), "staff should see the return waiting for a decision");

        assertEquals(200, app.post("/returns/" + id + "/approve", staff, null).status());
        assertFalse(isWaiting(id), "a decided return no longer waits");
        assertEquals("APPROVED", myReturn().get("status").getAsString());
        assertTrue(myReturn().has("nextStep"), "the customer should see what to do next");
        assertEquals(2, stockOf(product), "approving alone doesn't change the stock");

        assertEquals(200, record(id, "GOOD").status());
        assertEquals(3, stockOf(product));
        assertEquals(409, record(id, "GOOD").status());
        assertEquals(3, stockOf(product), "a return never adds stock twice");
        assertEquals(List.of("REQUESTED", "APPROVED", "RESTOCKED"), historyOf(myReturn()));
    }

    @Test
    @DisplayName("AT-2: a rejected return shows the customer the reason, can't be requested again and leaves the stock")
    void rejectedReturnIsFinal() throws Exception {
        long product = app.database().newProduct(3);
        Answer placed = order(customer, line(product, 1));
        deliver(placed);
        app.timeIs(DAY_4);
        long line = onlyLineOf(app.get("/orders", customer));
        long id = idOf(requestReturn(line));

        assertEquals(400, app.post("/returns/" + id + "/reject", staff, Map.of()).status());
        assertEquals("REQUESTED", myReturn().get("status").getAsString(), "a rejection needs a reason");

        assertEquals(200, app.post("/returns/" + id + "/reject", staff,
                Map.of("reason", "Requested by mistake")).status());
        assertEquals("REJECTED", myReturn().get("status").getAsString());
        assertEquals("Requested by mistake", myReturn().get("reason").getAsString());

        Answer again = requestReturn(line);
        assertEquals(409, again.status());
        assertEquals("This item already has a return request", again.field("error"));
        assertEquals(409, app.post("/returns/" + id + "/approve", staff, null).status());
        assertEquals(409, record(id, "GOOD").status());
        assertEquals(List.of("REQUESTED", "REJECTED"), historyOf(myReturn()));
        assertEquals(2, stockOf(product));
    }

    @Test
    @DisplayName("AT-3: a returned item that is damaged closes the return, and it never goes back in stock")
    void damagedItemIsNotRestocked() throws Exception {
        long product = app.database().newProduct(3);
        Answer placed = order(customer, line(product, 1));
        deliver(placed);
        app.timeIs(DAY_4);
        long id = idOf(requestReturn(onlyLineOf(app.get("/orders", customer))));
        app.post("/returns/" + id + "/approve", staff, null);

        assertEquals(200, record(id, "DAMAGED").status());

        assertEquals("CLOSED", myReturn().get("status").getAsString());
        assertEquals("The item was damaged or incomplete", myReturn().get("reason").getAsString());
        assertEquals(2, stockOf(product));
        assertEquals(409, record(id, "GOOD").status());
        assertEquals(2, stockOf(product), "a closed return can't be restocked later");
    }

    @Test
    @DisplayName("AT-4 (SC-3): a return is accepted until the last second of day 14 and refused from midnight on")
    void returnWindowEndsAfterDay14() throws Exception {
        long product = app.database().newProduct(3);
        deliver(order(customer, line(product, 1)));
        String late = customer;
        long lateLine = onlyLineOf(app.get("/orders", late));
        customer = app.signInNew(Role.CUSTOMER);
        deliver(order(customer, line(product, 1)));
        long lineInTime = onlyLineOf(app.get("/orders", customer));

        app.timeIs("2027-03-15T23:59:59+03:00");
        assertEquals(201, requestReturn(lineInTime).status());

        app.timeIs("2027-03-16T00:00:00+03:00");
        customer = late;
        Answer refused = requestReturn(lateLine);
        assertEquals(409, refused.status());
        assertEquals("The return window ended on 2027-03-15", refused.field("error"));
        assertEquals(0, app.get("/returns", customer).list().size());
        assertEquals("DELIVERED", onlyOne(app.get("/orders", customer)).get("status").getAsString());
        assertEquals(1, stockOf(product));
    }

    @Test
    @DisplayName("AT-7 (CH-1): in an order with a laptop and a cable, each line has its own last day; on day 20 the laptop can be returned and the cable can't")
    void laptopCanBeReturnedUntilDay30() throws Exception {
        long laptop = app.database().newProduct(3, "Laptops");
        long cable = app.database().newProduct(3);
        deliver(order(customer, line(laptop, 1), line(cable, 1)));

        JsonObject order = onlyOne(app.get("/orders", customer));
        assertEquals("2027-03-31", lastReturnDayOf(order, laptop));
        assertEquals("2027-03-15", lastReturnDayOf(order, cable));
        assertFalse(order.has("lastReturnDay"), "the last return day belongs to the line, not the order");

        app.timeIs("2027-03-20T12:00:00+03:00");
        assertEquals(201, requestReturn(lineOf(order, laptop)).status());
        Answer refused = requestReturn(lineOf(order, cable));
        assertEquals(409, refused.status());
        assertEquals("The return window ended on 2027-03-15", refused.field("error"));
        assertEquals(1, app.get("/returns", customer).list().size());
    }

    @Test
    @DisplayName("AT-5 (SC-2): an order with one short product is refused whole, and works without that product")
    void shortProductRefusesTheWholeOrder() throws Exception {
        long keyboard = app.database().newProduct(8);
        long mouse = app.database().newProduct(0);

        Answer refused = order(customer, line(keyboard, 2), line(mouse, 1));
        assertEquals(409, refused.status());
        // CR-12: the refusal names the mouse and how many are left, not only its id.
        assertEquals(JsonParser.parseString("[{\"productId\":" + mouse + ",\"name\":\""
                + inCatalogue(mouse).get("name").getAsString() + "\",\"availableStock\":0}]"),
                refused.json().getAsJsonObject().get("shortProducts"));
        assertEquals(8, stockOf(keyboard));
        assertEquals(0, app.get("/orders", customer).list().size());

        assertEquals(201, order(customer, line(keyboard, 2)).status());
        assertEquals(6, stockOf(keyboard));
        assertEquals(1, app.get("/orders", customer).list().size());
    }

    @Test
    @DisplayName("AT-6 (SC-1): two customers order the last item at once: one gets it, the other is told it is short")
    void lastItemIsSoldOnce() throws Exception {
        long monitor = app.database().newProduct(1);
        String otherCustomer = app.signInNew(Role.CUSTOMER);
        List<Callable<Answer>> bothOrders = List.of(
                () -> order(customer, line(monitor, 1)),
                () -> order(otherCustomer, line(monitor, 1)));

        List<Answer> answers = AtOnce.run(bothOrders);

        assertEquals(List.of(201, 409), answers.stream().map(Answer::status).sorted().toList());
        assertEquals(1, app.get("/orders", customer).list().size() + app.get("/orders", otherCustomer).list().size());
        assertEquals(0, stockOf(monitor));
        assertTrue(inCatalogue(monitor).get("outOfStock").getAsBoolean());
    }

    // What the customer and the staff do

    private static Answer order(String token, Map<String, Object> line, Map<String, Object> otherLine)
            throws Exception {
        return app.post("/orders", token, Map.of("lines", List.of(line, otherLine)));
    }

    private static Answer order(String token, Map<String, Object> line) throws Exception {
        return app.post("/orders", token, Map.of("lines", List.of(line)));
    }

    private static Map<String, Object> line(long product, int quantity) {
        return Map.of("productId", product, "quantity", quantity);
    }

    private static void deliver(Answer placedOrder) throws Exception {
        String order = "/orders/" + idOf(placedOrder);
        assertEquals(200, app.post(order + "/ship", staff, null).status());
        assertEquals(200, app.post(order + "/deliver", staff, null).status());
    }

    private Answer requestReturn(long orderLine) throws Exception {
        return app.post("/returns", customer, Map.of("orderLineId", orderLine));
    }

    private static Answer record(long id, String outcome) throws Exception {
        return app.post("/returns/" + id + "/record", staff, Map.of("outcome", outcome));
    }

    // What they see

    private static JsonObject inCatalogue(long product) throws Exception {
        return objects(app.get("/products", null))
                .filter(item -> item.get("id").getAsLong() == product)
                .findFirst().orElseThrow();
    }

    private static int stockOf(long product) throws Exception {
        return inCatalogue(product).get("availableStock").getAsInt();
    }

    private static boolean isWaiting(long id) throws Exception {
        return objects(app.get("/returns/waiting", staff)).anyMatch(item -> item.get("id").getAsLong() == id);
    }

    /** The customer's only return, as their list shows it now. */
    private JsonObject myReturn() throws Exception {
        return onlyOne(app.get("/returns", customer));
    }

    private static List<String> historyOf(JsonObject oneReturn) {
        return StreamSupport.stream(oneReturn.getAsJsonArray("changes").spliterator(), false)
                .map(change -> change.getAsJsonObject().get("status").getAsString())
                .toList();
    }

    /** RETURN-06: the line of this product in an order. */
    private static JsonObject lineOfProduct(JsonObject order, long product) {
        return StreamSupport.stream(order.getAsJsonArray("lines").spliterator(), false)
                .map(JsonElement::getAsJsonObject)
                .filter(line -> line.get("productId").getAsLong() == product)
                .findFirst().orElseThrow();
    }

    private static long lineOf(JsonObject order, long product) {
        return lineOfProduct(order, product).get("id").getAsLong();
    }

    /** The last return day on the line of this product, or null when it has none. */
    private static String lastReturnDayOf(JsonObject order, long product) {
        JsonObject line = lineOfProduct(order, product);
        return line.has("lastReturnDay") ? line.get("lastReturnDay").getAsString() : null;
    }

    private static long onlyLineOf(Answer orders) {
        return onlyOne(orders).getAsJsonArray("lines").get(0).getAsJsonObject().get("id").getAsLong();
    }

    private static JsonObject onlyOne(Answer list) {
        assertEquals(1, list.list().size(), list.body());
        return list.list().get(0).getAsJsonObject();
    }

    private static long idOf(Answer answer) {
        return answer.json().getAsJsonObject().get("id").getAsLong();
    }

    private static Stream<JsonObject> objects(Answer list) {
        return StreamSupport.stream(list.list().spliterator(), false).map(JsonElement::getAsJsonObject);
    }
}
