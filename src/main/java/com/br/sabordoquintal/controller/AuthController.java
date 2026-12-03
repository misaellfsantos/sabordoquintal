package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.model.conta;
import com.br.sabordoquintal.repository.ContaRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final ContaRepository contaRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // ================= LOGIN ADMINISTRATIVO =================

    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, Object>> loginAdmin(
            @RequestBody Map<String, String> dados,
            HttpServletRequest request,
            HttpSession session) {

        String email = dados.get("email");
        String senha = dados.get("senha");

        Map<String, Object> resposta = new HashMap<>();

        if (email == null || senha == null ||
                email.isBlank() || senha.isBlank()) {

            resposta.put("mensagem", "Informe o e-mail e a senha.");

            return ResponseEntity.badRequest().body(resposta);
        }

        // Busca a conta pelo e-mail
        conta administrador = contaRepository
                .findByEmail(email.trim().toLowerCase())
                .orElse(null);

        // Verifica se a conta existe e se é ADMIN
        if (administrador == null ||
                !"ADMIN".equalsIgnoreCase(administrador.getTipo())) {

            resposta.put(
                    "mensagem",
                    "Acesso permitido somente para administradores."
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(resposta);
        }

        // Verifica a senha criptografada com BCrypt
        if (administrador.getSenha() == null ||
                !passwordEncoder.matches(senha, administrador.getSenha())) {

            resposta.put("mensagem", "E-mail ou senha incorretos.");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(resposta);
        }

        // Encerra qualquer sessão anterior
        if (session != null) {
            session.invalidate();
        }

        // Cria uma nova sessão administrativa
        HttpSession novaSessao = request.getSession(true);

        // Salva os dados do administrador na sessão
        novaSessao.setAttribute("adminId", administrador.getId());
        novaSessao.setAttribute("adminNome", administrador.getNome());
        novaSessao.setAttribute("adminEmail", administrador.getEmail());

        resposta.put(
                "mensagem",
                "Login administrativo realizado com sucesso."
        );

        return ResponseEntity.ok(resposta);
    }

    // ================= LOGOUT ADMINISTRATIVO =================

    @PostMapping("/admin/logout")
    public ResponseEntity<Map<String, Object>> logoutAdmin(
            HttpSession session) {

        if (session != null) {
            session.invalidate();
        }

        Map<String, Object> resposta = new HashMap<>();

        resposta.put("mensagem", "Sessão encerrada.");

        return ResponseEntity.ok(resposta);
    }
}