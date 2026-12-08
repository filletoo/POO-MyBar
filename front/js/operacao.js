// Guarda o ID do item selecionado na tela de Entregas para vincular ao formulário inferior
let itemEntregaSelecionadoId = null;

// 1. CONTROLE DA COZINHA (UC7)
async function renderTelaCozinha() {
    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-fire text-warning"></i> Controle da Cozinha</span>
                <button class="btn btn-sm btn-outline-light" onclick="carregarPedidosCozinha()">
                    <i class="bi bi-arrow-clockwise"></i> Atualizar Fila
                </button>
            </div>
            <div class="card-body">
                <!-- Pesquisa por Contas -->
                <div class="row g-2 mb-3">
                    <div class="col-md-4">
                        <input type="number" max="9999" id="buscaCozinhaConta" class="form-control" placeholder="Número da Conta (ex: 120)">
                    </div>
                    <div class="col-md-4">
                        <select id="buscaCozinhaStatus" class="form-select">
                            <option value="">Todos os Status</option>
                            <option value="SOLICITADO">Solicitado</option>
                            <option value="RECEBIDO">Recebido</option>
                            <option value="ENTREGUE">Entregue</option>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <button class="btn btn-dark w-100" onclick="carregarPedidosCozinha()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>

                <!-- Tabela de Pedidos para a Cozinha -->
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Conta</th>
                                <th>Tipo</th>
                                <th>Descrição</th>
                                <th>Qtd</th>
                                <th>Data e Hora</th>
                                <th>Status</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaCozinhaBody"></tbody>
                    </table>
                </div>
            </div>
        </div>
    `;
    await carregarPedidosCozinha();
}

async function carregarPedidosCozinha() {
    const conta = document.getElementById("buscaCozinhaConta")?.value || "";
    const status = document.getElementById("buscaCozinhaStatus")?.value || "";

    const pedidos = (await api.get(`/cozinha/pedidos?conta=${conta}&status=${status}`) || [])
        .filter(i => i.ativo);

    // Ordenados por status: Solicitado -> Recebido -> Entregue (UC7)
    const ordemCozinha = { SOLICITADO: 1, RECEBIDO: 2, ENTREGUE: 3 };
    pedidos.sort((a, b) => (ordemCozinha[a.status] || 99) - (ordemCozinha[b.status] || 99));

    const tbody = document.getElementById("tabelaCozinhaBody");

    if (pedidos.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-center text-muted">Nenhum pedido para a cozinha encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = pedidos.map(p => {
        const isSolicitado = p.status === "SOLICITADO";
        const isRecebido = p.status === "RECEBIDO";
        let data, hora;
        if (isSolicitado) { data = p.data_solicitacao || ""; hora = p.hora_solicitacao || ""; }
        else if (isRecebido) { data = p.data_receb_cozinha || ""; hora = p.hora_receb_cozinha || ""; }
        else { data = p.data_entrega_cozinha || ""; hora = p.hora_entrega_cozinha || ""; }

        if (data !== ""){
            const [ano, mes, dia] = data.split("-");
            data = `${dia}/${mes}/${ano}`;
        }

        let badgeStatus = `<span class="badge bg-secondary">${p.status}</span>`;
        if (isSolicitado) badgeStatus = `<span class="badge bg-warning text-dark">Solicitado</span>`;
        if (isRecebido) badgeStatus = `<span class="badge bg-primary">Recebido</span>`;
        if (p.status === "ENTREGUE") badgeStatus = `<span class="badge bg-success">Entregue</span>`;

        return `
            <tr>
                <td><strong>${p.conta?.num || "-"}</strong></td>
                <td>${p.itemDeCardapio?.tipoItem?.descricao || "-"}</td>
                <td>${p.descricao}</td>
                <td>${p.quant}</td>
                <td>${data} ${hora}</td>
                <td>${badgeStatus}</td>
                <td>
                    <button class="btn btn-sm btn-primary btn-acao" 
                        onclick="receberPedidoCozinha(${p.id})" ${!isSolicitado ? "disabled" : ""}>
                        Receber
                    </button>
                    <button class="btn btn-sm btn-success btn-acao" 
                        onclick="entregarPedidoCozinha(${p.id})" ${!isRecebido ? "disabled" : ""}>
                        Entregar
                    </button>
                </td>
            </tr>
        `;
    }).join("");
}

async function receberPedidoCozinha(itemContaId) {
    await api.post(`/cozinha/pedidos/${itemContaId}/receber`);
    mostrarAlerta("Pedido recebido pela cozinha para preparação!");
    await carregarPedidosCozinha();
}

async function entregarPedidoCozinha(itemContaId) {
    await api.post(`/cozinha/pedidos/${itemContaId}/entregar`);
    mostrarAlerta("Pedido concluído pela cozinha e liberado para entrega!");
    await carregarPedidosCozinha();
}

// 2. CONTROLE DE ENTREGAS - BALCÃO (UC8)
async function renderTelaEntregas() {
    itemEntregaSelecionadoId = null;

    document.getElementById("appContent").innerHTML = `
        <!-- Card Superior: Pesquisa e Tabela de Pedidos -->
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-box-seam text-info"></i> Controle de Entregas (Balcão)</span>
                <button class="btn btn-sm btn-outline-light" onclick="carregarPedidosEntregas()">
                    <i class="bi bi-arrow-clockwise"></i> Atualizar Pedidos
                </button>
            </div>
            <div class="card-body">
                <div class="row g-2 mb-3">
                    <div class="col-md-4">
                        <input type="number" max="9999" id="buscaEntregaConta" class="form-control" placeholder="Número da Conta (ex: 120)">
                    </div>
                    <div class="col-md-5">
                        <input type="text" maxlength="255" id="buscaEntregaCliente" class="form-control" placeholder="Nome do Cliente">
                    </div>
                    <div class="col-md-3">
                        <button class="btn btn-dark w-100" onclick="carregarPedidosEntregas()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Conta</th>
                                <th>Cliente</th>
                                <th>Tipo</th>
                                <th>Descrição</th>
                                <th>Qtd</th>
                                <th>Data e Hora</th>
                                <th>Status</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaEntregasBody"></tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Card Inferior: Registrar Entrega ao Garçom -->
        <div class="card shadow-sm border-dark">
            <div class="card-header card-header-custom">
                <i class="bi bi-person-check"></i> Registrar Entrega
            </div>
            <div class="card-body">
                <div id="infoItemSelecionadoEntrega" class="alert alert-secondary py-2 mb-3">
                    Clique em <strong>Entregar</strong> na tabela acima para selecionar o pedido que sairá do balcão.
                </div>

                <form id="formRegistrarEntrega" class="row g-3">
                    <div class="col-md-2">
                        <label class="form-label">Código Garçom*</label>
                        <input type="number" max="9999" class="form-control" id="entCodigoGarcom" 
                            onblur="buscarNomeGarcomEntrega()" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Nome Garçom</label>
                        <input type="text" class="form-control bg-light" id="entNomeGarcom" 
                            placeholder="Preenchido automaticamente..." readonly>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Código Atendente*</label>
                        <input type="number" max="9999" class="form-control" id="entCodigoAtendente" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Senha Atendente*</label>
                        <input type="password" class="form-control" id="entSenhaAtendente" required>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="submit" class="btn btn-success w-100">
                            <i class="bi bi-check2-square"></i> Registrar Entrega
                        </button>
                    </div>
                </form>
            </div>
        </div>
    `;

    await carregarPedidosEntregas();

    document.getElementById("formRegistrarEntrega").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!itemEntregaSelecionadoId) {
            mostrarAlerta("Selecione primeiro um item na tabela clicando em 'Entregar'.", "warning");
            return;
        }

        const payload = {
            codigoGarcom: parseInt(document.getElementById("entCodigoGarcom").value),
            codigoAtendente: parseInt(document.getElementById("entCodigoAtendente").value),
            senhaAtendente: document.getElementById("entSenhaAtendente").value
        };

        await api.post(`/entregas/pedidos/${itemEntregaSelecionadoId}/entregar`, payload);
        mostrarAlerta("Entrega registrada com sucesso para o garçom!");

        itemEntregaSelecionadoId = null;
        document.getElementById("formRegistrarEntrega").reset();
        document.getElementById("infoItemSelecionadoEntrega").className = "alert alert-secondary py-2 mb-3";
        document.getElementById("infoItemSelecionadoEntrega").innerHTML = 
            `Clique em <strong>Entregar</strong> na tabela acima para selecionar o pedido que sairá do balcão.`;
        await carregarPedidosEntregas();
    });
}

async function carregarPedidosEntregas() {
    const conta = document.getElementById("buscaEntregaConta")?.value || "";
    const cliente = document.getElementById("buscaEntregaCliente")?.value || "";

    const pedidos = (await api.get(`/entregas/pedidos?conta=${conta}&cliente=${encodeURIComponent(cliente)}`) || [])
        .filter(i => i.ativo === true);

    // Ordenados por status: Solicitado -> Em preparação -> Entregue (UC8)
    const ordemEntregas = { SOLICITADO: 1, EM_PREPARACAO: 2, RECEBIDO: 2, ENTREGUE: 3 };
    pedidos.sort((a, b) => (ordemEntregas[a.status] || 99) - (ordemEntregas[b.status] || 99));

    const tbody = document.getElementById("tabelaEntregasBody");

    if (pedidos.length === 0) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center text-muted">Nenhum pedido encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = pedidos.map(p => {
        const isSolicitado = p.status === "SOLICITADO";
        const isCozinha = p.itemDeCardapio?.tipoItem?.cozinha === true;

        // Conforme ERSw: <Receber> ativo apenas se status Solicitado e NÃO for item da Cozinha
        const podeReceber = isSolicitado && !isCozinha;

        // <Entregar> ativo se já foi recebido no balcão ou concluído pela cozinha
        const podeEntregar = p.status === "EM_PREPARACAO" || p.status === "RECEBIDO";

        let data, hora;
        if (isSolicitado) { data = p.data_solicitacao || ""; hora = p.hora_solicitacao || ""; }
        else if (podeEntregar) { data = p.data_receb_bar || ""; hora = p.hora_receb_bar || ""; }
        else { data = p.data_entrega_bar || ""; hora = p.hora_entrega_bar || ""; }

        if (data !== ""){
            const [ano, mes, dia] = data.split("-");
            data = `${dia}/${mes}/${ano}`;
        }

        let badgeStatus = `<span class="badge bg-secondary">${p.status}</span>`;
        if (isSolicitado) badgeStatus = `<span class="badge bg-warning text-dark">Solicitado</span>`;
        if (p.status === "EM_PREPARACAO" || p.status === "RECEBIDO") badgeStatus = `<span class="badge bg-primary">Em preparação</span>`;
        if (p.status === "ENTREGUE") badgeStatus = `<span class="badge bg-success">Entregue</span>`;

        const destaqueLinha = itemEntregaSelecionadoId === p.id ? "table-info" : "";
        const numConta = p.conta?.num || "";

        return `
            <tr class="${destaqueLinha}">
                <td><strong>${numConta}</strong></td>
                <td>${p.conta?.cliente?.nome || "-"}</td>
                <td>${p.itemDeCardapio?.tipoItem?.descricao || "-"}</td>
                <td>${p.descricao}</td>
                <td>${p.quant}</td>
                <td>${data} ${hora}</td>
                <td>${badgeStatus}</td>
                <td>
                    ${podeReceber ? `
                        <button class="btn btn-sm btn-primary btn-acao" onclick="receberPedidoBalcao(${p.id})">
                            Receber
                        </button>
                    ` : ""}
                    ${podeEntregar ? `
                        <button class="btn btn-sm btn-success btn-acao" 
                            onclick="selecionarPedidoParaEntrega(${p.id}, ${numConta}, '${p.descricao.replace(/'/g, "\\'")}')">
                            Entregar
                        </button>
                    ` : ""}
                    ${!podeReceber && !podeEntregar ? `<span class="text-muted">-</span>` : ""}
                </td>
            </tr>
        `;
    }).join("");
}

async function receberPedidoBalcao(itemContaId) {
    await api.post(`/entregas/pedidos/${itemContaId}/receber`);
    mostrarAlerta("Pedido recebido no balcão (Em preparação)!");
    await carregarPedidosEntregas();
}

function selecionarPedidoParaEntrega(itemContaId, numeroConta, descricao) {
    itemEntregaSelecionadoId = itemContaId;
    const banner = document.getElementById("infoItemSelecionadoEntrega");
    banner.className = "alert alert-info py-2 mb-3";
    banner.innerHTML = `<i class="bi bi-check-circle-fill"></i> Pedido selecionado para entrega: <strong>Conta #${numeroConta} — ${descricao}</strong>. Preencha os dados abaixo e clique em <strong>Registrar Entrega</strong>.`;

    document.getElementById("entCodigoGarcom").focus();
    carregarPedidosEntregas();
}

async function buscarNomeGarcomEntrega() {
    const codigo = document.getElementById("entCodigoGarcom")?.value;
    const campoNome = document.getElementById("entNomeGarcom");
    if (!codigo) {
        campoNome.value = "";
        return;
    }

    try {
        const usuario = await api.get(`/usuarios/codigo/${codigo}`);
        campoNome.value = usuario ? usuario.nome : "";
    } catch (e) {
        campoNome.value = "";
    }
}
