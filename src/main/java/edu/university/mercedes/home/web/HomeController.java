package edu.university.mercedes.home.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/index.html"})
    public String home(Model model) {
        model.addAttribute("pageTitle", "Mercedes-Benz — The Art of Arrival");
        return "home";
    }
}
