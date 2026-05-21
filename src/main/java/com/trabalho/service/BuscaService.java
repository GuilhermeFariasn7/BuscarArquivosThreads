package com.trabalho.service;

import com.trabalho.dto.ResultadoBuscaDTO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
public class BuscaService {

    private static final String PASTA_DATASET_G =
            "C:/Users/lab102a/Documents/BuscarArquivosThreads-main/dataset_g";

    private static final String PASTA_DATASET_P =
            "C:/Users/lab102a/Documents/BuscarArquivosThreads-main/dataset_p";

    private final Map<String, Long> ultimoTempoSerial =
            new ConcurrentHashMap<>();

    public ResultadoBuscaDTO buscarSemParalelismo(
            String termo,
            String dataset,
            String formaBusca
    ) {

        return executarBusca(
                termo,
                dataset,
                false,
                "contains",
                formaBusca
        );
    }

    public ResultadoBuscaDTO buscarParalelismo(
            String termo,
            String dataset,
            String formaBusca
    ) {

        return executarBusca(
                termo,
                dataset,
                true,
                "contains",
                formaBusca
        );
    }

    public ResultadoBuscaDTO buscarRegex(
            String termo,
            String dataset,
            String formaBusca
    ) {

        return executarBusca(
                termo,
                dataset,
                true,
                "regex",
                formaBusca
        );
    }

    public ResultadoBuscaDTO buscarBoyerMoore(
            String termo,
            String dataset,
            String formaBusca
    ) {

        return executarBusca(
                termo,
                dataset,
                true,
                "boyer",
                formaBusca
        );
    }

    private ResultadoBuscaDTO executarBusca(
            String termo,
            String dataset,
            boolean paralelo,
            String algoritmo,
            String formaBusca
    ) {

        List<Path> pastas = resolverPastas(dataset);

        List<Map<String, String>> resultados =
                paralelo
                        ? Collections.synchronizedList(new ArrayList<>())
                        : new ArrayList<>();

        AtomicInteger totalArquivos =
                new AtomicInteger();

        Pattern regexPattern =
                algoritmo.equals("regex")
                        ? Pattern.compile(
                                termo,
                                Pattern.CASE_INSENSITIVE
                        )
                        : null;

        String termoBusca =
                termo.toLowerCase().trim();

        long inicio =
                System.currentTimeMillis();

        if (paralelo) {

            executarComParallelStream(
                    pastas,
                    termoBusca,
                    resultados,
                    totalArquivos,
                    algoritmo,
                    regexPattern,
                    formaBusca
            );

        } else {

            executarSerial(
                    pastas,
                    termoBusca,
                    resultados,
                    totalArquivos,
                    algoritmo,
                    regexPattern,
                    formaBusca
            );
        }

        long fim =
                System.currentTimeMillis();

        long tempoExecucao =
                fim - inicio;

        double speedup = 1.0;

        if (!paralelo) {

            ultimoTempoSerial.put(
                    dataset,
                    tempoExecucao
            );

        } else {

            Long tSerial =
                    ultimoTempoSerial.get(dataset);

            if (tSerial != null &&
                    tSerial > 0 &&
                    tempoExecucao > 0) {

                speedup =
                        (double) tSerial / tempoExecucao;
            }
        }

        double velocidade =
                tempoExecucao > 0
                        ? totalArquivos.get() / (tempoExecucao / 1000.0)
                        : totalArquivos.get();

        return new ResultadoBuscaDTO(
                resultados,
                tempoExecucao,
                totalArquivos.get(),
                resultados.size(),
                velocidade,
                speedup,
                algoritmo,
                paralelo
        );
    }

