package com.laitusneo.eschool.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class Test {
	
	
	@GetMapping("/test")
	public String hello() {
		return "Hello World";
	}

}
