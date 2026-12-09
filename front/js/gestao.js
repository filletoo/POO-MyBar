// Caches locais
let cacheUsuarios = [];
let cacheTiposItem = [];
let cacheItensCardapio = [];


// 1. CONFIGURAÇÃO DO SISTEMA (UC4)

async function renderTelaConfiguracao() {
    let config = { valor_ingresso_masc: 0, valor_ingresso_fem: 0, data: "", hora: "", modo_operacao: "GESTAO" };
    try {
        const res = await api.get("/configuracao");
        if (res) config = res;
    } catch (e) {}

    const hoje = new Date().toISOString().split("T")[0];
    const agora = new Date().toTimeString().slice(0, 5);

    document.getElementById("appContent").innerHTML = `
        <div class="row g-4">
            <!-- Valor de Ingresso -->
            <div class="col-md-6">
                <div class="card shadow-sm h-100">
                    <div class="card-header card-header-custom">
                        <i class="bi bi-ticket-perforated"></i> Configuração de Valor de Ingresso
                    </div>
                    <div class="card-body">
                        <form id="formIngresso">
                            <div class="mb-3">
                                <label class="form-label">Ingresso Masculino (R$)*</label>
                                <input type="number" step="0.01" min="0" class="form-control" id="ingressoMasc" 
                                    value="${config.valor_ingresso_masc ?? 0}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Ingresso Feminino (R$)*</label>
                                <input type="number" step="0.01" min="0" class="form-control" id="ingressoFem" 
                                    value="${config.valor_ingresso_fem ?? 0}" required>
                            </div>
                            <button type="submit" class="btn btn-primary">
                                <i class="bi bi-save"></i> Salvar
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Liberação e Fechamento de Atendimentos -->
            <div class="col-md-6">
                <div class="card shadow-sm h-100">
                    <div class="card-header card-header-custom">
                        <i class="bi bi-toggles"></i> Liberação / Fechamento de Atendimentos
                    </div>
                    <div class="card-body">
                        <div class="mb-3">
                            <label class="form-label">Data</label>
                            <input type="date" class="form-control" id="configData" value="${config.data || hoje}">
                        </div>
                        <div class="mb-4">
                            <label class="form-label">Hora</label>
                            <input type="time" class="form-control" id="configHora" value="${config.hora || agora}">
                        </div>
                        <div class="d-flex gap-2">
                            <button type="button" class="btn btn-success flex-fill" onclick="alterarModoAtendimento('ATENDIMENTO')">
                                <i class="bi bi-unlock"></i> Liberar Atendimentos
                            </button>
                            <button type="button" class="btn btn-warning flex-fill" onclick="alterarModoAtendimento('GESTAO')">
                                <i class="bi bi-lock"></i> Fechar Atendimentos
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;

    document.getElementById("formIngresso").addEventListener("submit", async (e) => {
        e.preventDefault();
        const payload = {
            valor_ingresso_masc: parseFloat(document.getElementById("ingressoMasc").value),
            valor_ingresso_fem: parseFloat(document.getElementById("ingressoFem").value)
        };
        await api.post("/configuracao/ingressos", payload);
        mostrarAlerta("Valores de ingresso salvos com sucesso!");
        await atualizarModoSistema();
    });
}

async function alterarModoAtendimento(novoModo) {
    const payload = {
        modo_operacao: novoModo
    };

    await api.post("/configuracao/modo", payload);
    await atualizarModoSistema();
    mostrarAlerta(`Sistema alterado para o modo: ${novoModo}`);
}


// 2. GESTÃO DE USUÁRIOS (UC5)

async function renderTelaUsuarios() {
    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-people"></i> Gestão de Usuários</span>
                <button class="btn btn-sm btn-success" onclick="abrirModalUsuario('novo')">
                    <i class="bi bi-plus-lg"></i> Novo Usuário
                </button>
            </div>
            <div class="card-body">
                <div class="row g-2 mb-3">
                    <div class="col-md-9">
                        <input type="text" id="buscaUsuarioNome" maxlength="255" class="form-control" placeholder="Pesquisar por nome...">
                    </div>
                    <div class="col-md-3">
                        <button class="btn btn-dark w-100" onclick="carregarListaUsuarios()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Código</th>
                                <th>Nome</th>
                                <th>Tipo</th>
                                <th>E-mail</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaUsuariosBody"></tbody>
                    </table>
                </div>
            </div>
        </div>
    `;
    await carregarListaUsuarios();
}

