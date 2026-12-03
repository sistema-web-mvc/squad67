package com.squad67.sistema_web_mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/itens")
public class ItemController {

	@GetMapping
	public String redirecionarParaAvisos() {
		return "redirect:/avisos";
	}

}