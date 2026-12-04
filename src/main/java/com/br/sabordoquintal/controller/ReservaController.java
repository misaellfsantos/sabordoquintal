
package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.model.reserva;
import com.br.sabordoquintal.service.ReservaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // ================= ABRIR PÁGINA DE RESERVAS =================

    @GetMapping("/reservas")
    public String reservas(Model model) {

        model.addAttribute("reserva", new reserva());

        return "reserva";
    }

    // ================= SALVAR RESERVA =================

    @PostMapping("/reservas/salvar")
    public String salvar(@ModelAttribute("reserva") reserva novaReserva) {

        if (novaReserva.getStatus() == null ||
                novaReserva.getStatus().isBlank()) {

            novaReserva.setStatus("PENDENTE");
        }

        reservaService.salvar(novaReserva);

        return "redirect:/reservas?sucesso";
    }

    // ================= BUSCAR RESERVAS DO CLIENTE =================

    @GetMapping("/api/reservas/minhas")
    @ResponseBody
    public List<reserva> minhasReservas(
            @RequestParam(required = false) String telefone) {

        if (telefone == null || telefone.isBlank()) {
            return List.of();
        }

        String telefoneLimpo = telefone.replaceAll("\\D", "");

        if (telefoneLimpo.isBlank()) {
            return List.of();
        }

        return reservaService.buscarPorTelefone(telefoneLimpo);
    }

    // ================= LISTAR RESERVAS NO ADMIN =================

    @GetMapping("/admin/reservas")
    public String listarReservas(Model model) {

        LocalDate hoje = LocalDate.now();

        List<reserva> reservas = reservaService.listar()
                .stream()
                .filter(r -> r.getDataReserva() != null
                        && !r.getDataReserva().isBefore(hoje))
                .collect(Collectors.toList());

        model.addAttribute("reservas", reservas);

        return "admin/reservas";
    }

    // ================= ATUALIZAR STATUS DA RESERVA =================

    @PostMapping("/admin/reservas/atualizar-status/{id}")
    public String atualizarStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Set<String> statusPermitidos = Set.of(
                "PENDENTE",
                "CONFIRMADA",
                "CONCLUIDA",
                "CANCELADA"
        );

        if (status == null ||
                !statusPermitidos.contains(status.trim().toUpperCase())) {

            return "redirect:/admin/reservas?erro";
        }

        try {

            reservaService.atualizarStatus(
                    id,
                    status.trim().toUpperCase()
            );

            return "redirect:/admin/reservas?sucesso";

        } catch (IllegalArgumentException e) {

            return "redirect:/admin/reservas?erro";
        }
    }

    // ================= EXCLUIR RESERVA =================

    @PostMapping("/admin/reservas/excluir/{id}")
    public String excluir(@PathVariable Long id) {

        reservaService.excluir(id);

        return "redirect:/admin/reservas";
    }

}