async function carregarListaUsuarios() {
    const nome = document.getElementById("buscaUsuarioNome")?.value || "";
    cacheUsuarios = await api.get(`/usuarios?nome=${encodeURIComponent(nome)}`) || [];

    // Ordenados pelo nome em ordem crescente (UC5)
    cacheUsuarios.sort((a, b) => (a.nome || "").localeCompare(b.nome || "", "pt-BR"));

    const tbody = document.getElementById("tabelaUsuariosBody");

    if (cacheUsuarios.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">Nenhum usuário encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = cacheUsuarios.map(u => `
        <tr>
            <td><strong>${u.cod}</strong></td>
            <td>${u.nome}</td>
            <td><span class="badge bg-secondary">${u.tipo}</span></td>
            <td>${u.email}</td>
            <td>
                <button class="btn btn-sm btn-info text-white btn-acao" onclick="abrirModalUsuario('visualizar', ${u.cod})">Visualizar</button>
                <button class="btn btn-sm btn-warning btn-acao" onclick="abrirModalUsuario('editar', ${u.cod})">Alterar</button>
                <button class="btn btn-sm btn-danger btn-acao" onclick="excluirUsuario(${u.cod})">Excluir</button>
            </td>
        </tr>
    `).join("");
}

function abrirModalUsuario(modo, id = null) {
    const usuario = id ? (cacheUsuarios.find(u => u.cod === id) || {}) : {};
    const somenteLeitura = modo === "visualizar" ? "disabled" : "";
    const codigoDisabled = modo !== "novo" ? "disabled" : "";
    const titulo = modo === "novo" ? "Novo Usuário" : modo === "editar" ? "Alterar Usuário" : "Visualizar Usuário";

    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalUsuario" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-dark text-white">
                        <h5 class="modal-title">${titulo}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formUsuario">
                        <div class="modal-body">
                            <input type="hidden" id="usuarioId" value="${usuario.cod || ""}">
                            <div class="mb-3">
                                <label class="form-label">Código (4 dígitos)*</label>
                                <input type="number" max="9999" class="form-control" id="usuarioCodigo" value="${usuario.cod || ""}" ${codigoDisabled} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Nome*</label>
                                <input type="text" maxlength="255" class="form-control" id="usuarioNome" value="${usuario.nome || ""}" ${somenteLeitura} pattern=".*\\S.*" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Tipo*</label>
                                <select class="form-select" id="usuarioTipo" ${somenteLeitura} required>
                                    <option value="ADMINISTRADOR" ${usuario.tipo === "ADMINISTRADOR" ? "selected" : ""}>Administrador</option>
                                    <option value="COZINHA" ${usuario.tipo === "COZINHA" ? "selected" : ""}>Cozinha</option>
                                    <option value="GARCOM" ${usuario.tipo === "GARCOM" ? "selected" : ""}>Garçom</option>
                                    <option value="ATENDENTE_BALCAO" ${usuario.tipo === "ATENDENTE_BALCAO" ? "selected" : ""}>Atendente Balcão</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">E-mail*</label>
                                <input type="email" class="form-control" id="usuarioEmail" value="${usuario.email || ""}" ${somenteLeitura} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Senha* (evitar sequências fáceis como 1234 ou 0000)</label>
                                <input type="password" class="form-control" id="usuarioSenha" value="${usuario.senha || ""}" ${somenteLeitura} pattern=".*\\S.*" required>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Fechar</button>
                            ${modo !== "visualizar" ? `<button type="submit" class="btn btn-primary">Salvar</button>` : ""}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById("modalUsuario"));
    modal.show();

    if (modo !== "visualizar") {
        document.getElementById("formUsuario").addEventListener("submit", async (e) => {
            e.preventDefault();
            const userId = document.getElementById("usuarioId").value;
            const payload = {
                cod: parseInt(document.getElementById("usuarioCodigo").value),
                nome: document.getElementById("usuarioNome").value.trim(),
                tipo: document.getElementById("usuarioTipo").value.trim(),
                email: document.getElementById("usuarioEmail").value.trim(),
                senha: document.getElementById("usuarioSenha").value.trim()
            };

            if (userId) {
                await api.put(`/usuarios`, payload);
                mostrarAlerta("Usuário atualizado com sucesso!");
            } else {
                await api.post("/usuarios", payload);
                mostrarAlerta("Usuário cadastrado com sucesso!");
            }
            modal.hide();
            await carregarListaUsuarios();
        });
    }
}

async function excluirUsuario(id) {
    if (!confirm("Deseja realmente excluir este usuário?")) return;
    await api.delete(`/usuarios/${id}`);
    mostrarAlerta("Operação de exclusão concluída!");
    await carregarListaUsuarios();
}


// 3. GESTÃO DE TIPOS DE ITENS (UC3)

async function renderTelaTipos() {
    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-tags"></i> Gestão de Tipos de Itens</span>
                <button class="btn btn-sm btn-success" onclick="abrirModalTipo('novo')">
                    <i class="bi bi-plus-lg"></i> Novo Tipo
                </button>
            </div>
            <div class="card-body">
                <div class="row g-2 mb-3">
                    <div class="col-md-9">
                        <input type="text" id="buscaTipoDescricao" maxlength="255" class="form-control" placeholder="Pesquisar por descrição (ex: Bebida)...">
                    </div>
                    <div class="col-md-3">
                        <button class="btn btn-dark w-100" onclick="carregarListaTipos()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Código</th>
                                <th>Descrição</th>
                                <th>Cozinha?</th>
                                <th>Gorjeta</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaTiposBody"></tbody>
                    </table>
                </div>
            </div>
        </div>
    `;
    await carregarListaTipos();
}

async function carregarListaTipos() {
    const desc = document.getElementById("buscaTipoDescricao")?.value || "";
    cacheTiposItem = (await api.get(`/tipos-item?descricao=${encodeURIComponent(desc)}`)).filter(i => i.ativo) || [];

    // Ordenados pela descrição em ordem crescente (UC3)
    cacheTiposItem.sort((a, b) => (a.descricao || "").localeCompare(b.descricao || "", "pt-BR"));

    const tbody = document.getElementById("tabelaTiposBody");

    if (cacheTiposItem.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">Nenhum tipo cadastrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = cacheTiposItem.map(t => `
        <tr>
            <td><strong>${t.cod}</strong></td>
            <td>${t.descricao}</td>
            <td>${t.cozinha ? '<span class="badge bg-danger">Sim</span>' : '<span class="badge bg-secondary">Não</span>'}</td>
            <td>${t.gorjeta}%</td>
            <td>
                <button class="btn btn-sm btn-info text-white btn-acao" onclick="abrirModalTipo('visualizar', ${t.cod})">Visualizar</button>
                <button class="btn btn-sm btn-warning btn-acao" onclick="abrirModalTipo('editar', ${t.cod})">Alterar</button>
                <button class="btn btn-sm btn-danger btn-acao" onclick="excluirTipo(${t.cod})">Excluir</button>
            </td>
        </tr>
    `).join("");
}

function abrirModalTipo(modo, id = null) {
    const tipo = id ? (cacheTiposItem.find(t => t.cod === id) || {}) : {};
    const somenteLeitura = modo === "visualizar" ? "disabled" : "";
    const codigoDisabled = modo !== "novo" ? "disabled" : "";
    const titulo = modo === "novo" ? "Novo Tipo de Item" : modo === "editar" ? "Alterar Tipo de Item" : "Visualizar Tipo de Item";

    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalTipo" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-dark text-white">
                        <h5 class="modal-title">${titulo}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formTipo">
                        <div class="modal-body">
                            <input type="hidden" id="tipoId" value="${tipo.cod || ""}">
                            <div class="mb-3">
                                <label class="form-label">Código (4 dígitos)*</label>
                                <input type="number" max="9999" class="form-control" id="tipoCodigo" value="${tipo.cod || ""}" ${codigoDisabled} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Descrição*</label>
                                <input type="text" maxlength="255" class="form-control" id="tipoDescricao" value="${tipo.descricao || ""}" ${somenteLeitura} pattern=".*\\S.*" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Gorjeta (%)*</label>
                                <input type="number" step="0.01" min="0" max="100" class="form-control" id="tipoGorjeta" value="${tipo.gorjeta ?? 10}" ${somenteLeitura} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Cozinha?*</label>
                                <select class="form-select" id="tipoCozinha" ${somenteLeitura} required>
                                    <option value="false" ${!tipo.cozinha ? "selected" : ""}>Não</option>
                                    <option value="true" ${tipo.cozinha ? "selected" : ""}>Sim</option>
                                </select>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Fechar</button>
                            ${modo !== "visualizar" ? `<button type="submit" class="btn btn-primary">Salvar</button>` : ""}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById("modalTipo"));
    modal.show();

    if (modo !== "visualizar") {
        document.getElementById("formTipo").addEventListener("submit", async (e) => {
            e.preventDefault();
            const tipoId = document.getElementById("tipoId").value;
            const payload = {
                cod: parseInt(document.getElementById("tipoCodigo").value),
                descricao: document.getElementById("tipoDescricao").value.trim(),
                gorjeta: parseFloat(document.getElementById("tipoGorjeta").value),
                cozinha: document.getElementById("tipoCozinha").value === "true"
            };

            if (tipoId) {
                await api.put(`/tipos-item`, payload);
                mostrarAlerta("Tipo atualizado com sucesso!");
            } else {
                await api.post("/tipos-item", payload);
                mostrarAlerta("Tipo cadastrado com sucesso!");
            }
            modal.hide();
            await carregarListaTipos();
        });
    }
}

async function excluirTipo(id) {
    if (!confirm("Deseja realmente excluir este tipo de item?")) return;
    await api.delete(`/tipos-item/${id}`);
    mostrarAlerta("Operação de exclusão concluída!");
    await carregarListaTipos();
}


// 4. GESTÃO DE ITENS DO CARDÁPIO (UC2)

async function renderTelaCardapio() {
    cacheTiposItem = (await api.get("/tipos-item/all")).filter(i => i.ativo) || [];
    cacheTiposItem.sort((a, b) => (a.descricao || "").localeCompare(b.descricao || "", "pt-BR"));

    const optionsTipos = cacheTiposItem.map(t => `<option value="${t.cod}">${t.descricao} (${t.cod})</option>`).join("");

    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-journal-text"></i> Gestão de Itens do Cardápio</span>
                <button class="btn btn-sm btn-success" onclick="abrirModalItemCardapio('novo')">
                    <i class="bi bi-plus-lg"></i> Novo Item
                </button>
            </div>
            <div class="card-body">
                <div class="row g-2 mb-3">
                    <div class="col-md-3">
                        <input type="number" id="buscaItemCodigo" class="form-control" placeholder="Código">
                    </div>
                    <div class="col-md-4">
                        <input type="text" id="buscaItemDescricao" maxlength="255" class="form-control" placeholder="Descrição (ex: Pastéis)">
                    </div>
                    <div class="col-md-3">
                        <select id="buscaItemTipo" class="form-select">
                            <option value="">Todos os Tipos</option>
                            ${optionsTipos}
                        </select>
                    </div>
                    <div class="col-md-2">
                        <button class="btn btn-dark w-100" onclick="carregarListaCardapio()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Código</th>
                                <th>Descrição</th>
                                <th>Tipo</th>
                                <th>Valor Unitário</th>
                                <th>Gorjeta</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaCardapioBody"></tbody>
                    </table>
                </div>
            </div>
        </div>
    `;
    await carregarListaCardapio();
}

async function carregarListaCardapio() {
    const codigo = document.getElementById("buscaItemCodigo")?.value || "";
    const desc = document.getElementById("buscaItemDescricao")?.value || "";
    const tipoId = document.getElementById("buscaItemTipo")?.value || "";
    cacheItensCardapio = (await api.get(`/cardapio?cod=${codigo}&descricao=${encodeURIComponent(desc)}&tipo_cod=${tipoId}`)).filter(i => i.ativo) || [];

    // Ordenados pela descrição do item em ordem crescente (UC2)
    cacheItensCardapio.sort((a, b) => (a.descricao || "").localeCompare(b.descricao || "", "pt-BR"));

    const tbody = document.getElementById("tabelaCardapioBody");

    if (cacheItensCardapio.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">Nenhum item encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = cacheItensCardapio.map(item => `
        <tr>
            <td><strong>${item.cod}</strong></td>
            <td>${item.descricao}</td>
            <td>${item.tipoItem?.descricao || "-"}</td>
            <td>R$ ${Number(item.valor).toFixed(2)}</td>
            <td>${item.tipoItem?.gorjeta ?? 0}%</td>
            <td>
                <button class="btn btn-sm btn-info text-white btn-acao" onclick="abrirModalItemCardapio('visualizar', ${item.cod})">Visualizar</button>
                <button class="btn btn-sm btn-warning btn-acao" onclick="abrirModalItemCardapio('editar', ${item.cod})">Alterar</button>
                <button class="btn btn-sm btn-danger btn-acao" onclick="excluirItemCardapio(${item.cod})">Excluir</button>
            </td>
        </tr>
    `).join("");
}

function abrirModalItemCardapio(modo, id = null) {
    const item = id ? (cacheItensCardapio.find(i => i.cod === id) || {}) : {};
    const somenteLeitura = modo === "visualizar" ? "disabled" : "";
    const codigoDisabled = modo !== "novo" ? "disabled" : "";
    const titulo = modo === "novo" ? "Novo Item do Cardápio" : modo === "editar" ? "Alterar Item" : "Visualizar Item";

    const optionsTipos = cacheTiposItem.map(t => 
        `<option value="${t.cod}" data-gorjeta="${t.gorjeta}" ${item.tipoItem?.cod === t.cod ? "selected" : ""}>${t.descricao}</option>`
    ).join("");

    const gorjetaInicial = item.tipoItem?.gorjeta ?? (cacheTiposItem[0]?.gorjeta || 0);

    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalItemCardapio" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-dark text-white">
                        <h5 class="modal-title">${titulo}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formItemCardapio">
                        <div class="modal-body">
                            <input type="hidden" id="itemId" value="${item.cod || ""}">
                            <div class="mb-3">
                                <label class="form-label">Código (4 dígitos)*</label>
                                <input type="number" max="9999" class="form-control" id="itemCodigo" value="${item.cod || ""}" ${codigoDisabled} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Descrição*</label>
                                <input type="text" maxlength="255" class="form-control" id="itemDescricao" value="${item.descricao || ""}" ${somenteLeitura} pattern=".*\\S.*" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Tipo de Item*</label>
                                <select class="form-select" id="itemTipoSelect" ${somenteLeitura} onchange="atualizarGorjetaPreview()" required>
                                    ${optionsTipos}
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Valor Unitário (R$)*</label>
                                <input type="number" step="0.01" min="0" class="form-control" id="itemValor" value="${item.valor || ""}" ${somenteLeitura} required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Gorjeta (vinculada ao Tipo)</label>
                                <input type="text" class="form-control bg-light" id="itemGorjetaPreview" value="${gorjetaInicial}%" readonly>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Fechar</button>
                            ${modo !== "visualizar" ? `<button type="submit" class="btn btn-primary">Salvar</button>` : ""}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById("modalItemCardapio"));
    modal.show();

    if (modo !== "visualizar") {
        document.getElementById("formItemCardapio").addEventListener("submit", async (e) => {
            e.preventDefault();
            const itemId = document.getElementById("itemId").value;
            const payload = {
                itemDeCardapio: {
                    cod: parseInt(document.getElementById("itemCodigo").value),
                    descricao: document.getElementById("itemDescricao").value.trim(),
                    valor: parseFloat(document.getElementById("itemValor").value),
                },
                cod_tipoDeItem: parseInt(document.getElementById("itemTipoSelect").value)
            };

            if (itemId) {
                await api.put(`/cardapio`, payload);
                mostrarAlerta("Item atualizado com sucesso!");
            } else {
                await api.post("/cardapio", payload);
                mostrarAlerta("Item cadastrado com sucesso!");
            }
            modal.hide();
            await carregarListaCardapio();
        });
    }
}

function atualizarGorjetaPreview() {
    const select = document.getElementById("itemTipoSelect");
    const option = select.options[select.selectedIndex];
    const gorjeta = option ? option.getAttribute("data-gorjeta") : "0";
    document.getElementById("itemGorjetaPreview").value = `${gorjeta}%`;
}

async function excluirItemCardapio(id) {
    if (!confirm("Deseja realmente excluir este item do cardápio?")) return;
    await api.delete(`/cardapio/${id}`);
    mostrarAlerta("Operação de exclusão concluída!");
    await carregarListaCardapio();
}


// 5. RELATÓRIO DE CONTAS POR PERÍODO (UC6)

async function renderTelaRelatorio() {
    const hoje = new Date().toISOString().split("T")[0];
    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom">
                <i class="bi bi-bar-chart-line"></i> Relatório de Contas por Período
            </div>
            <div class="card-body">
                <form id="formRelatorio" class="row g-3 align-items-end mb-4">
                    <div class="col-md-4">
                        <label class="form-label">Data Inicial*</label>
                        <input type="date" class="form-control" id="relDataInicio" value="${hoje}" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Data Final*</label>
                        <input type="date" class="form-control" id="relDataFim" value="${hoje}" required>
                    </div>
                    <div class="col-md-4">
                        <button type="submit" class="btn btn-dark w-100">
                            <i class="bi bi-file-earmark-text"></i> Gerar Relatório
                        </button>
                    </div>
                </form>

                <div id="resultadoRelatorio"></div>
            </div>
        </div>
    `;

    document.getElementById("formRelatorio").addEventListener("submit", async (e) => {
        e.preventDefault();
        let inicio = document.getElementById("relDataInicio").value;
        let fim = document.getElementById("relDataFim").value;
        const rel = await api.get(`/relatorios/contas?inicio=${inicio}&fim=${fim}`);

        if (inicio !== ""){
            const [ano, mes, dia] = inicio.split("-");
            inicio = `${dia}/${mes}/${ano}`;
        }

        if (fim !== ""){
            const [ano, mes, dia] = fim.split("-");
            fim = `${dia}/${mes}/${ano}`;
        }

        const detalhamentoHtml = Object.entries(rel.detalhamentoPorTipo || {})
            .map(([tipo, valor]) => `<li class="list-group-item d-flex justify-content-between"><span>${tipo}</span><strong>R$ ${Number(valor).toFixed(2)}</strong></li>`)
            .join("");

        const pagamentosHtml = Object.entries(rel.porFormaPagamento || {})
            .map(([forma, valor]) => `<li class="list-group-item d-flex justify-content-between"><span>${forma}</span><strong>R$ ${Number(valor).toFixed(2)}</strong></li>`)
            .join("");

        document.getElementById("resultadoRelatorio").innerHTML = `
            <div class="border rounded p-4 bg-white">
                <h5 class="fw-bold mb-3">RELATÓRIO DE CONTAS (${inicio} a ${fim})</h5>
                <div class="row g-3 mb-4">
                    <div class="col-md-4">
                        <div class="p-3 bg-light rounded border">
                            <small class="text-muted">Total de Contas</small>
                            <h4 class="mb-0">${rel.totalContas ?? 0}</h4>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="p-3 bg-light rounded border">
                            <small class="text-muted">Ticket Médio</small>
                            <h4 class="mb-0">R$ ${Number(rel.ticketMedio ?? 0).toFixed(2)}</h4>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="p-3 bg-success text-white rounded">
                            <small>Faturamento Total</small>
                            <h4 class="mb-0">R$ ${Number(rel.faturamentoTotal ?? 0).toFixed(2)}</h4>
                        </div>
                    </div>
                </div>

                <div class="row g-4">
                    <div class="col-md-6">
                        <h6 class="fw-bold">Detalhamento</h6>
                        <ul class="list-group">
                            <li class="list-group-item d-flex justify-content-between"><span>Entrada (Ingressos)</span><strong>R$ ${Number(rel.totalIngressos ?? 0).toFixed(2)}</strong></li>
                            ${detalhamentoHtml}
                            <li class="list-group-item d-flex justify-content-between"><span>Gorjetas</span><strong>R$ ${Number(rel.totalGorjetas ?? 0).toFixed(2)}</strong></li>
                        </ul>
                    </div>
                    <div class="col-md-6">
                        <h6 class="fw-bold">Forma de Pagamento</h6>
                        <ul class="list-group">
                            ${pagamentosHtml || '<li class="list-group-item text-muted">Sem pagamentos no período.</li>'}
                        </ul>
                    </div>
                </div>
            </div>
        `;
    });
}
