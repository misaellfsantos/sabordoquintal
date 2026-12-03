
package com.br.sabordoquintal.repository;

import com.br.sabordoquintal.model.clientes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientesRepository extends JpaRepository<clientes, Long> {

    // Buscar cliente pelo e-mail
    Optional<clientes> findByEmail(String email);

    // Listar somente clientes ativos
    List<clientes> findByAtivoTrue();

}
