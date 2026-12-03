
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


// ================= CARREGAR FOTO DO BANCO =================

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

    pegarDadosLogin();

    const telaPerfil = document.getElementById("telaPerfil");

    if (telaPerfil) {

        telaPerfil.classList.add("ativa");

        document.body.style.overflow = "hidden";

        carregarFotoPerfil();

    } else {

        console.error("Elemento telaPerfil não encontrado.");

    }
}


// ================= FECHAR PERFIL =================

function fecharPerfil() {

    const telaPerfil = document.getElementById("telaPerfil");

    if (telaPerfil) {
        telaPerfil.classList.remove("ativa");
    }

    document.body.style.overflow = "";
}


// ================= ALTERAR FOTO E SALVAR NO MYSQL =================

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

        // Verificar formato da imagem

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

        // Verificar tamanho máximo de 5 MB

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

            alert("Foto de perfil atualizada com sucesso!");

            // Atualizar a imagem com o conteúdo enviado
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

        } catch (erro) {

            console.error("Erro ao salvar foto:", erro);

            alert(erro.message || "Não foi possível salvar a foto no banco.");

        } finally {

            // Permite selecionar novamente o mesmo arquivo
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

    if (telaPerfil) {
        telaPerfil.classList.remove("ativa");
    }

    telaReservas.classList.add("ativa");

    document.body.style.overflow = "hidden";

    lista.textContent = "Carregando reservas...";

    const telefone = localStorage.getItem("telefoneUsuario");

    if (!telefone) {

        lista.textContent = "Telefone não encontrado.";

        return;
    }

    try {

        const resposta = await fetch(
            "/api/reservas/minhas?telefone=" +
            encodeURIComponent(telefone)
        );

        if (!resposta.ok) {
            throw new Error("Erro ao buscar reservas.");
        }

        const reservas = await resposta.json();

        mostrarReservas(reservas);

    } catch (erro) {

        console.error("Erro ao carregar reservas:", erro);

        lista.textContent =
            "Não foi possível carregar suas reservas.";

    }
}


// ================= MOSTRAR RESERVAS =================

function mostrarReservas(reservas) {

    const lista = document.getElementById("listaReservas");

    if (!lista) return;

    lista.replaceChildren();

    if (!reservas || reservas.length === 0) {

        lista.textContent = "Você ainda não possui reservas.";

        return;
    }

    reservas.forEach(reserva => {

        const card = document.createElement("div");

        card.className = "reserva-item";

        const data = reserva.dataReserva
            ? reserva.dataReserva.split("-").reverse().join("/")
            : "Não informada";

        const campos = [
            ["Data", data],
            ["Horário", reserva.horario || "Não informado"],
            ["Pessoas", reserva.quantidadePessoas || "Não informado"],
            ["Mesa", reserva.mesa || "Não informada"],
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

            p.appendChild(document.createTextNode(valor));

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
        pegarDadosLogin();
        carregarFotoPerfil();
    }

    document.body.style.overflow = "hidden";

}


// ================= SAIR DA CONTA =================

function sairDaConta() {

    if (!confirm("Deseja realmente sair da sua conta?")) {
        return;
    }

    // Não apaga a foto nem os dados cadastrados
    localStorage.removeItem("usuarioLogado");

    fecharPerfil();

    window.location.href = "/login";

}


// ================= INICIALIZAÇÃO =================

document.addEventListener("DOMContentLoaded", function () {

    configurarFotoPerfil();

    pegarDadosLogin();

    carregarFotoPerfil();

    document.addEventListener("keydown", function (evento) {

        if (evento.key === "Escape") {

            const telaReservas = document.getElementById("telaReservas");

            if (telaReservas && telaReservas.classList.contains("ativa")) {
                fecharReservas();
            } else {
                fecharPerfil();
            }

        }

    });

});