    private void executarSerial(
            List<Path> pastas,
            String termoBusca,
            List<Map<String, String>> resultados,
            AtomicInteger totalArquivos,
            String algoritmo,
            Pattern regexPattern,
            String formaBusca
    ) {

        for (Path pasta : pastas) {

            try (Stream<Path> paths = Files.walk(pasta)) {

                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".txt"))
                        .forEach(path -> {

                            totalArquivos.incrementAndGet();

                            processarArquivo(
                                    path,
                                    termoBusca,
                                    resultados,
                                    algoritmo,
                                    regexPattern,
                                    formaBusca
                            );
                        });

            } catch (IOException e) {

                e.printStackTrace();
            }
        }
    }

    private void executarComParallelStream(
            List<Path> pastas,
            String termoBusca,
            List<Map<String, String>> resultados,
            AtomicInteger totalArquivos,
            String algoritmo,
            Pattern regexPattern,
            String formaBusca
    ) {

        for (Path pasta : pastas) {

            try (Stream<Path> paths = Files.walk(pasta)) {

                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".txt"))
                        .parallel()
                        .forEach(path -> {

                            totalArquivos.incrementAndGet();

                            processarArquivo(
                                    path,
                                    termoBusca,
                                    resultados,
                                    algoritmo,
                                    regexPattern,
                                    formaBusca
                            );
                        });

            } catch (IOException e) {

                e.printStackTrace();
            }
        }
    }

    private void processarArquivo(
            Path path,
            String termoBusca,
            List<Map<String, String>> resultados,
            String algoritmo,
            Pattern regexPattern,
            String formaBusca
    ) {

        try {

            List<String> linhas =
                    Files.readAllLines(path);

            switch (formaBusca.toLowerCase()) {

                case "c":

                    buscaFimInicio(
                            linhas,
                            path,
                            termoBusca,
                            resultados,
                            algoritmo,
                            regexPattern
                    );

                    break;

                case "m":

                    buscaCentro(
                            linhas,
                            path,
                            termoBusca,
                            resultados,
                            algoritmo,
                            regexPattern
                    );

                    break;

                default:

                    buscaInicioFim(
                            linhas,
                            path,
                            termoBusca,
                            resultados,
                            algoritmo,
                            regexPattern
                    );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private void buscaInicioFim(
            List<String> linhas,
            Path path,
            String termoBusca,
            List<Map<String, String>> resultados,
            String algoritmo,
            Pattern regexPattern
    ) {

        for (int i = 0; i < linhas.size(); i++) {

            boolean encontrou =
                    verificarLinha(
                            linhas.get(i),
                            i,
                            path,
                            termoBusca,
                            resultados,
                            algoritmo,
                            regexPattern
                    );

            if (encontrou) {

                break;
            }
        }
    }

    private void buscaFimInicio(
            List<String> linhas,
            Path path,
            String termoBusca,
            List<Map<String, String>> resultados,
            String algoritmo,
            Pattern regexPattern
    ) {

        for (int i = linhas.size() - 1; i >= 0; i--) {

            boolean encontrou =
                    verificarLinha(
                            linhas.get(i),
                            i,
                            path,
                            termoBusca,
                            resultados,
                            algoritmo,
                            regexPattern
                    );

            if (encontrou) {

                break;
            }
        }
    }

    private void buscaCentro(
            List<String> linhas,
            Path path,
            String termoBusca,
            List<Map<String, String>> resultados,
            String algoritmo,
            Pattern regexPattern
    ) {

        int meio =
                linhas.size() / 2;

        boolean encontrouCentro =
                verificarLinha(
                        linhas.get(meio),
                        meio,
                        path,
                        termoBusca,
                        resultados,
                        algoritmo,
                        regexPattern
                );

        if (encontrouCentro) {

            return;
        }

        for (int offset = 1; offset <= meio; offset++) {

            int esquerda =
                    meio - offset;

            int direita =
                    meio + offset;

            if (esquerda >= 0) {

                boolean encontrouEsquerda =
                        verificarLinha(
                                linhas.get(esquerda),
                                esquerda,
                                path,
                                termoBusca,
                                resultados,
                                algoritmo,
                                regexPattern
                        );

                if (encontrouEsquerda) {

                    return;
                }
            }

            if (direita < linhas.size()) {

                boolean encontrouDireita =
                        verificarLinha(
                                linhas.get(direita),
                                direita,
                                path,
                                termoBusca,
                                resultados,
                                algoritmo,
                                regexPattern
                        );

                if (encontrouDireita) {

                    return;
                }
            }
        }
    }

    private boolean verificarLinha(
            String linha,
            int i,
            Path path,
            String termoBusca,
            List<Map<String, String>> resultados,
            String algoritmo,
            Pattern regexPattern
    ) {

        boolean encontrou = switch (algoritmo) {

            case "regex" -> buscaRegex(
                    linha,
                    regexPattern
            );

            case "boyer" -> boyerMooreContains(
                    linha.toLowerCase(),
                    termoBusca
            );

            default -> linha.toLowerCase()
                    .equals(termoBusca);
        };

        if (encontrou) {

            Map<String, String> item =
                    new HashMap<>();

            item.put(
                    "nome",
                    path.getFileName().toString()
            );

            item.put(
                    "caminho",
                    path.toString()
            );

            item.put(
                    "linhaNumero",
                    String.valueOf(i + 1)
            );

            item.put(
                    "conteudoLinha",
                    linha.trim()
            );

            item.put(
                    "thread",
                    Thread.currentThread().getName()
            );

            item.put(
                    "algoritmo",
                    algoritmo.toUpperCase()
            );

            resultados.add(item);

            return true;
        }

        return false;
    }

    private boolean buscaRegex(
            String texto,
            Pattern pattern
    ) {

        Matcher matcher =
                pattern.matcher(texto);

        return matcher.find();
    }

    private boolean boyerMooreContains(
            String texto,
            String padrao
    ) {

        int n = texto.length();

        int m = padrao.length();

        if (m == 0) return true;

        if (m > n) return false;

        int[] ultimo =
                new int[256];

        Arrays.fill(ultimo, -1);

        for (int i = 0; i < m; i++) {

            ultimo[padrao.charAt(i)] = i;
        }

        int i = m - 1;

        int j = m - 1;

        do {

            if (padrao.charAt(j) == texto.charAt(i)) {

                if (j == 0) return true;

                i--;

                j--;

            } else {

                int salto =
                        ultimo[texto.charAt(i)];

                i = i + m - Math.min(j, 1 + salto);

                j = m - 1;
            }

        } while (i < n);

        return false;
    }

    private List<Path> resolverPastas(
            String dataset
    ) {

        return switch (dataset.toLowerCase()) {

            case "g" -> List.of(
                    Paths.get(PASTA_DATASET_G)
            );

            case "p" -> List.of(
                    Paths.get(PASTA_DATASET_P)
            );

            default -> List.of(
                    Paths.get(PASTA_DATASET_G),
                    Paths.get(PASTA_DATASET_P)
            );
        };
    }
}