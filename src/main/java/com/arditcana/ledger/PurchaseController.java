package com.arditcana.ledger;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// What: handles every /purchases request.
// Why here: the controller only deals with HTTP. All the business logic stays in PurchaseService.
// Job link: controller -> service -> repository is the standard layering in Spring services.
@RestController
@RequestMapping("/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    // What: POST /purchases. @RequestBody turns the incoming JSON into a PurchaseRequest.
    // Why here: 201 Created is the correct HTTP status when something new is made.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Purchase createPurchase(@RequestBody PurchaseRequest request) {
        return purchaseService.recordPurchase(request.productType(), request.country(), request.price());
    }

    // What: GET /purchases/{id}. @PathVariable takes the id out of the URL.
    // Why here: returns 200 with the purchase, or 404 Not Found if the id doesn't exist (that's what Optional was for).
    @GetMapping("/{id}")
    public ResponseEntity<Purchase> getPurchase(@PathVariable("id") String id) {
        return purchaseService.findPurchase(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // What: GET /purchases?country=DE. @RequestParam reads ?country= from the URL.
    // Job link: per-country lists are what tax reporting needs.
    @GetMapping
    public List<Purchase> getPurchasesByCountry(@RequestParam("country") Country country) {
        return purchaseService.findPurchasesByCountry(country);
    }

    // What: turns our validation errors into 400 Bad Request, with the reason in a ProblemDetail (Spring's standard JSON error body).
    // Why here: Purchase and TaxCalculator throw IllegalArgumentException (bad price, no tax rule) or NullPointerException
    // (missing field). Without this, Spring answers 500, which tells the client the server broke when it was really their input.
    // Job link: 4xx = the client's mistake, 5xx = ours. Error alerts watch 5xx, so client typos must not show up there.
    @ExceptionHandler({IllegalArgumentException.class, NullPointerException.class})
    public ProblemDetail badRequest(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
