// Cache local das contas listadas na tela principal
let cacheContas = [];
let itemCardapioSelecionado = null;

// Controle em memória para o lançamento de itens (UC1)
let itensEmMemoria = [];
let exclusoesPendentes = [];

// 1. TELA DE REGISTRO E PESQUISA DE CONTAS (UC1 - Fluxo Principal)

async function renderTelaContas() {
    document.getElementById("appContent").innerHTML = `
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span><i class="bi bi-receipt"></i> Gestão de Contas</span>
                <button class="btn btn-sm btn-success" onclick="abrirModalConta('novo')">
                    <i class="bi bi-plus-lg"></i> Nova Conta
                </button>
            </div>
            <div class="card-body">
                <!-- Filtros de Pesquisa -->
                <div class="row g-2 mb-3">
                    <div class="col-md-2">
                        <input type="number" max="9999" id="buscaContaNumero" class="form-control" placeholder="Nº Conta">
                    </div>
                    <div class="col-md-3">
                        <input type="text" maxlength="14" id="buscaContaCpf" class="form-control" placeholder="CPF (123.456.789-10)">
                    </div>
                    <div class="col-md-3">
                        <input type="text" maxlength="255" id="buscaContaNome" class="form-control" placeholder="Nome do Cliente">
                    </div>
                    <div class="col-md-2">
                        <select id="buscaContaAberta" class="form-select">
                            <option value="">Aberta? (Todas)</option>
                            <option value="true" selected>Sim (Aberta)</option>
                            <option value="false">Não (Fechada)</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <button class="btn btn-dark w-100" onclick="carregarListaContas()">
                            <i class="bi bi-search"></i> Pesquisar
                        </button>
                    </div>
                </div>

                <!-- Tabela de Contas Registradas -->
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>CPF</th>
                                <th>Nome</th>
                                <th>Celular</th>
                                <th>Número</th>
                                <th>Aberta?</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaContasBody"></tbody>
                    </table>
                </div>
            </div>
        </div>
    `;
    await carregarListaContas();
}

async function carregarListaContas() {
    const numero = document.getElementById("buscaContaNumero")?.value || "";
    const cpf = document.getElementById("buscaContaCpf")?.value || "";
    const nome = document.getElementById("buscaContaNome")?.value || "";
    const aberta = document.getElementById("buscaContaAberta")?.value || "";

    cacheContas = await api.get(`/contas?num=${numero}&cpf=${encodeURIComponent(cpf)}&nome=${encodeURIComponent(nome)}&status=${aberta}`) || [];

    // Ordenadas pelo nome do cliente em ordem crescente (UC1)
    cacheContas.sort((a, b) => (a.cliente?.nome || "").localeCompare(b.cliente?.nome || "", "pt-BR"));

    const tbody = document.getElementById("tabelaContasBody");

    if (cacheContas.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">Nenhuma conta encontrada.</td></tr>`;
        return;
    }

    tbody.innerHTML = cacheContas.map(c => {
        const isAberta = c.status === true;
        return `
            <tr>
                <td>${c.cliente?.cpf || "-"}</td>
                <td>${c.cliente?.nome || "-"}</td>
                <td>${c.cliente?.celular || "-"}</td>
                <td><strong>${c.num}</strong></td>
                <td>${isAberta ? '<span class="badge bg-success">Sim</span>' : '<span class="badge bg-secondary">Não</span>'}</td>
                <td>
                    <button class="btn btn-sm btn-info text-white btn-acao" onclick="abrirModalConta('visualizar', ${c.num})">Visualizar</button>
                    <button class="btn btn-sm btn-warning btn-acao" onclick="abrirModalConta('editar', ${c.num})" ${!isAberta ? "disabled" : ""}>Alterar</button>
                    <button class="btn btn-sm btn-danger btn-acao" onclick="excluirConta(${c.num})" ${!isAberta ? "disabled" : ""}>Excluir</button>
                    <button class="btn btn-sm btn-primary btn-acao" onclick="navegarPara('lancar-item', ${c.num})" ${!isAberta ? "disabled" : ""}>Lançar Item</button>
                    <button class="btn btn-sm btn-dark btn-acao" onclick="navegarPara('fechar-conta', ${c.num})" ${!isAberta ? "disabled" : ""}>Fechar Conta</button>
                </td>
            </tr>
        `;
    }).join("");
}


