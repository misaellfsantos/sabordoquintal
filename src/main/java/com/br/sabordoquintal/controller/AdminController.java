package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.repository.ProdutoRepository;
import com.br.sabordoquintal.repository.PedidoRepository;
import com.br.sabordoquintal.repository.ReservaRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.text.NumberFormat;
import java.util.Locale;

@Controller
public class AdminController {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;
    private final ReservaRepository reservaRepository;

    public AdminController(
            ProdutoRepository produtoRepository,
            PedidoRepository pedidoRepository,
            ReservaRepository reservaRepository) {

        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/admin")
    public String admin(Model model) {

        // Quantidade de produtos cadastrados
        long totalProdutos = produtoRepository.count();

        // Quantidade total de pedidos
        long totalPedidos = pedidoRepository.count();

        // Quantidade total de reservas
        long totalReservas = reservaRepository.count();

        // Calcular vendas do dia
        LocalDate hoje = LocalDate.now();

        LocalDateTime inicio = hoje.atStartOfDay();
        LocalDateTime fim = hoje.plusDays(1).atStartOfDay();

        BigDecimal vendas = pedidoRepository.calcularVendasDoDia(
                inicio,
                fim
        );

        if (vendas == null) {
            vendas = BigDecimal.ZERO;
        }

        // Formatar valor em reais
        NumberFormat formato = NumberFormat.getNumberInstance(
                new Locale("pt", "BR")
        );

        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        String vendasDia = formato.format(vendas);

        // Enviar informações para o HTML
        model.addAttribute("totalProdutos", totalProdutos);
        model.addAttribute("totalPedidos", totalPedidos);
        model.addAttribute("totalReservas", totalReservas);
        model.addAttribute("vendasDia", vendasDia);

        return "admin";
    }
}