
package com.br.sabordoquintal.config;

import com.br.sabordoquintal.model.conta;
import com.br.sabordoquintal.repository.ContaRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final ContaRepository contaRepository;

    public AdminAuthInterceptor(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Busca uma sessão existente, sem criar uma nova
        HttpSession session = request.getSession(false);

        // Verifica se existe uma sessão administrativa
        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/admin/login"
            );
            return false;
        }

        // Recupera o ID do administrador
        Object adminIdObjeto = session.getAttribute("adminId");

        // Verifica se o ID existe e é numérico
        if (!(adminIdObjeto instanceof Number)) {

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath() + "/admin/login"
            );

            return false;
        }

        Long adminId = ((Number) adminIdObjeto).longValue();

        // Consulta novamente a conta no banco de dados
        conta administrador = contaRepository.findById(adminId)
                .orElse(null);

        // Confirma se a conta existe e possui autorização ADMIN
        if (administrador == null ||
                !"ADMIN".equalsIgnoreCase(administrador.getTipo())) {

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath() + "/admin/login"
            );

            return false;
        }

        // Administrador autorizado
        return true;
    }
}
