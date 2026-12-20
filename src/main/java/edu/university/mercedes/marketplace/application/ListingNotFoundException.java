package edu.university.mercedes.marketplace.application;

import java.util.UUID;

public class ListingNotFoundException extends RuntimeException {
    public ListingNotFoundException(UUID id) { super("Listing was not found: " + id); }
}
