
package com.br.sabordoquintal.service;

import com.br.sabordoquintal.model.clientes;
import com.br.sabordoquintal.repository.ClientesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientesService {

    private final ClientesRepository repository;

    public ClientesService(ClientesRepository repository) {
        this.repository = repository;
    }

    // Listar somente clientes ativos
    public List<clientes> listar() {
        return repository.findByAtivoTrue();
    }

    // Buscar cliente pelo ID
    public Optional<clientes> buscarPorId(Long id) {
        return repository.findById(id);
    }

    // Salvar cliente
    public clientes salvar(clientes cliente) {
        return repository.save(cliente);
    }

    // Inativar cliente sem apagar seus pedidos
    @Transactional
    public void excluir(Long id) {

        clientes cliente = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cliente não encontrado: " + id));

        cliente.setAtivo(false);

        repository.save(cliente);
    }

    // Reativar cliente
    @Transactional
    public void reativar(Long id) {

        clientes cliente = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cliente não encontrado: " + id));

        cliente.setAtivo(true);

        repository.save(cliente);
    }
}