// 2. MODAL DE NOVA CONTA / ALTERAÇÃO / VISUALIZAÇÃO

function abrirModalConta(modo, id = null) {
    const conta = id ? (cacheContas.find(c => c.num === id) || {}) : {};
    const cliente = conta.cliente || {};

    const somenteLeitura = modo === "visualizar" ? "disabled" : "";
    const cpfDisabled = modo !== "novo" ? "disabled" : "";
    const dataHoraDisabled = modo !== "novo" ? "disabled" : "";
    const titulo = modo === "novo" ? "Nova Conta" : modo === "editar" ? "Alterar Conta" : "Visualizar Conta";

    const hoje = new Date().toISOString().split("T")[0];
    const agora = new Date().toTimeString().slice(0, 5);

    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalConta" tabindex="-1">
            <div class="modal-dialog modal-lg">
                <div class="modal-content">
                    <div class="modal-header bg-dark text-white">
                        <h5 class="modal-title">${titulo}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formConta">
                        <div class="modal-body">
                            <input type="hidden" id="contaId" value="${conta.num || ""}">
                            <div class="row g-3">
                                <div class="col-md-4">
                                    <label class="form-label">CPF*</label>
                                    <input type="text" maxlength="14" class="form-control" id="contaCpf" 
                                        placeholder="123.456.789-10" value="${cliente.cpf || ""}" 
                                        onblur="buscarClientePorCpf()" ${cpfDisabled} required>
                                </div>
                                <div class="col-md-8">
                                    <label class="form-label">Nome*</label>
                                    <input type="text" maxlength="255" class="form-control" id="contaNome" 
                                        value="${cliente.nome || ""}" ${somenteLeitura} pattern=".*\\S.*" required>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Celular* (99 99999-9999)</label>
                                    <input type="text" maxlength="15" class="form-control" id="contaCelular" 
                                        placeholder="86 98888-8888" value="${cliente.celular || ""}" ${somenteLeitura} required>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Sexo*</label>
                                    <select class="form-select" id="contaSexo" ${somenteLeitura} required>
                                        <option value="MASCULINO" ${cliente.sexo === "MASCULINO" ? "selected" : ""}>Masculino</option>
                                        <option value="FEMININO" ${cliente.sexo === "FEMININO" ? "selected" : ""}>Feminino</option>
                                    </select>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Número da Conta*</label>
                                    <input type="number" min="1" max="9999" class="form-control" id="contaNumero" 
                                        value="${conta.num || ""}" ${somenteLeitura} required>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">Data*</label>
                                    <input type="date" class="form-control" id="contaData" 
                                        value="${conta.data_abertura || hoje}" ${dataHoraDisabled} required>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">Hora*</label>
                                    <input type="time" class="form-control" id="contaHora" 
                                        value="${conta.hora_abertura || agora}" ${dataHoraDisabled} required>
                                </div>

                                ${modo !== "visualizar" ? `
                                    <hr class="my-2">
                                    <div class="col-md-6">
                                        <label class="form-label">Código Garçom* (4 dígitos)</label>
                                        <input type="number" max="9999" class="form-control" id="contaCodigoGarcom" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label">Senha Garçom*</label>
                                        <input type="password" class="form-control" id="contaSenhaGarcom" required>
                                    </div>
                                ` : ""}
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

    const modal = new bootstrap.Modal(document.getElementById("modalConta"));
    modal.show();

    if (modo !== "visualizar") {
        document.getElementById("formConta").addEventListener("submit", async (e) => {
            e.preventDefault();
            const contaId = document.getElementById("contaId").value;
            const payload = {
                cliente: {
                    cpf: document.getElementById("contaCpf").value.trim(),
                    nome: document.getElementById("contaNome").value.trim(),
                    celular: document.getElementById("contaCelular").value.trim(),
                    sexo: document.getElementById("contaSexo").value.trim(),
                },
                conta: {
                    num: parseInt(document.getElementById("contaNumero").value),
                    data_abertura: document.getElementById("contaData").value,
                    hora_abertura: document.getElementById("contaHora").value,
                },
                garcom: {
                    cod: parseInt(document.getElementById("contaCodigoGarcom").value),
                    senha: document.getElementById("contaSenhaGarcom").value.trim()
                },
                num_antigo: contaId
            };

            if (contaId) {
                await api.put(`/contas`, payload);
                mostrarAlerta("Conta alterada com sucesso!");
            } else {
                await api.post("/contas", payload);
                mostrarAlerta("Conta aberta com sucesso!");
            }
            modal.hide();
            await carregarListaContas();
        });
    }
}

