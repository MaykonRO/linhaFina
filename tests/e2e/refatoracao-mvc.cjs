const { execSync, execFileSync } = require('child_process')
const fs = require('fs')
const path = require('path')
const globalRoot = execSync('npm.cmd root -g', { encoding: 'utf8' }).trim()
const { chromium } = require(path.join(globalRoot, 'playwright-core'))

const envLocal = path.resolve(__dirname, '../../backend/.env')
if (fs.existsSync(envLocal)) {
  for (const linha of fs.readFileSync(envLocal, 'utf8').split(/\r?\n/)) {
    const indice = linha.indexOf('=')
    if (indice > 0 && !process.env[linha.slice(0, indice)]) {
      process.env[linha.slice(0, indice)] = linha.slice(indice + 1).trim()
    }
  }
}
if (!process.env.PGPASSWORD && process.env.DB_PASSWORD) process.env.PGPASSWORD = process.env.DB_PASSWORD
const adminEmail = process.env.LF_E2E_ADMIN_EMAIL
const adminPassword = process.env.LF_E2E_ADMIN_PASSWORD
if (!adminEmail || !adminPassword) throw new Error('Defina LF_E2E_ADMIN_EMAIL e LF_E2E_ADMIN_PASSWORD no ambiente.')

const URL = process.env.LF_E2E_URL || 'http://127.0.0.1:8080'
const sufixo = Date.now().toString()
const nome = `Cliente MVC ${sufixo}`
const nomeEditado = `${nome} Editado`
const email = `mvc-${sufixo}@teste.local`
const descricao = `Corte e barba ${sufixo}`
const descricaoEditada = `${descricao} atualizado`
const evidencias = path.resolve(__dirname, '../../docs/validacao')
const arquivoResultado = process.env.LF_E2E_RESULT_FILE || 'resultado-e2e.json'
const resultado = {
  fluxos: [],
  consoleErrors: [],
  pageErrors: [],
  respostasErro: [],
  axe: [],
  viewports: [],
  screenshots: [],
}

function limparDadosDeTeste() {
  if (!process.env.PGPASSWORD) return
  const psql = path.resolve(__dirname, '../../.tools/postgresql/pgsql/bin/psql.exe')
  const sql = `DELETE FROM ordens_servico WHERE cliente_id IN (SELECT id FROM clientes WHERE email = '${email}'); DELETE FROM clientes WHERE email = '${email}';`
  const host = process.env.DB_HOST || '127.0.0.1'
  const port = process.env.DB_PORT || '5432'
  const database = process.env.DB_NAME || 'linhafina'
  const user = process.env.DB_USER || 'linhafina'
  execFileSync(psql, ['-h', host, '-p', port, '-U', user, '-d', database, '-v', 'ON_ERROR_STOP=1', '-c', sql], {
    env: process.env,
    stdio: 'ignore',
  })
}

async function navegar(page, caminho) {
  await page.goto(`${URL}${caminho}`, { waitUntil: 'networkidle' })
}

async function clicarClientes(page) {
  await page.getByRole('link', { name: 'Ver clientes', exact: true }).click()
  await page.waitForLoadState('networkidle')
}

async function clicarOrdens(page) {
  await page.getByRole('link', { name: 'Ver ordens', exact: true }).click()
  await page.waitForLoadState('networkidle')
}

async function verificarViewport(page, largura, altura, rotulo) {
  await page.setViewportSize({ width: largura, height: altura })
  await page.waitForFunction(() => document.documentElement.scrollWidth <= window.innerWidth + 1)
  resultado.viewports.push(`${rotulo}:${largura}x${altura}`)
}

async function capturar(page, arquivo) {
  await page.screenshot({ path: path.join(evidencias, arquivo), fullPage: true })
  resultado.screenshots.push(arquivo)
}

async function auditarAcessibilidade(page, nomePagina) {
  await page.addScriptTag({ path: path.join(globalRoot, 'axe-core', 'axe.min.js') })
  const auditoria = await page.evaluate(async () => window.axe.run(document, { resultTypes: ['violations'] }))
  const violacoes = auditoria.violations.map((v) => ({
    id: v.id,
    impacto: v.impact,
    nos: v.nodes.length,
    detalhes: v.nodes.map((n) => ({ alvo: n.target, resumo: n.failureSummary })),
  }))
  resultado.axe.push({ pagina: nomePagina, violacoes })
}

async function confirmarExclusao(page, linha) {
  page.once('dialog', (dialog) => dialog.accept())
  await linha.getByRole('button', { name: 'Excluir', exact: true }).click()
  await page.waitForLoadState('networkidle')
}

