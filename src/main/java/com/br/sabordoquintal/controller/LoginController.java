
package com.br.sabordoquintal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // Login dos clientes
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Login dos administradores
    @GetMapping("/admin/login")
    public String loginAdmin() {
        return "admin/login";
    }
}