// Preenche automaticamente os dados do cliente se o CPF já estiver cadastrado
async function buscarClientePorCpf() {
    const cpf = document.getElementById("contaCpf")?.value?.trim();
    if (!cpf) return;
    try {
        const res = await fetch(`${API_BASE_URL}/clientes/cpf/${encodeURIComponent(cpf)}`);
        if (res.ok) {
            const cliente = await res.json();
            if (cliente) {
                document.getElementById("contaNome").value = cliente.nome || "";
                document.getElementById("contaCelular").value = cliente.celular || "";
                document.getElementById("contaSexo").value = cliente.sexo || "MASCULINO";
            }
        }
    } catch (e) {}
}

async function excluirConta(id) {
    if (!confirm("Confirma a exclusão desta conta? (Permitido apenas para contas abertas sem pedidos)")) return;
    await api.delete(`/contas/${id}`);
    mostrarAlerta("Conta excluída com sucesso!");
    await carregarListaContas();
}


// 3. TELA DE REGISTRO DE ITENS EM CONTA (Em Memória até clicar em Salvar)

async function renderTelaLancarItem(contaId) {
    const conta = (await api.get(`/contas?num=${contaId}`))[0];
    const cardapio = (await api.get("/cardapio")).filter(i => i.ativo) || [];
    const itensBanco = await api.get(`/contas/${contaId}/itens`) || [];

    itemCardapioSelecionado = null;
    exclusoesPendentes = [];
    itensEmMemoria = itensBanco
        .filter(i => i.ativo === true && i.descricao !== "Entrada" && i.descricao !== "Gorjeta")
        .map(i => ({ ...i, persistido: true }));

    const datalistOptions = cardapio.map(i => 
        `<option value="${i.cod}">${i.descricao} - R$ ${Number(i.valor).toFixed(2)}</option>`
    ).join("");

    document.getElementById("appContent").innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="mb-0"><i class="bi bi-cart-plus"></i> Registro de Itens em Conta</h4>
            <button class="btn btn-outline-secondary" onclick="voltarDeLancarItem()">
                <i class="bi bi-arrow-left"></i> Voltar para Contas
            </button>
        </div>

        <!-- Dados da Conta e Formulário de Inserção -->
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom">Dados da Conta e Novo Lançamento</div>
            <div class="card-body">
                <div class="row g-3 mb-3 pb-3 border-bottom">
                    <div class="col-md-2">
                        <label class="form-label">Número*</label>
                        <input type="text" class="form-control bg-light" value="${conta.num}" readonly>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">CPF*</label>
                        <input type="text" class="form-control bg-light" value="${conta.cliente?.cpf || ""}" readonly>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Nome*</label>
                        <input type="text" class="form-control bg-light" value="${conta.cliente?.nome || ""}" readonly>
                    </div>
                </div>

                <form id="formLancarItem" class="row g-3">
                    <div class="col-md-2">
                        <label class="form-label">Código Item*</label>
                        <input type="number" list="listaCodigosCardapio" max="9999" class="form-control" 
                            id="lancCodigoItem" onchange="buscarItemCardapioPorCodigo()" required>
                        <datalist id="listaCodigosCardapio">${datalistOptions}</datalist>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Descrição*</label>
                        <input type="text" class="form-control bg-light" id="lancDescricaoItem" readonly required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Valor Unitário*</label>
                        <input type="text" class="form-control bg-light" id="lancValorUnitario" readonly required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Quantidade*</label>
                        <input type="number" min="1" max="99" value="1" class="form-control" id="lancQuantidade" required>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="button" class="btn btn-outline-dark w-100" onclick="buscarItemCardapioPorCodigo()">
                            Buscar Item
                        </button>
                    </div>

                    <div class="col-md-4">
                        <label class="form-label">Código Garçom* (4 dígitos)</label>
                        <input type="number" max="9999" class="form-control" id="lancCodigoGarcom" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Senha Garçom*</label>
                        <input type="password" class="form-control" id="lancSenhaGarcom" required>
                    </div>
                    <div class="col-md-4 d-flex align-items-end">
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-plus-circle"></i> Inserir
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Tabela de Itens na Conta -->
        <div class="card shadow-sm">
            <div class="card-header card-header-custom d-flex justify-content-between align-items-center">
                <span>Itens na Conta</span>
                <span id="badgePendencias" class="badge bg-warning text-dark d-none">Alterações não salvas</span>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Código</th>
                                <th>Descrição</th>
                                <th>Quantidade</th>
                                <th>Valor Unitário</th>
                                <th>Status</th>
                                <th>Comandos</th>
                            </tr>
                        </thead>
                        <tbody id="tabelaItensContaBody"></tbody>
                    </table>
                </div>
                <div class="text-end mt-3">
                    <button class="btn btn-success btn-lg" onclick="salvarLancamentoItens(${conta.num})">
                        <i class="bi bi-check-lg"></i> Salvar
                    </button>
                </div>
            </div>
        </div>
    `;

    renderTabelaItensDaConta(conta.num);

    document.getElementById("formLancarItem").addEventListener("submit", async (e) => {
        e.preventDefault();
        if (!itemCardapioSelecionado) {
            mostrarAlerta("Informe um código de item válido do cardápio.", "warning");
            return;
        }

        const codGarcom = parseInt(document.getElementById("lancCodigoGarcom").value);
        const senhaGarcom = document.getElementById("lancSenhaGarcom").value;

        // Subfluxo Verificar Senha de Garçom antes de adicionar na memória
        const usuarios = await api.get("/usuarios") || [];
        const garcomValido = usuarios.find(u => u.cod === codGarcom && u.senha === senhaGarcom && u.tipo === "GARCOM");
        if (!garcomValido) {
            mostrarAlerta("Código ou senha de Garçom inválidos!", "danger");
            return;
        }

        const quant = parseInt(document.getElementById("lancQuantidade").value);

        // Guarda na memória (só envia ao Spring Boot ao apertar Salvar)
        itensEmMemoria.push({
            persistido: false,
            itemDeCardapio: itemCardapioSelecionado,
            descricao: itemCardapioSelecionado.descricao,
            quant: quant,
            valor: itemCardapioSelecionado.valor,
            status: "AGUARDANDO SALVAR",
            payloadEnvio: {
                codigoItem: itemCardapioSelecionado.cod,
                quant: quant,
                garcom: {
                    cod: codGarcom,
                    senha: senhaGarcom
                }
            }
        });

        document.getElementById("lancCodigoItem").value = "";
        document.getElementById("lancDescricaoItem").value = "";
        document.getElementById("lancValorUnitario").value = "";
        document.getElementById("lancQuantidade").value = 1;
        itemCardapioSelecionado = null;

        mostrarAlerta("Item adicionado à lista em memória. Clique em 'Salvar' para confirmar!", "info");
        renderTabelaItensDaConta(conta.num);
    });
}

async function buscarItemCardapioPorCodigo() {
    const codigo = document.getElementById("lancCodigoItem").value;
    if (!codigo) return;
    try {
        const item = (await api.get(`/cardapio?cod=${codigo}`))[0];
        if (!item) throw new Error("Item não encontrado");
        itemCardapioSelecionado = item;
        document.getElementById("lancDescricaoItem").value = item.descricao;
        document.getElementById("lancValorUnitario").value = `R$ ${Number(item.valor).toFixed(2)}`;
    } catch (e) {
        itemCardapioSelecionado = null;
        document.getElementById("lancDescricaoItem").value = "";
        document.getElementById("lancValorUnitario").value = "";
    }
}

function renderTabelaItensDaConta(contaNum) {
    const tbody = document.getElementById("tabelaItensContaBody");
    const temPendencias = exclusoesPendentes.length > 0 || itensEmMemoria.some(i => !i.persistido);

    const badge = document.getElementById("badgePendencias");
    if (badge) badge.classList.toggle("d-none", !temPendencias);

    if (itensEmMemoria.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">Nenhum item lançado nesta conta.</td></tr>`;
        return;
    }

    tbody.innerHTML = itensEmMemoria.map((ic, index) => {
        const badgeStatus = ic.persistido
            ? `<span class="badge bg-info text-dark">${ic.status || "SOLICITADO"}</span>`
            : `<span class="badge bg-warning text-dark">Não salvo (Memória)</span>`;

        return `
            <tr class="${!ic.persistido ? "table-warning" : ""}">
                <td><strong>${ic.itemDeCardapio?.cod || "-"}</strong></td>
                <td>${ic.itemDeCardapio?.descricao || ic.descricao}</td>
                <td>${ic.quant}</td>
                <td>R$ ${Number(ic.valor).toFixed(2)}</td>
                <td>${badgeStatus}</td>
                <td>
                    <button class="btn btn-sm btn-danger" onclick="abrirModalExclusaoItem(${contaNum}, ${index})">
                        Excluir
                    </button>
                </td>
            </tr>
        `;
    }).join("");
}

