package edu.university.mercedes.rentals.web;

import java.time.LocalDate;

public record UnavailablePeriod(LocalDate startDate, LocalDate endDate) { }
