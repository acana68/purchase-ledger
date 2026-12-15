package com.arditcana.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// What: the starting point of the web app.
// Why here: @SpringBootApplication turns on auto-setup and scans this package (and below) for Spring classes.
// Job link: every Spring Boot service at a big company starts from a class like this one.
@SpringBootApplication
public class PurchaseLedgerApplication {

    // What: starts Spring, which starts the embedded web server.
    public static void main(String[] args) {
        SpringApplication.run(PurchaseLedgerApplication.class, args);
    }
}