// Modal de Autorização de Administrador para Excluir Item Lançado
function abrirModalExclusaoItem(contaNum, indexMemoria) {
    const itemAlvo = itensEmMemoria[indexMemoria];

    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalConfirmarExclusaoItem" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title"><i class="bi bi-shield-lock"></i> Confirmação de Exclusão de Item</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formConfirmarExclusaoItem">
                        <div class="modal-body">
                            <p class="small text-muted">A remoção de itens lançados exige autorização de um Administrador.</p>
                            <div class="mb-3">
                                <label class="form-label">Usuário Administrador*</label>
                                <input type="number" max="9999" class="form-control" id="adminUserItem" placeholder="ex: joaolimao" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Senha Administrador*</label>
                                <input type="password" maxlength="100" class="form-control" id="adminPassItem" required>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                            <button type="submit" class="btn btn-danger">Confirmar Exclusão</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById("modalConfirmarExclusaoItem"));
    modal.show();

    document.getElementById("formConfirmarExclusaoItem").addEventListener("submit", async (e) => {
        e.preventDefault();
        const codAdmin = Number(document.getElementById("adminUserItem").value);
        const senhaAdmin = document.getElementById("adminPassItem").value;

        // Valida credenciais do Administrador antes de remover da memória
        const usuarios = await api.get("/usuarios?nome=&cod=") || [];
        const adminValido = usuarios.find(u => u.cod === codAdmin && u.senha === senhaAdmin && u.tipo === "ADMINISTRADOR");
        
        if (!adminValido) {
            mostrarAlerta("Usuário ou senha de Administrador inválidos!", "danger");
            return;
        }

        // Se o item já existia no banco, agenda o DELETE para quando clicar em Salvar
        if (itemAlvo.persistido) {
            exclusoesPendentes.push({
                itemContaId: itemAlvo.id,
                payloadAdmin: {
                    cod: codAdmin,
                    senha: senhaAdmin
                }
            });
        }

        itensEmMemoria.splice(indexMemoria, 1);
        modal.hide();
        mostrarAlerta("Item removido da lista. Clique em 'Salvar' para confirmar!", "info");
        renderTabelaItensDaConta(contaNum);
    });
}

