package vn.edu.qnu.flowerpos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "redirect:/catalog";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
