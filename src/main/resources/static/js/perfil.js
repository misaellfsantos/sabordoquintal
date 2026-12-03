
// ================= PERFIL DO USUÁRIO =================


// ================= CARREGAR DADOS =================

function pegarDadosLogin() {

    const nome = localStorage.getItem("nomeUsuario") || "Usuário";
    const email = localStorage.getItem("emailUsuario") || "Não informado";
    const telefone = localStorage.getItem("telefoneUsuario") || "Não informado";

    const perfilNome = document.getElementById("perfilNome");
    const perfilNomeDado = document.getElementById("perfilNomeDado");
    const perfilEmail = document.getElementById("perfilEmail");
    const perfilTelefone = document.getElementById("perfilTelefone");

    if (perfilNome) perfilNome.textContent = nome;
    if (perfilNomeDado) perfilNomeDado.textContent = nome;
    if (perfilEmail) perfilEmail.textContent = email;
    if (perfilTelefone) perfilTelefone.textContent = telefone;
}


// ================= CARREGAR FOTO =================

async function carregarFotoPerfil() {

    const email = localStorage.getItem("emailUsuario");
    const fotoPerfil = document.getElementById("fotoPerfil");

    if (!fotoPerfil) return;

    if (!email) {
        fotoPerfil.src = "/img/perfil.png";
        return;
    }

    try {

        const resposta = await fetch(
            "/api/perfil/foto?email=" + encodeURIComponent(email)
        );

        if (!resposta.ok) {
            fotoPerfil.src = "/img/perfil.png";
            return;
        }

        const imagem = await resposta.blob();

        if (!imagem.type.startsWith("image/")) {
            fotoPerfil.src = "/img/perfil.png";
            return;
        }

        const urlImagem = URL.createObjectURL(imagem);
        const urlAnterior = fotoPerfil.dataset.urlImagem;

        fotoPerfil.src = urlImagem;
        fotoPerfil.dataset.urlImagem = urlImagem;

        if (urlAnterior) {
            URL.revokeObjectURL(urlAnterior);
        }

    } catch (erro) {

        console.error("Erro ao carregar foto:", erro);
        fotoPerfil.src = "/img/perfil.png";

    }
}


// ================= ABRIR PERFIL =================

function abrirPerfil() {

    const usuarioLogado = localStorage.getItem("usuarioLogado");

    if (usuarioLogado !== "true") {

        alert("Faça login para acessar o perfil.");
        window.location.href = "/login";
        return;

    }

    const telaPerfil = document.getElementById("telaPerfil");

    if (!telaPerfil) {
        console.error("Elemento telaPerfil não encontrado.");
        return;
    }

    pegarDadosLogin();

    telaPerfil.classList.add("ativa");

    document.body.style.overflow = "hidden";

    carregarFotoPerfil();

}


// ================= FECHAR PERFIL =================

function fecharPerfil() {

    const telaPerfil = document.getElementById("telaPerfil");
    const telaReservas = document.getElementById("telaReservas");
    const telaPedidos = document.getElementById("telaPedidos");

    if (telaPerfil) telaPerfil.classList.remove("ativa");
    if (telaReservas) telaReservas.classList.remove("ativa");
    if (telaPedidos) telaPedidos.classList.remove("ativa");

    document.body.style.overflow = "";

}


// ================= ALTERAR FOTO =================

function configurarFotoPerfil() {

    const inputFoto = document.getElementById("inputFoto");

    if (!inputFoto) return;

    inputFoto.addEventListener("change", async function () {

        const arquivo = this.files[0];

        if (!arquivo) return;

        const email = localStorage.getItem("emailUsuario");

        if (!email) {

            alert("Não foi possível identificar sua conta.");
            this.value = "";
            return;

        }

        const formatosPermitidos = [
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
        ];

        if (!formatosPermitidos.includes(arquivo.type)) {

            alert("Selecione uma imagem JPG, PNG, WEBP ou GIF.");
            this.value = "";
            return;

        }

        if (arquivo.size > 5 * 1024 * 1024) {

            alert("A imagem deve ter no máximo 5 MB.");
            this.value = "";
            return;

        }

        const dados = new FormData();

        dados.append("email", email);
        dados.append("foto", arquivo);

        try {

            const resposta = await fetch("/api/perfil/foto", {
                method: "POST",
                body: dados
            });

            const resultado = await resposta.json();

            if (!resposta.ok) {
                throw new Error(
                    resultado.mensagem || "Erro ao salvar a foto."
                );
            }

            const fotoPerfil = document.getElementById("fotoPerfil");

            if (fotoPerfil) {

                const urlAnterior = fotoPerfil.dataset.urlImagem;
                const novaUrl = URL.createObjectURL(arquivo);

                fotoPerfil.src = novaUrl;
                fotoPerfil.dataset.urlImagem = novaUrl;

                if (urlAnterior) {
                    URL.revokeObjectURL(urlAnterior);
                }

            }

            alert("Foto de perfil atualizada com sucesso!");

        } catch (erro) {

            console.error("Erro ao salvar foto:", erro);

            alert(
                erro.message || "Não foi possível salvar a foto."
            );

        } finally {

            this.value = "";

        }

    });

}