async function salvarLancamentoItens(contaNum) {
    const novosItens = itensEmMemoria.filter(i => !i.persistido);

    if (exclusoesPendentes.length === 0 && novosItens.length === 0) {
        mostrarAlerta("Nenhuma alteração pendente para salvar.", "info");
        await navegarPara("contas");
        return;
    }

    // 1. Envia exclusões confirmadas ao Spring Boot
    for (const exc of exclusoesPendentes) {
        await api.delete(`/contas/${contaNum}/itens/${exc.itemContaId}`, exc.payloadAdmin);
    }

    // 2. Envia novos itens inseridos ao Spring Boot
    for (const novo of novosItens) {
        await api.post(`/contas/${contaNum}/itens`, novo.payloadEnvio);
    }

    exclusoesPendentes = [];
    mostrarAlerta("Itens salvos e encaminhados para atendimento!");
    await navegarPara("contas");
}

function voltarDeLancarItem() {
    const temPendencias = exclusoesPendentes.length > 0 || itensEmMemoria.some(i => !i.persistido);
    if (temPendencias && !confirm("Existem itens inseridos ou excluídos que ainda não foram salvos. Deseja sair e descartar?")) {
        return;
    }
    navegarPara("contas");
}


// 4. TELA DE FECHAMENTO DE CONTA (Ingresso + Gorjeta + Pagamentos)

