let estadoGlobal = {
    modo_operacao: "GESTAO",
    configuracao: null
};

// Exibe alertas Bootstrap na tela
function mostrarAlerta(mensagem, tipo = "success") {
    const container = document.getElementById("alertContainer");
    if (!container) return;

    if (container.parentElement !== document.body) {
        document.body.appendChild(container);
    }

    const id = "alert-" + Date.now() + "-" + Math.floor(Math.random() * 1000);
    const alertaHtml = `
        <div id="${id}" class="alert alert-${tipo} alert-dismissible fade show shadow" role="alert">
            ${mensagem}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

    container.insertAdjacentHTML("beforeend", alertaHtml);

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

    const badge = document.getElementById("badgeModoSistema");
    if (estadoGlobal.configuracao?.modo_operacao === "ATENDIMENTO") {
        badge.className = "badge bg-success fs-6";
        badge.innerHTML = `<i class="bi bi-check-circle"></i> Modo: ATENDIMENTO`;
    } else {
        badge.className = "badge bg-warning text-dark fs-6";
        badge.innerHTML = `<i class="bi bi-lock"></i> Modo: GESTÃO`;
    }
}

// Roteador com verificação das precondições de Modo da ERSw
async function navegarPara(tela, param = null) {
    atualizarModoSistema();
    document.getElementById("alertContainer").innerHTML = "";

    const telasAtendimento = ["contas", "lancar-item", "fechar-conta", "cozinha", "entregas"];
    const telasGestao = ["usuarios", "tipos", "cardapio"];

    if (telasAtendimento.includes(tela) && estadoGlobal.configuracao?.modo_operacao !== "ATENDIMENTO") {
        mostrarAlerta("Acesso bloqueado: o MyBar está em <strong>Modo GESTÃO</strong>. Libere os atendimentos em <em>Configuração do Sistema</em>.", "warning");
        return;
    }

    if (telasGestao.includes(tela) && estadoGlobal.configuracao?.modo_operacao !== "GESTAO") {
        mostrarAlerta("Acesso bloqueado: o MyBar está em <strong>Modo ATENDIMENTO</strong>. Feche os atendimentos em <em>Configuração do Sistema</em> para alterar cadastros.", "warning");
        return;
    }

    switch (tela) {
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
            await renderTelaLancarItem(param);
            break;
        case "fechar-conta":
            await renderTelaFecharConta(param);
            break;
        case "cozinha":
            await renderTelaCozinha();
            break;
        case "entregas":
            await renderTelaEntregas();
            break;
        default:
            await renderTelaConfiguracao();
    }
}

// Inicialização ao carregar a página
document.addEventListener("DOMContentLoaded", async () => {
    await atualizarModoSistema();
    await navegarPara("configuracao");
});