;(async () => {
  fs.mkdirSync(evidencias, { recursive: true })
  limparDadosDeTeste()
  const browser = await chromium.launch({ channel: 'msedge', headless: true })
  const context = await browser.newContext({ viewport: { width: 1440, height: 900 } })
  try {
    const page = await context.newPage()
    page.on('console', (m) => { if (m.type() === 'error') resultado.consoleErrors.push(m.text()) })
    page.on('pageerror', (e) => resultado.pageErrors.push(String(e)))
    page.on('response', (r) => { if (r.status() >= 400) resultado.respostasErro.push(`${r.status()} ${r.url()}`) })

    await navegar(page, '/login')
    await page.getByRole('heading', { name: 'Entrar na barbearia' }).waitFor()
    await page.locator('form').first().waitFor()
    await capturar(page, 'login-desktop.png')
    await auditarAcessibilidade(page, 'login-desktop')
    await verificarViewport(page, 390, 844, 'login-mobile')
    await capturar(page, 'login-mobile.png')
    await verificarViewport(page, 1440, 900, 'login-desktop')

    await page.getByLabel('E-mail', { exact: true }).fill(adminEmail)
    await page.getByLabel('Senha', { exact: true }).fill('senha-incorreta')
    await page.getByRole('button', { name: 'Mostrar', exact: true }).click()
    if (await page.locator('#senha').getAttribute('type') !== 'text') throw new Error('Mostrar senha não funcionou')
    await page.getByRole('button', { name: 'Entrar', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('E-mail ou senha inválidos.', { exact: true }).waitFor()
    resultado.fluxos.push('login-invalido-e-mostrar-senha')

    await page.getByLabel('Senha', { exact: true }).fill(adminPassword)
    await page.getByRole('button', { name: 'Entrar', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByRole('heading', { name: 'Boas-vindas ao Linha Fina!' }).waitFor()
    await page.locator('.header-usuario').waitFor()
    resultado.fluxos.push('login-valido')

    await page.getByRole('link', { name: 'Gerenciar clientes', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByRole('link', { name: 'Novo cliente', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByLabel('Nome completo').fill(nome)
    await page.getByLabel('Telefone', { exact: true }).fill('(11) 91234-5678')
    await page.getByLabel('E-mail', { exact: true }).fill(email)
    await page.getByRole('button', { name: 'Salvar cliente', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('Cliente cadastrado com sucesso.', { exact: true }).waitFor()
    await clicarClientes(page)
    let linhaCliente = page.locator('#tabelaClientes tbody tr').filter({ hasText: nome }).first()
    await linhaCliente.waitFor()
    resultado.fluxos.push('cliente-criar-e-listar')

    await page.locator('#buscaClientes').fill(sufixo)
    await page.waitForFunction(() => {
      const linhas = Array.from(document.querySelectorAll('#tabelaClientes tbody tr'))
      return linhas.filter((linha) => getComputedStyle(linha).display !== 'none').length === 1
    })
    resultado.fluxos.push('cliente-filtro-javascript')

    await linhaCliente.getByRole('button', { name: 'Editar', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByLabel('Nome completo').fill(nomeEditado)
    await page.getByLabel('Telefone', { exact: true }).fill('(11) 99876-5432')
    await page.getByRole('button', { name: 'Salvar cliente', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('Cliente atualizado com sucesso.', { exact: true }).waitFor()
    await clicarClientes(page)
    linhaCliente = page.locator('#tabelaClientes tbody tr').filter({ hasText: nomeEditado }).first()
    await linhaCliente.waitFor()
    if (!(await linhaCliente.textContent()).includes('99876-5432')) throw new Error('Telefone não foi atualizado')
    resultado.fluxos.push('cliente-atualizar')

    await navegar(page, '/ordem')
    await page.getByLabel('Cliente', { exact: true }).selectOption({ label: nomeEditado })
    await page.getByLabel('Descrição do serviço').fill(descricao)
    await page.getByLabel('Valor em reais').fill('125.50')
    await page.getByLabel('Data de entrada').fill('2026-12-10')
    await page.getByLabel('Previsão de entrega').fill('2026-12-01')
    await page.getByRole('button', { name: 'Salvar OS', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('A entrega não pode ser anterior à entrada.', { exact: true }).waitFor()
    resultado.fluxos.push('ordem-validacao-datas')

    await page.getByLabel('Data de entrada').fill('2026-12-01')
    await page.getByLabel('Previsão de entrega').fill('2026-12-05')
    await page.getByRole('button', { name: 'Salvar OS', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('Ordem de serviço cadastrada com sucesso.', { exact: true }).waitFor()
    await clicarOrdens(page)
    let linhaOrdem = page.locator('#tabelaOrdens tbody tr').filter({ hasText: descricao }).first()
    await linhaOrdem.waitFor()
    if (!/OS-\d{6}/.test(await linhaOrdem.textContent())) throw new Error('Código da OS não foi gerado')
    resultado.fluxos.push('ordem-criar-e-listar')

    await page.locator('#filtroStatus').selectOption('Pendente')
    await page.waitForFunction(() => {
      const linhas = Array.from(document.querySelectorAll('#tabelaOrdens tbody tr'))
      return linhas.filter((linha) => getComputedStyle(linha).display !== 'none').length === 1
    })
    resultado.fluxos.push('ordem-filtro-status-javascript')
    await capturar(page, 'ordens-desktop.png')
    await auditarAcessibilidade(page, 'ordens-desktop')
    await verificarViewport(page, 390, 844, 'ordens-mobile')
    await capturar(page, 'ordens-mobile.png')
    await verificarViewport(page, 1440, 900, 'ordens-desktop')

    await linhaOrdem.getByRole('button', { name: 'Editar', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByLabel('Descrição do serviço').fill(descricaoEditada)
    await page.getByLabel('Valor em reais').fill('150.75')
    await page.getByLabel('Status', { exact: true }).selectOption('CONCLUIDA')
    await page.getByRole('button', { name: 'Salvar OS', exact: true }).click()
    await page.waitForLoadState('networkidle')
    await page.getByText('Ordem de serviço atualizada com sucesso.', { exact: true }).waitFor()
    await clicarOrdens(page)
    linhaOrdem = page.locator('#tabelaOrdens tbody tr').filter({ hasText: descricaoEditada }).first()
    await linhaOrdem.waitFor()
    const textoOrdem = await linhaOrdem.textContent()
    if (!textoOrdem.includes('150.75') || !textoOrdem.includes('Concluída')) throw new Error('OS não foi atualizada corretamente')
    resultado.fluxos.push('ordem-atualizar')

    await navegar(page, '/clientes')
    linhaCliente = page.locator('#tabelaClientes tbody tr').filter({ hasText: nomeEditado }).first()
    await confirmarExclusao(page, linhaCliente)
    await page.getByText('O cliente possui ordens de serviço e não pode ser excluído.', { exact: true }).waitFor()
    await page.locator('#tabelaClientes tbody tr').filter({ hasText: nomeEditado }).first().waitFor()
    resultado.fluxos.push('cliente-exclusao-bloqueada-por-vinculo')

    await navegar(page, '/ordens')
    linhaOrdem = page.locator('#tabelaOrdens tbody tr').filter({ hasText: descricaoEditada }).first()
    await confirmarExclusao(page, linhaOrdem)
    await page.getByText('Ordem de serviço excluída com sucesso.', { exact: true }).waitFor()
    if (await page.locator('#tabelaOrdens tbody tr').filter({ hasText: descricaoEditada }).count()) throw new Error('OS continua listada após exclusão')
    resultado.fluxos.push('ordem-excluir')

    await navegar(page, '/clientes')
    linhaCliente = page.locator('#tabelaClientes tbody tr').filter({ hasText: nomeEditado }).first()
    await confirmarExclusao(page, linhaCliente)
    await page.getByText('Cliente excluído com sucesso.', { exact: true }).waitFor()
    if (await page.locator('#tabelaClientes tbody tr').filter({ hasText: nomeEditado }).count()) throw new Error('Cliente continua listado após exclusão')
    resultado.fluxos.push('cliente-excluir')

    if (resultado.consoleErrors.length || resultado.pageErrors.length || resultado.respostasErro.length) {
      throw new Error('Foram encontrados erros de console, página ou respostas HTTP')
    }
    resultado.sucesso = true
  } catch (erro) {
    resultado.sucesso = false
    resultado.erro = String(erro.stack || erro)
    console.error(resultado.erro)
    process.exitCode = 1
  } finally {
    await browser.close()
    limparDadosDeTeste()
    fs.writeFileSync(path.join(evidencias, arquivoResultado), JSON.stringify(resultado, null, 2))
    console.log(JSON.stringify(resultado, null, 2))
  }
})().catch((erro) => {
  console.error(erro)
  process.exit(1)
})
