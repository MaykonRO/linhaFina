function mostrarSenha() {
    var campo = document.getElementById('senha');
    var botao = document.getElementById('botaoSenha');
    if (campo.type === 'password') {
        campo.type = 'text';
        botao.textContent = 'Ocultar';
    } else {
        campo.type = 'password';
        botao.textContent = 'Mostrar';
    }
}

function confirmarExclusao() {
    return window.confirm('Deseja realmente excluir este registro?');
}

function filtrarClientes() {
    var termo = document.getElementById('buscaClientes').value.toLowerCase();
    var linhas = document.getElementById('tabelaClientes').tBodies[0].rows;
    for (var i = 0; i < linhas.length; i++) {
        var texto = linhas[i].textContent.toLowerCase();
        linhas[i].style.display = texto.indexOf(termo) >= 0 ? '' : 'none';
    }
}

function filtrarOrdens() {
    var termo = document.getElementById('buscaOrdens').value.toLowerCase();
    var status = document.getElementById('filtroStatus').value;
    var linhas = document.getElementById('tabelaOrdens').tBodies[0].rows;
    for (var i = 0; i < linhas.length; i++) {
        var texto = linhas[i].textContent.toLowerCase();
        var statusLinha = linhas[i].cells[6].textContent.trim();
        var textoEncontrado = texto.indexOf(termo) >= 0;
        var statusEncontrado = status === '' || statusLinha === status;
        linhas[i].style.display = textoEncontrado && statusEncontrado ? '' : 'none';
    }
}

function prepararFiltros() {
    var buscaClientes = document.getElementById('buscaClientes');
    if (buscaClientes !== null) {
        buscaClientes.addEventListener('input', filtrarClientes);
    }

    var buscaOrdens = document.getElementById('buscaOrdens');
    if (buscaOrdens !== null) {
        buscaOrdens.addEventListener('input', filtrarOrdens);
        document.getElementById('filtroStatus').addEventListener('change', filtrarOrdens);
    }
}

window.onload = prepararFiltros;