async function renderTelaFecharConta(contaId) {
    const resumo = await api.get(`/contas/${contaId}/fechamento`);
    const conta = (await api.get(`/contas?num=${contaId}`))[0];

    const valorTotal = Number(resumo.valorTotal || 0);
    const totalPagamentos = Number(resumo.totalPagamentos || 0);
    const restante = Math.max(0, valorTotal - totalPagamentos);
    const pagamentosConferem = Math.abs(valorTotal - totalPagamentos) < 0.01;

    const itensHtml = (resumo.itensFechamento || []).map(item => `
        <tr>
            <td><strong>${item.itemDeCardapio?.cod || "-"}</strong></td>
            <td>${item.descricao}</td>
            <td>${item.quant}</td>
            <td>R$ ${Number(item.valor).toFixed(2)}</td>
        </tr>
    `).join("");

    const pagamentosAtivos = (resumo.pagamentos || []).filter(p => p.ativo !== false);
    const pagamentosHtml = pagamentosAtivos.length > 0
        ? pagamentosAtivos.map(p => `
            <tr>
                <td>${p.forma}</td>
                <td>R$ ${Number(p.valor).toFixed(2)}</td>
                <td>
                    <button class="btn btn-sm btn-danger" onclick="abrirModalExclusaoPagamento(${contaId}, ${p.id})">
                        Excluir
                    </button>
                </td>
            </tr>
        `).join("")
        : `<tr><td colspan="3" class="text-center text-muted">Nenhum pagamento registrado.</td></tr>`;

    document.getElementById("appContent").innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="mb-0"><i class="bi bi-cash-coin"></i> Fechamento de Conta</h4>
            <button class="btn btn-outline-secondary" onclick="navegarPara('contas')">
                <i class="bi bi-arrow-left"></i> Voltar para Contas
            </button>
        </div>

        <!-- Resumo da Conta e Lançamento de Pagamento -->
        <div class="card shadow-sm mb-4">
            <div class="card-header card-header-custom">Resumo Financeiro e Registro de Pagamento</div>
            <div class="card-body">
                <div class="row g-3 mb-3">
                    <div class="col-md-2">
                        <label class="form-label">Número*</label>
                        <input type="text" class="form-control bg-light" value="${conta.num}" readonly>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">CPF*</label>
                        <input type="text" class="form-control bg-light" value="${conta.cliente?.cpf || ""}" readonly>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Nome*</label>
                        <input type="text" class="form-control bg-light" value="${conta.cliente?.nome || ""}" readonly>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label fw-bold">Valor Total*</label>
                        <input type="text" class="form-control bg-warning-subtle fw-bold" value="R$ ${valorTotal.toFixed(2)}" readonly>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label fw-bold">Total de Pagamentos*</label>
                        <input type="text" class="form-control bg-success-subtle fw-bold" value="R$ ${totalPagamentos.toFixed(2)}" readonly>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label fw-bold">Falta Pagar</label>
                        <input type="text" class="form-control bg-light fw-bold" value="R$ ${restante.toFixed(2)}" readonly>
                    </div>
                </div>

                <hr>

                <form id="formInserirPagamento" class="row g-3">
                    <div class="col-md-3">
                        <label class="form-label">Valor Pago (R$)*</label>
                        <input type="number" step="0.01" min="0.01" class="form-control" id="pagValor" 
                            value="${restante.toFixed(2)}" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Forma de Pagamento*</label>
                        <select class="form-select" id="pagForma" required>
                            <option value="CREDITO">Crédito</option>
                            <option value="DEBITO">Débito</option>
                            <option value="PIX">Pix</option>
                            <option value="ESPECIE">Espécie</option>
                            <option value="ENTREGA_ITENS">Entrega de Itens</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Código Garçom*</label>
                        <input type="number" max="9999" class="form-control" id="pagCodigoGarcom" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Senha Garçom*</label>
                        <input type="password" class="form-control" id="pagSenhaGarcom" required>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-plus-circle"></i> Inserir
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <div class="row g-4">
            <!-- Itens na Conta (incluindo Entrada e Gorjeta) -->
            <div class="col-md-6">
                <div class="card shadow-sm h-100">
                    <div class="card-header card-header-custom">Itens na Conta (com Entrada e Gorjeta)</div>
                    <div class="card-body table-responsive">
                        <table class="table table-sm table-striped">
                            <thead>
                                <tr>
                                    <th>Código</th>
                                    <th>Descrição</th>
                                    <th>Quant</th>
                                    <th>Valor</th>
                                </tr>
                            </thead>
                            <tbody>${itensHtml}</tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Tabela de Pagamentos Realizados -->
            <div class="col-md-6">
                <div class="card shadow-sm h-100">
                    <div class="card-header card-header-custom">Pagamentos</div>
                    <div class="card-body d-flex flex-column justify-content-between">
                        <div class="table-responsive">
                            <table class="table table-sm table-hover align-middle">
                                <thead>
                                    <tr>
                                        <th>Forma</th>
                                        <th>Valor</th>
                                        <th>Comandos</th>
                                    </tr>
                                </thead>
                                <tbody>${pagamentosHtml}</tbody>
                            </table>
                        </div>
                        <div>
                            <button class="btn btn-success btn-lg w-100 mt-3" 
                                onclick="concluirFechamentoConta(${contaId}, ${valorTotal}, ${totalPagamentos})"
                                ${!pagamentosConferem ? "disabled" : ""}>
                                <i class="bi bi-check2-circle"></i> Concluir Fechamento
                            </button>
                            ${!pagamentosConferem ? `<small class="text-danger d-block text-center mt-2">A soma dos pagamentos deve ser igual ao Valor Total para fechar a conta.</small>` : ""}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;

    document.getElementById("formInserirPagamento").addEventListener("submit", async (e) => {
        e.preventDefault();
        const payload = {
            valor: parseFloat(document.getElementById("pagValor").value),
            forma: document.getElementById("pagForma").value,
            garcom: {
                cod: parseInt(document.getElementById("pagCodigoGarcom").value),
                senha: document.getElementById("pagSenhaGarcom").value
            }
        };
        await api.post(`/contas/${contaId}/pagamentos`, payload);
        mostrarAlerta("Pagamento registrado com sucesso!");
        await renderTelaFecharConta(contaId);
    });
}

