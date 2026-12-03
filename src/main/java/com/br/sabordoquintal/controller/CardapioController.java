package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.service.ProdutoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CardapioController {

    private final ProdutoService produtoService;

    public CardapioController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/cardapio")
    public String abrirCardapio(Model model) {

        model.addAttribute("produtos", produtoService.listar());

        return "cardapio";
    }
}