// ================= ABRIR MINHAS RESERVAS =================

async function abrirReservas() {

    const telaPerfil = document.getElementById("telaPerfil");
    const telaReservas = document.getElementById("telaReservas");
    const lista = document.getElementById("listaReservas");

    if (!telaReservas || !lista) {

        alert("Área de reservas não encontrada.");
        return;

    }

    const telefone = localStorage.getItem("telefoneUsuario");

    if (!telefone) {

        lista.textContent = "Telefone não encontrado na sua conta.";
        telaReservas.classList.add("ativa");

        if (telaPerfil) telaPerfil.classList.add("ativa");

        return;

    }

    fecharTelaPedidos();

    if (telaPerfil) telaPerfil.classList.add("ativa");

    telaReservas.classList.add("ativa");

    document.body.style.overflow = "hidden";

    lista.textContent = "Carregando reservas...";

    try {

        const resposta = await fetch(
            "/api/reservas/minhas?telefone=" +
            encodeURIComponent(telefone)
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível consultar as reservas.");
        }

        const reservas = await resposta.json();

        mostrarReservas(reservas);

    } catch (erro) {

        console.error("Erro ao carregar reservas:", erro);

        lista.textContent =
            "Não foi possível carregar suas reservas. Verifique a conexão com o servidor.";

    }

}


// ================= MOSTRAR RESERVAS =================

function mostrarReservas(reservas) {

    const lista = document.getElementById("listaReservas");

    if (!lista) return;

    lista.replaceChildren();

    if (!Array.isArray(reservas) || reservas.length === 0) {

        lista.textContent = "Você ainda não possui reservas.";
        return;

    }

    reservas.forEach(reserva => {

        const card = document.createElement("div");
        card.className = "reserva-item";

        const data = reserva.dataReserva
            ? String(reserva.dataReserva).split("-").reverse().join("/")
            : "Não informada";

        const campos = [
            ["Cliente", reserva.nomeCliente || "Não informado"],
            ["Data", data],
            ["Horário", reserva.horario || "Não informado"],
            ["Pessoas", reserva.quantidadePessoas || "Não informado"],
            ["Ambiente", reserva.ambiente || "Não informado"],
            ["Mesa", reserva.mesa || "Não informada"],
            ["Observações", reserva.observacoes || "Nenhuma"],
            ["Status", reserva.status || "PENDENTE"]
        ];

        const titulo = document.createElement("h3");
        titulo.textContent = "Minha reserva";

        card.appendChild(titulo);

        campos.forEach(([nome, valor]) => {

            const p = document.createElement("p");
            const strong = document.createElement("strong");

            strong.textContent = nome + ": ";

            p.appendChild(strong);
            p.appendChild(document.createTextNode(String(valor)));

            card.appendChild(p);

        });

        lista.appendChild(card);

    });

}


// ================= FECHAR RESERVAS =================

function fecharReservas() {

    const telaReservas = document.getElementById("telaReservas");
    const telaPerfil = document.getElementById("telaPerfil");

    if (telaReservas) {
        telaReservas.classList.remove("ativa");
    }

    if (telaPerfil) {
        telaPerfil.classList.add("ativa");
    }

    document.body.style.overflow = "hidden";

    pegarDadosLogin();

}


// ================= ABRIR MEUS PEDIDOS =================

async function abrirPedidos() {

    const telaPerfil = document.getElementById("telaPerfil");
    const telaPedidos = document.getElementById("telaPedidos");
    const lista = document.getElementById("listaPedidos");

    if (!telaPedidos || !lista) {

        alert("Área de pedidos não encontrada.");
        return;

    }

    const email = localStorage.getItem("emailUsuario");

    if (!email) {

        lista.textContent = "E-mail não encontrado na sua conta.";

        telaPedidos.classList.add("ativa");

        if (telaPerfil) telaPerfil.classList.add("ativa");

        return;

    }

    const telaReservas = document.getElementById("telaReservas");

    if (telaReservas) {
        telaReservas.classList.remove("ativa");
    }

    if (telaPerfil) {
        telaPerfil.classList.add("ativa");
    }

    telaPedidos.classList.add("ativa");

    document.body.style.overflow = "hidden";

    lista.textContent = "Carregando pedidos...";

    try {

        const resposta = await fetch(
            "/api/pedidos/meus?email=" +
            encodeURIComponent(email)
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível consultar seus pedidos.");
        }

        const pedidos = await resposta.json();

        mostrarPedidos(pedidos);

    } catch (erro) {

        console.error("Erro ao carregar pedidos:", erro);

        lista.textContent =
            "Não foi possível carregar seus pedidos. Verifique a conexão com o servidor.";

    }

}