// Modal de Autorização de Administrador para Excluir Pagamento
function abrirModalExclusaoPagamento(contaId, pagamentoId) {
    document.getElementById("modalContainer").innerHTML = `
        <div class="modal fade" id="modalConfirmarExclusaoPag" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title"><i class="bi bi-shield-lock"></i> Confirmação de Exclusão de Pagamento</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <form id="formConfirmarExclusaoPag">
                        <div class="modal-body">
                            <p class="small text-muted">O estorno de pagamentos exige autorização de um Administrador.</p>
                            <div class="mb-3">
                                <label class="form-label">Usuário Administrador*</label>
                                <input type="text" maxlength="100" class="form-control" id="adminUserPag" placeholder="ex: joaolimao" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Senha Administrador*</label>
                                <input type="password" maxlength="100" class="form-control" id="adminPassPag" required>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                            <button type="submit" class="btn btn-danger">Confirmar</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    `;

    const modal = new bootstrap.Modal(document.getElementById("modalConfirmarExclusaoPag"));
    modal.show();

    document.getElementById("formConfirmarExclusaoPag").addEventListener("submit", async (e) => {
        e.preventDefault();
        const payload = {
            cod: document.getElementById("adminUserPag").value,
            senha: document.getElementById("adminPassPag").value
        };
        await api.delete(`/contas/${contaId}/pagamentos/${pagamentoId}`, payload);
        modal.hide();
        mostrarAlerta("Pagamento estornado com autorização do administrador!");
        await renderTelaFecharConta(contaId);
    });
}

async function concluirFechamentoConta(contaId, valorTotal, totalPagamentos) {
    if (Math.abs(valorTotal - totalPagamentos) >= 0.01) {
        mostrarAlerta("Erro: A soma dos pagamentos não confere com o Valor Total da conta!", "danger");
        return;
    }
    await api.post(`/contas/${contaId}/fechar`);
    mostrarAlerta("Conta fechada com sucesso!");
    await navegarPara("contas");
}
