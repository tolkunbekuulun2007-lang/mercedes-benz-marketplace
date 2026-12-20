package edu.university.mercedes.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Retires the old Buy/Rent pages while sending old bookmarks to the active Car Sharing page. */
@Controller
public class LegacyPageRedirectController {

    @GetMapping("/rentals.html")
    public String redirectRetiredInventoryPages() {
        return "redirect:/car-sharing.html";
    }
}
