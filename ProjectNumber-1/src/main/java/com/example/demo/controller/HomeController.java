package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    // Welcome page alternative route
	 @GetMapping("/")
	    public String welcomePage() {
	        return "welcome";
	    }
	  
    @GetMapping("/welcome")
    public String welcomePage1() {
        return "welcome";
    }
  
}


