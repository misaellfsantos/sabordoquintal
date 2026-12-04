
package com.br.sabordoquintal.service;

import com.br.sabordoquintal.model.reserva;
import com.br.sabordoquintal.repository.ReservaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ReservaService {

    private final ReservaRepository repository;

    public ReservaService(ReservaRepository repository) {
        this.repository = repository;
    }

    // ================= LISTAR RESERVAS =================

    public List<reserva> listar() {
        return repository.findAll();
    }

    // ================= SALVAR RESERVA =================

    public reserva salvar(reserva reserva) {
        return repository.save(reserva);
    }

    // ================= ATUALIZAR STATUS =================

    public reserva atualizarStatus(Long id, String status) {

        Set<String> statusPermitidos = Set.of(
                "PENDENTE",
                "CONFIRMADA",
                "CONCLUIDA",
                "CANCELADA"
        );

        if (status == null || !statusPermitidos.contains(status)) {
            throw new IllegalArgumentException("Status inválido.");
        }

        reserva reservaEncontrada = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reserva não encontrada."));

        reservaEncontrada.setStatus(status);

        return repository.save(reservaEncontrada);
    }

    // ================= EXCLUIR RESERVA =================

    public void excluir(Long id) {
        repository.deleteById(id);
    }

    // ================= BUSCAR RESERVAS DO CLIENTE =================

    public List<reserva> buscarPorTelefone(String telefone) {

        if (telefone == null || telefone.isBlank()) {
            return List.of();
        }

        String telefoneLimpo = telefone.replaceAll("\\D", "");

        return repository.findAll()
                .stream()
                .filter(r -> r.getTelefone() != null)
                .filter(r -> r.getTelefone()
                        .replaceAll("\\D", "")
                        .equals(telefoneLimpo))
                .toList();
    }
}
