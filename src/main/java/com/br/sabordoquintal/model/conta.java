
package com.br.sabordoquintal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "contas")
public class conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column
    private String telefone;

    // Foto do perfil armazenada no MySQL
    @Lob
    @Column(name = "foto_perfil", columnDefinition = "LONGBLOB")
    private byte[] fotoPerfil;

    // Tipo da imagem
    @Column(name = "tipo_foto_perfil")
    private String tipoFotoPerfil;

    // Tipo de acesso: CLIENTE ou ADMIN
    @Column(nullable = false)
    private String tipo = "CLIENTE";

    public conta() {
    }

    public conta(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.tipo = "CLIENTE";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public byte[] getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(byte[] fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public String getTipoFotoPerfil() {
        return tipoFotoPerfil;
    }

    public void setTipoFotoPerfil(String tipoFotoPerfil) {
        this.tipoFotoPerfil = tipoFotoPerfil;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
