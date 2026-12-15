package com.arditcana.ledger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// What: MockMvc sends fake HTTP requests straight to the controller, without starting a real server.
// Why here: checks the API contract (status codes and JSON), which plain service tests can't see.
// Job link: other teams' services rely on these status codes; a test catches a change before it breaks them.
class PurchaseControllerTest {

    private static final String DE_APP = "{\"productType\":\"APP\",\"country\":\"DE\",\"price\":9.99}";

    // What: POST a JSON body to /purchases on a server whose clock says it's the given day.
    // standaloneSetup = build just this controller by hand, with the real rules from TaxConfig and an empty store.
    private ResultActions postPurchaseOn(LocalDate day, String json) throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new PurchaseController(new PurchaseService(
                new TaxConfig().taxCalculator(), new InMemoryPurchaseRepository(),
                PurchaseServiceTest.fixedClockOn(day)))).build();
        return mockMvc.perform(post("/purchases").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void lastDayOfOldRuleReturns201With19PercentTax() throws Exception {
        postPurchaseOn(LocalDate.of(2027, 6, 30), DE_APP)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2027-06-30"))
                .andExpect(jsonPath("$.tax").value(1.90));
    }

    @Test
    void firstDayOfNewRuleReturns201With21PercentTax() throws Exception {
        postPurchaseOn(LocalDate.of(2027, 7, 1), DE_APP)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2027-07-01"))
                .andExpect(jsonPath("$.tax").value(2.10));
    }

    // Why here: no US rule exists, which is the client's problem (400), not a server crash (500)
    @Test
    void purchaseWithNoTaxRuleReturns400() throws Exception {
        postPurchaseOn(LocalDate.of(2027, 7, 1), "{\"productType\":\"APP\",\"country\":\"US\",\"price\":9.99}")
                .andExpect(status().isBadRequest());
    }

    // Why here: the error must name the missing field, so the client knows what to fix
    @Test
    void missingPriceReturns400NamingTheField() throws Exception {
        postPurchaseOn(LocalDate.of(2027, 7, 1), "{\"productType\":\"APP\",\"country\":\"DE\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Missing field: price"));
    }
}
