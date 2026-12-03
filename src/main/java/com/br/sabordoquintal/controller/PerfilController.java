
package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.model.conta;
import com.br.sabordoquintal.repository.ContaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final ContaRepository repository;

    public PerfilController(ContaRepository repository) {
        this.repository = repository;
    }

    // ==============================
    // SALVAR FOTO
    // ==============================

    @PostMapping("/foto")
    public ResponseEntity<?> salvarFoto(
            @RequestParam("email") String email,
            @RequestParam("foto") MultipartFile foto) {

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensagem", "E-mail não informado.")
            );
        }

        if (foto == null || foto.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensagem", "Selecione uma imagem.")
            );
        }

        if (foto.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensagem", "A imagem deve ter no máximo 5 MB.")
            );
        }

        String tipo = foto.getContentType();

        if (tipo == null ||
                !(tipo.equals("image/jpeg") ||
                        tipo.equals("image/png") ||
                        tipo.equals("image/webp") ||
                        tipo.equals("image/gif"))) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensagem", "Formato de imagem não permitido.")
            );
        }

        try {

            conta usuario = repository.findByEmail(
                    email.trim().toLowerCase()
            ).orElse(null);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        Map.of("mensagem", "Conta não encontrada.")
                );
            }

            usuario.setFotoPerfil(foto.getBytes());
            usuario.setTipoFotoPerfil(tipo);

            repository.save(usuario);

            return ResponseEntity.ok(
                    Map.of("mensagem", "Foto salva com sucesso!")
            );

        } catch (IOException erro) {

            return ResponseEntity.internalServerError().body(
                    Map.of("mensagem", "Erro ao salvar a foto.")
            );
        }
    }

    // ==============================
    // BUSCAR FOTO
    // ==============================

    @GetMapping("/foto")
    public ResponseEntity<?> buscarFoto(
            @RequestParam("email") String email) {

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        conta usuario = repository.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] foto = usuario.getFotoPerfil();

        if (foto == null || foto.length == 0) {
            return ResponseEntity.notFound().build();
        }

        String tipo = usuario.getTipoFotoPerfil();

        MediaType mediaType = MediaType.IMAGE_JPEG;

        if (tipo != null) {
            try {
                mediaType = MediaType.parseMediaType(tipo);
            } catch (Exception erro) {
                mediaType = MediaType.IMAGE_JPEG;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(foto);
    }
}
