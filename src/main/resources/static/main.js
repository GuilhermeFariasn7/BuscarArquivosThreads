const btnSerial =
    document.getElementById("searchSerial");

const btnParallel =
    document.getElementById("searchParallel");

/*const btnRegex =
    document.getElementById("searchRegex");

const btnBoyer =
    document.getElementById("searchBoyer");*/

const input =
    document.getElementById("searchInput");

const datasetSelect =
    document.getElementById("datasetSelect");

const formaBuscaSelect =
    document.getElementById("formBuscaSelect");

const resultsList =
    document.getElementById("resultsList");

const emptyState =
    document.getElementById("emptyState");

const totalFiles =
    document.getElementById("totalFiles");

const totalMatches =
    document.getElementById("totalMatches");

const executionTime =
    document.getElementById("executionTime");

const speedup =
    document.getElementById("speedup");

const speed =
    document.getElementById("speed");


btnSerial.addEventListener("click", () => {
    buscar("semparalelismo");
});

btnParallel.addEventListener("click", () => {
    buscar("paralelismo");
});

/*btnRegex.addEventListener("click", () => {
    buscar("regex");
});

btnBoyer.addEventListener("click", () => {
    buscar("boyer");
});*/

input.addEventListener("keypress", (e) => {

    if (e.key === "Enter") {

        buscar("semparalelismo");
    }
});

async function buscar(tipo) {

    const termo =
        input.value.trim();

    const dataset =
        datasetSelect.value;

    const formaBusca =
        formaBuscaSelect.value;

    if (!termo) {

        alert(
            "Digite algo para pesquisar"
        );

        return;
    }

    if (termo.length < 3) {

        alert(
            "Permitido pesquisar apenas termos com mais de 2 caracteres"
        );

        return;
    }

    iniciarLoading();

    try {

        const response =
            await fetch(
                `/buscar/${tipo}?termo=${encodeURIComponent(termo)}&dataset=${dataset}&formaBusca=${formaBusca}`
            );

        if (!response.ok) {

            throw new Error(
                "Erro ao buscar dados"
            );
        }

        const dados =
            await response.json();

        preencherMetricas(dados);

        renderizarResultados(
            dados.resultados || []
        );

    } catch (erro) {

        console.error(erro);

        finalizarLoading();

        resultsList.innerHTML = `

            <div class="alert alert-danger">

                Erro ao realizar busca.

            </div>
        `;
    }
}

function preencherMetricas(dados) {

    totalFiles.innerText =
        dados.totalArquivos || 0;

    totalMatches.innerText =
        dados.totalOcorrencias || 0;

    executionTime.innerText =
        (dados.tempoExecucao || 0) + " ms";

    speedup.innerText =
        ((dados.speedup || 0))
            .toFixed(2) + "x";

    speed.innerText =
        ((dados.velocidadeArquivosPorSegundo || 0))
            .toFixed(2);
}

function renderizarResultados(resultados) {

    finalizarLoading();

    resultsList.innerHTML = "";

    if (resultados.length === 0) {

        resultsList.innerHTML = `

            <div class="alert alert-warning">

                Nenhum resultado encontrado.

            </div>
        `;

        return;
    }

    resultados.forEach(item => {

        const html = `

            <div class="result-item">

                <div class="result-header">

                    <div class="result-file">

                        <i class="fas fa-file-alt"></i>

                        ${item.nome}

                    </div>

                    <span class="badge-match">

                        MATCH

                    </span>

                </div>

                <div class="result-path">

                    ${item.caminho}

                </div>

                <div class="result-line">

                    <div class="line-info">

                        <strong>
                            Linha:
                        </strong>

                        ${item.linhaNumero}

                    </div>

                    <div class="content-info">

                        <strong>
                            Conteúdo:
                        </strong>

                        <span>
                            ${item.conteudoLinha}
                        </span>

                    </div>

                </div>

                <div class="result-thread">

                    <span>

                        <strong>
                            Thread:
                        </strong>

                        ${item.thread}

                    </span>

                    <span>

                        <strong>
                            Algoritmo:
                        </strong>

                        ${item.algoritmo}

                    </span>

                </div>

            </div>
        `;

        resultsList.innerHTML += html;
    });
}

function iniciarLoading() {

    emptyState.style.display =
        "none";

    resultsList.innerHTML = "";

    desabilitarBotoes(true);
}

function finalizarLoading() {

    desabilitarBotoes(false);
}

function desabilitarBotoes(status) {

    btnSerial.disabled =
        status;

    btnParallel.disabled =
        status;

    /*btnRegex.disabled =
        status;

    btnBoyer.disabled =
        status;*/
}

function limparResultados() {

    emptyState.style.display =
        "none";

    resultsList.innerHTML = "";
}