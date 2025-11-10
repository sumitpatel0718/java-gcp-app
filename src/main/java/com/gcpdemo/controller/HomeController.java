package com.gcpdemo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/")
public class HomeController {

    @GetMapping
    public String home(Model model) {
        model.addAttribute("title", "Welcome to GCP Java App");
        model.addAttribute("message", "Your simple Java web application is running!");
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "About");
        return "about";
    }

    @PostMapping("/api/submit")
    @ResponseBody
    public String submitForm(@RequestParam String name) {
        return "Hello, " + name + "! Thanks for using our app!";
    }
}