// ================= MOSTRAR MEUS PEDIDOS =================

function mostrarPedidos(pedidos) {

    const lista = document.getElementById("listaPedidos");

    if (!lista) return;

    lista.replaceChildren();

    if (!Array.isArray(pedidos) || pedidos.length === 0) {

        lista.textContent = "Você ainda não possui pedidos.";
        return;

    }

    pedidos.forEach(pedido => {

        const card = document.createElement("div");
        card.className = "reserva-item";

        const titulo = document.createElement("h3");

        titulo.textContent = "Pedido #" + (pedido.id || "Não informado");

        card.appendChild(titulo);

        const dataPedido = pedido.dataPedido
            ? new Date(pedido.dataPedido).toLocaleString("pt-BR")
            : "Não informada";

        adicionarCampoPedido(card, "Data", dataPedido);

        adicionarCampoPedido(
            card,
            "Status",
            pedido.status || "Não informado"
        );

        const itens = document.createElement("div");
        itens.className = "pedido-itens-perfil";

        const tituloItens = document.createElement("strong");
        tituloItens.textContent = "Itens do pedido:";

        itens.appendChild(tituloItens);

        const listaItens = pedido.itens || pedido.itensPedido || [];

        if (Array.isArray(listaItens) && listaItens.length > 0) {

            listaItens.forEach(item => {

                const p = document.createElement("p");

                const nome =
                    item.nomeProduto ||
                    item.produto?.nome ||
                    "Produto";

                const quantidade = item.quantidade || 1;

                const preco = Number(item.precoUnitario || 0);

                p.textContent =
                    quantidade + "x " + nome +
                    " - " + preco.toLocaleString("pt-BR", {
                        style: "currency",
                        currency: "BRL"
                    });

                itens.appendChild(p);

            });

        } else {

            const p = document.createElement("p");

            p.textContent = "Detalhes dos itens não disponíveis.";

            itens.appendChild(p);

        }

        card.appendChild(itens);

        const total = Number(pedido.total || 0);

        adicionarCampoPedido(
            card,
            "Total",
            total.toLocaleString("pt-BR", {
                style: "currency",
                currency: "BRL"
            })
        );

        lista.appendChild(card);

    });

}


// ================= ADICIONAR CAMPO DO PEDIDO =================

function adicionarCampoPedido(card, nome, valor) {

    const p = document.createElement("p");
    const strong = document.createElement("strong");

    strong.textContent = nome + ": ";

    p.appendChild(strong);
    p.appendChild(document.createTextNode(String(valor)));

    card.appendChild(p);

}


// ================= FECHAR MEUS PEDIDOS =================

function fecharPedidos() {

    const telaPedidos = document.getElementById("telaPedidos");
    const telaPerfil = document.getElementById("telaPerfil");

    if (telaPedidos) {
        telaPedidos.classList.remove("ativa");
    }

    if (telaPerfil) {
        telaPerfil.classList.add("ativa");
    }

    document.body.style.overflow = "hidden";

    pegarDadosLogin();

}


// ================= FECHAR OUTRA TELA =================

function fecharTelaPedidos() {

    const telaPedidos = document.getElementById("telaPedidos");

    if (telaPedidos) {
        telaPedidos.classList.remove("ativa");
    }

}


// ================= SAIR DA CONTA =================

function sairDaConta() {

    if (!confirm("Deseja realmente sair da sua conta?")) {
        return;
    }

    localStorage.removeItem("usuarioLogado");

    fecharPerfil();

    window.location.href = "/login";

}


// ================= INICIALIZAÇÃO =================

document.addEventListener("DOMContentLoaded", function () {

    configurarFotoPerfil();

    pegarDadosLogin();

    document.addEventListener("keydown", function (evento) {

        if (evento.key === "Escape") {

            const telaPedidos = document.getElementById("telaPedidos");
            const telaReservas = document.getElementById("telaReservas");
            const telaPerfil = document.getElementById("telaPerfil");

            if (telaPedidos && telaPedidos.classList.contains("ativa")) {

                fecharPedidos();

            } else if (telaReservas && telaReservas.classList.contains("ativa")) {

                fecharReservas();

            } else if (telaPerfil && telaPerfil.classList.contains("ativa")) {

                fecharPerfil();

            }

        }

    });

});
