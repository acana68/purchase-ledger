package com.arditcana.ledger;

import java.math.BigDecimal;

// What: a record, a short immutable data class. Java writes the constructor and getters for us.
// Why here: describes the JSON a client sends to POST /purchases. The client sends no id, tax or total, because we work those out.
// No date either: the server sets it, because the date picks the tax rate. A client that chose the date could backdate
// a purchase to pay an older, lower rate.
// Job link: request objects (DTOs) define the API contract that other teams' services rely on.
public record PurchaseRequest(ProductType productType, Country country, BigDecimal price) {
}
