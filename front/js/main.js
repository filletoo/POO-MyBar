let estadoGlobal = {
    modo_operacao: "GESTAO",
    configuracao: null,
    telaAtual: "configuracao",
    paramAtual: null
};

// Exibe alertas Bootstrap na tela
function mostrarAlerta(mensagem, tipo = "success") {
    const container = document.getElementById("alertContainer");
    const id = "alert-" + Date.now();
    container.innerHTML = `
        <div id="${id}" class="alert alert-${tipo} alert-dismissible fade show shadow-sm" role="alert">
            ${mensagem}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    setTimeout(() => {
        const el = document.getElementById(id);
        if (el) el.remove();
    }, 5000);
}

// Atualiza o badge superior conforme o modo salvo no banco
async function atualizarModoSistema() {
    try {
        const config = await api.get("/configuracao");
        if (config) {
            estadoGlobal.configuracao = config;
            estadoGlobal.modo_operacao = config.modo_operacao || "GESTAO";
        }
    } catch (e) {
        console.warn("Configuração inicial ainda não carregada.");
    }

    const modoAtual = estadoGlobal.configuracao?.modo_operacao || estadoGlobal.modo_operacao || "GESTAO";
    const badge = document.getElementById("badgeModoSistema");

    if (modoAtual === "ATENDIMENTO") {
        badge.className = "badge bg-success fs-6";
        badge.innerHTML = `<i class="bi bi-check-circle"></i> Modo: ATENDIMENTO`;
    } else {
        badge.className = "badge bg-warning text-dark fs-6";
        badge.innerHTML = `<i class="bi bi-lock"></i> Modo: GESTÃO`;
    }

    return modoAtual;
}

const TELAS_ATENDIMENTO = ["contas", "lancar-item", "fechar-conta", "cozinha", "entregas"];
const TELAS_GESTAO = ["usuarios", "tipos", "cardapio"];

function telaPermitidaNoModo(tela, modo) {
    if (TELAS_ATENDIMENTO.includes(tela)) {
        return modo === "ATENDIMENTO";
    }
    if (TELAS_GESTAO.includes(tela)) {
        return modo === "GESTAO";
    }
    // Telas como "configuracao" e "relatorio" ficam liberadas em ambos os modos
    return true;
}

function obterTelaFallback(modo) {
    return modo === "ATENDIMENTO" ? "contas" : "configuracao";
}

// Roteador com verificação das precondições de Modo da ERSw
async function navegarPara(tela, param = null, { redirecionarFallback = true } = {}) {
    const modoAtual = await atualizarModoSistema();
    document.getElementById("alertContainer").innerHTML = "";

    let telaAlvo = tela;
    let paramAlvo = param;

    if (!telaPermitidaNoModo(tela, modoAtual)) {
        if (modoAtual !== "ATENDIMENTO" && TELAS_ATENDIMENTO.includes(tela)) {
            mostrarAlerta(
                "Acesso bloqueado: o MyBar está em <strong>Modo GESTÃO</strong>. Redirecionado para uma tela permitida.",
                "warning"
            );
        } else if (modoAtual !== "GESTAO" && TELAS_GESTAO.includes(tela)) {
            mostrarAlerta(
                "Acesso bloqueado: o MyBar está em <strong>Modo ATENDIMENTO</strong>. Redirecionado para uma tela permitida.",
                "warning"
            );
        }

        if (!redirecionarFallback) {
            return;
        }

        telaAlvo = obterTelaFallback(modoAtual);
        paramAlvo = null;
    }

    estadoGlobal.telaAtual = telaAlvo;
    estadoGlobal.paramAtual = paramAlvo;

    switch (telaAlvo) {
        case "configuracao":
            await renderTelaConfiguracao();
            break;
        case "usuarios":
            await renderTelaUsuarios();
            break;
        case "tipos":
            await renderTelaTipos();
            break;
        case "cardapio":
            await renderTelaCardapio();
            break;
        case "relatorio":
            await renderTelaRelatorio();
            break;
        case "contas":
            await renderTelaContas();
            break;
        case "lancar-item":
            await renderTelaLancarItem(paramAlvo);
            break;
        case "fechar-conta":
            await renderTelaFecharConta(paramAlvo);
            break;
        case "cozinha":
            await renderTelaCozinha();
            break;
        case "entregas":
            await renderTelaEntregas();
            break;
        default:
            estadoGlobal.telaAtual = "configuracao";
            estadoGlobal.paramAtual = null;
            await renderTelaConfiguracao();
    }
}

// Chame esta função sempre que o modo do sistema for alterado (ex.: ao salvar na tela de configuração)
async function verificarTelaAtivaAposMudancaModo() {
    const modoAtual = await atualizarModoSistema();
    if (!telaPermitidaNoModo(estadoGlobal.telaAtual, modoAtual)) {
        await navegarPara(estadoGlobal.telaAtual, estadoGlobal.paramAtual, { redirecionarFallback: true });
    }
}

// Inicialização ao carregar a página
document.addEventListener("DOMContentLoaded", async () => {
    await atualizarModoSistema();
    await navegarPara(obterTelaFallback(estadoGlobal.modo_operacao));
});