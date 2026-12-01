const { execSync } = require('child_process')
const fs = require('fs')
const path = require('path')
const globalRoot = execSync('npm.cmd root -g', { encoding: 'utf8' }).trim()
const { chromium } = require(path.join(globalRoot, 'playwright-core'))

const URL = process.env.LF_E2E_URL || 'http://127.0.0.1:8090'
const arquivoResultado = process.env.LF_E2E_LAYOUT_RESULT_FILE || 'layout.json'
const paginas = ['/login', '/', '/cliente', '/clientes', '/ordem', '/ordens']
const larguras = [320, 390, 430, 768, 1024, 1440]
const relatorio = { medidas: [], axe: [], problemas: [] }

;(async () => {
  const browser = await chromium.launch({ channel: 'msedge', headless: true })
  try {
    const page = await browser.newPage()
    for (const caminho of paginas) {
      for (const largura of larguras) {
        await page.setViewportSize({ width: largura, height: 900 })
        await page.goto(`${URL}${caminho}`, { waitUntil: 'networkidle' })
        const medida = await page.evaluate(() => {
          const visivel = (el) => {
            const r = el.getBoundingClientRect()
            const s = getComputedStyle(el)
            return r.width > 0 && r.height > 0 && s.visibility !== 'hidden' && s.display !== 'none'
          }
          const dentroDeRolagem = (el) => {
            let atual = el.parentElement
            while (atual) {
              const overflow = getComputedStyle(atual).overflowX
              if (['auto', 'scroll', 'hidden'].includes(overflow)) return true
              atual = atual.parentElement
            }
            return false
          }
          const todos = Array.from(document.querySelectorAll('body *')).filter(visivel)
          const estouros = todos.filter((el) => {
            const r = el.getBoundingClientRect()
            return (r.right > innerWidth + 2 || r.left < -2) && !dentroDeRolagem(el)
          }).map((el) => ({ tag: el.tagName, classe: el.className, texto: el.textContent.trim().slice(0, 60) }))
          const cortados = todos.filter((el) => {
            const s = getComputedStyle(el)
            return el.scrollWidth > el.clientWidth + 6 && s.whiteSpace === 'nowrap' && s.textOverflow !== 'ellipsis' && !dentroDeRolagem(el)
          }).map((el) => ({ tag: el.tagName, classe: el.className, texto: el.textContent.trim().slice(0, 60) }))
          const clicaveis = Array.from(document.querySelectorAll('a, button')).filter(visivel)
          const sobreposicoes = []
          for (let i = 0; i < clicaveis.length; i++) {
            for (let j = i + 1; j < clicaveis.length; j++) {
              const a = clicaveis[i]
              const b = clicaveis[j]
              if (a.contains(b) || b.contains(a)) continue
              const ra = a.getBoundingClientRect()
              const rb = b.getBoundingClientRect()
              const largura = Math.min(ra.right, rb.right) - Math.max(ra.left, rb.left)
              const altura = Math.min(ra.bottom, rb.bottom) - Math.max(ra.top, rb.top)
              if (largura > 0 && altura > 0 && largura * altura > 24) {
                sobreposicoes.push({
                  a: a.textContent.trim(),
                  b: b.textContent.trim(),
                  area: largura * altura,
                  aRect: { x: ra.x, y: ra.y, largura: ra.width, altura: ra.height },
                  bRect: { x: rb.x, y: rb.y, largura: rb.width, altura: rb.height },
                })
              }
            }
          }
          const toquesPequenos = innerWidth <= 430 ? clicaveis.filter((el) => el.getBoundingClientRect().height < 32)
            .map((el) => ({ tag: el.tagName, classe: el.className, texto: el.textContent.trim(), altura: el.getBoundingClientRect().height })) : []
          return {
            overflowDocumento: document.documentElement.scrollWidth - document.documentElement.clientWidth,
            estouros,
            cortados,
            sobreposicoes,
            toquesPequenos,
            focoVisivel: Array.from(document.styleSheets).some((folha) => {
              try { return Array.from(folha.cssRules).some((regra) => regra.selectorText && regra.selectorText.includes(':focus-visible')) } catch { return false }
            }),
          }
        })
        const item = { pagina: caminho, largura, ...medida }
        relatorio.medidas.push(item)
        if (medida.overflowDocumento !== 0 || medida.estouros.length || medida.cortados.length || medida.sobreposicoes.length || medida.toquesPequenos.length || !medida.focoVisivel) {
          relatorio.problemas.push(item)
        }
      }
      await page.setViewportSize({ width: 390, height: 844 })
      await page.goto(`${URL}${caminho}`, { waitUntil: 'networkidle' })
      await page.addScriptTag({ path: path.join(globalRoot, 'axe-core', 'axe.min.js') })
      const axe = await page.evaluate(async () => window.axe.run(document, { resultTypes: ['violations'] }))
      const violacoes = axe.violations.map((v) => ({ id: v.id, impacto: v.impact, nos: v.nodes.length, alvos: v.nodes.map((n) => n.target) }))
      relatorio.axe.push({ pagina: caminho, largura: 390, violacoes })
      if (violacoes.length) relatorio.problemas.push({ pagina: caminho, axe: violacoes })
    }
  } finally {
    await browser.close()
    relatorio.sucesso = relatorio.problemas.length === 0
    fs.writeFileSync(path.resolve(__dirname, '../../docs/validacao', arquivoResultado), JSON.stringify(relatorio, null, 2))
    console.log(JSON.stringify({ sucesso: relatorio.sucesso, medidas: relatorio.medidas.length, problemas: relatorio.problemas }, null, 2))
    if (!relatorio.sucesso) process.exitCode = 1
  }
})().catch((erro) => { console.error(erro); process.exit(1) })
