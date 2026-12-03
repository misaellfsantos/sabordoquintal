
package com.br.sabordoquintal.controller;

import com.br.sabordoquintal.model.pedido;
import com.br.sabordoquintal.model.itemPedido;
import com.br.sabordoquintal.model.clientes;
import com.br.sabordoquintal.model.Produto;

import com.br.sabordoquintal.repository.ClientesRepository;

import com.br.sabordoquintal.service.PedidoService;
import com.br.sabordoquintal.service.ProdutoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClientesRepository clientesRepository;
    private final ProdutoService produtoService;

    public PedidoController(
            PedidoService pedidoService,
            ClientesRepository clientesRepository,
            ProdutoService produtoService) {

        this.pedidoService = pedidoService;
        this.clientesRepository = clientesRepository;
        this.produtoService = produtoService;
    }

    // ==========================================
    // ABRIR PÁGINA DE PEDIDOS
    // ==========================================

    @GetMapping("/pedido")
    public String abrirPedido(Model model) {

        model.addAttribute("produtos", produtoService.listar());

        return "pedido";
    }

    // ==========================================
    // RECEBER E SALVAR PEDIDO DO CLIENTE
    // ==========================================

    @PostMapping("/api/pedidos")
    @ResponseBody
    public Map<String, Object> salvarPedido(
            @RequestBody PedidoRequest dados) {

        if (dados == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dados do pedido não informados."
            );
        }

        if (dados.email == null || dados.email.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "E-mail do cliente não informado."
            );
        }

        if ((dados.pratos == null || dados.pratos.isEmpty()) &&
                (dados.bebidas == null || dados.bebidas.isEmpty())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O pedido não possui itens."
            );
        }

        // LOCALIZAR OU CADASTRAR CLIENTE

        String email = dados.email.trim();

        clientes cliente = clientesRepository
                .findByEmail(email)
                .orElseGet(() -> clientesRepository.save(
                        new clientes(
                                dados.nome != null && !dados.nome.isBlank()
                                        ? dados.nome.trim()
                                        : "Cliente",
                                email,
                                dados.telefone
                        )
                ));

        // ATUALIZAR DADOS DO CLIENTE

        if (dados.nome != null && !dados.nome.isBlank()) {
            cliente.setNome(dados.nome.trim());
        }

        if (dados.telefone != null) {
            cliente.setTelefone(dados.telefone.trim());
        }

        cliente = clientesRepository.save(cliente);

        // CRIAR PEDIDO

        pedido novoPedido = new pedido(
                cliente,
                BigDecimal.ZERO,
                "Recebido"
        );

        BigDecimal total = BigDecimal.ZERO;

        // ADICIONAR PRATOS

        total = adicionarItens(
                dados.pratos,
                "PRATO",
                novoPedido,
                total
        );

        // ADICIONAR BEBIDAS

        total = adicionarItens(
                dados.bebidas,
                "BEBIDA",
                novoPedido,
                total
        );

        // DEFINIR TOTAL

        novoPedido.setTotal(total);

        // SALVAR PEDIDO

        pedido pedidoSalvo = pedidoService.salvar(novoPedido);

        return Map.of(
                "mensagem", "Pedido salvo com sucesso!",
                "id", pedidoSalvo.getId(),
                "total", total
        );
    }

    // ==========================================
    // ADICIONAR ITENS AO PEDIDO
    // ==========================================

    private BigDecimal adicionarItens(
            List<ItemRequest> itens,
            String categoriaEsperada,
            pedido novoPedido,
            BigDecimal total) {

        if (itens == null) {
            return total;
        }

        for (ItemRequest dadosItem : itens) {

            // VALIDAR ITEM

            if (dadosItem == null ||
                    dadosItem.idProduto == null ||
                    dadosItem.quantidade == null ||
                    dadosItem.quantidade < 1 ||
                    dadosItem.quantidade > 20) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Dados inválidos em um dos itens do pedido."
                );
            }

            // BUSCAR PRODUTO NO BANCO

            Produto produto = produtoService
                    .buscarPorId(dadosItem.idProduto)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Produto não encontrado."
                    ));

            // CONFERIR CATEGORIA

            if (produto.getCategoria() == null ||
                    !produto.getCategoria().trim()
                            .equalsIgnoreCase(categoriaEsperada)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Categoria inválida para o produto selecionado."
                );
            }

            // CONFERIR PREÇO

            BigDecimal preco = produto.getPreco();

            if (preco == null ||
                    preco.compareTo(BigDecimal.ZERO) < 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Preço inválido para o produto."
                );
            }

            // CRIAR ITEM

            itemPedido item = new itemPedido();

            item.setProduto(produto);
            item.setNomeProduto(produto.getNome());
            item.setQuantidade(dadosItem.quantidade);
            item.setPrecoUnitario(preco);

            // OBSERVAÇÕES

            if (dadosItem.observacao != null) {

                String observacao = dadosItem.observacao.trim();

                if (observacao.length() > 150) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "A observação não pode ultrapassar 150 caracteres."
                    );
                }

                item.setObservacao(observacao);
            }

            // SABOR

            item.setSabor(dadosItem.sabor);

            // ADICIONAR ITEM AO PEDIDO

            novoPedido.adicionarItem(item);

            // CALCULAR SUBTOTAL

            total = total.add(item.getSubtotal());
        }

        return total;
    }

    // ==========================================
    // BUSCAR PEDIDOS DO CLIENTE
    // ==========================================

    @GetMapping("/api/pedidos/meus")
    @ResponseBody
    public List<Map<String, Object>> meusPedidos(
            @RequestParam String email) {

        if (email == null || email.isBlank()) {
            return List.of();
        }

        String emailLimpo = email.trim();

        return pedidoService.listar()
                .stream()

                .filter(p -> p.getCliente() != null
                        && p.getCliente().getEmail() != null
                        && p.getCliente().getEmail()
                        .equalsIgnoreCase(emailLimpo))

                .map(p -> {

                    Map<String, Object> dadosPedido = new HashMap<>();

                    dadosPedido.put("id", p.getId());
                    dadosPedido.put("dataPedido", p.getDataPedido());
                    dadosPedido.put("status", p.getStatus());
                    dadosPedido.put("total", p.getTotal());

                    List<Map<String, Object>> itens = new ArrayList<>();

                    if (p.getItens() != null) {

                        for (itemPedido item : p.getItens()) {

                            Map<String, Object> dadosItem = new HashMap<>();

                            dadosItem.put(
                                    "nomeProduto",
                                    item.getNomeProduto()
                            );

                            dadosItem.put(
                                    "quantidade",
                                    item.getQuantidade()
                            );

                            dadosItem.put(
                                    "precoUnitario",
                                    item.getPrecoUnitario()
                            );

                            itens.add(dadosItem);
                        }
                    }

                    dadosPedido.put("itens", itens);

                    return dadosPedido;
                })
                .toList();
    }

    // ==========================================
    // LISTAR PEDIDOS NO PAINEL ADMINISTRATIVO
    // ==========================================

    @GetMapping("/admin/pedidos")
    public String listarPedidos(Model model) {

        model.addAttribute("pedidos", pedidoService.listar());

        return "admin/pedidos";
    }

    // ==========================================
    // EXCLUIR PEDIDO
    // ==========================================

    @PostMapping("/admin/pedidos/excluir/{id}")
    public String excluirPedido(@PathVariable Long id) {

        pedidoService.excluir(id);

        return "redirect:/admin/pedidos";
    }

    // ==========================================
    // ATUALIZAR STATUS DO PEDIDO
    // ==========================================

    @PostMapping("/admin/pedidos/status/{id}")
    public String atualizarStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        pedido pedidoExistente = pedidoService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pedido não encontrado."
                ));

        pedidoExistente.setStatus(status);

        pedidoService.salvar(pedidoExistente);

        return "redirect:/admin/pedidos";
    }

    // ==========================================
    // CLASSE DOS DADOS RECEBIDOS DO PEDIDO
    // ==========================================

    public static class PedidoRequest {

        public String nome;

        public String email;

        public String telefone;

        public List<ItemRequest> pratos;

        public List<ItemRequest> bebidas;
    }

    // ==========================================
    // CLASSE DOS ITENS RECEBIDOS
    // ==========================================

    public static class ItemRequest {

        public Long idProduto;

        public String nome;

        public BigDecimal preco;

        public Integer quantidade;

        public String observacao;

        public String sabor;
    }

}
