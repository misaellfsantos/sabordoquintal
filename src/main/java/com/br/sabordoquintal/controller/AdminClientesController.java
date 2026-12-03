
package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.service.ClientesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/clientes")
public class AdminClientesController {

    private final ClientesService clientesService;

    public AdminClientesController(ClientesService clientesService) {
        this.clientesService = clientesService;
    }

    // Listar somente clientes ativos
    @GetMapping
    public String listarClientes(Model model) {

        model.addAttribute("clientes", clientesService.listar());

        return "admin/clientes";
    }

    // Inativar cliente sem excluir seus pedidos
    @PostMapping("/excluir/{id}")
    public String excluirCliente(@PathVariable Long id) {

        try {
            clientesService.excluir(id);

        } catch (IllegalArgumentException e) {
            System.err.println("Erro ao inativar cliente: " + e.getMessage());
        }

        return "redirect:/admin/clientes";
    }

    // Reativar cliente
    @PostMapping("/reativar/{id}")
    public String reativarCliente(@PathVariable Long id) {

        try {
            clientesService.reativar(id);

        } catch (IllegalArgumentException e) {
            System.err.println("Erro ao reativar cliente: " + e.getMessage());
        }

        return "redirect:/admin/clientes";
    }
}
