package com.trabalho.dto;

import java.util.List;
import java.util.Map;

public class ResultadoBuscaDTO {

    private List<Map<String, String>> resultados;

    private long tempoExecucao;

    private int totalArquivos;

    private int totalOcorrencias;

    private double velocidadeArquivosPorSegundo;

    private double speedup;

    private String algoritmo;

    private boolean paralelo;

    public ResultadoBuscaDTO(
            List<Map<String, String>> resultados,
            long tempoExecucao,
            int totalArquivos,
            int totalOcorrencias,
            double velocidadeArquivosPorSegundo,
            double speedup,
            String algoritmo,
            boolean paralelo
    ) {

        this.resultados = resultados;
        this.tempoExecucao = tempoExecucao;
        this.totalArquivos = totalArquivos;
        this.totalOcorrencias = totalOcorrencias;
        this.velocidadeArquivosPorSegundo =
                velocidadeArquivosPorSegundo;
        this.speedup = speedup;
        this.algoritmo = algoritmo;
        this.paralelo = paralelo;
    }

    public List<Map<String, String>> getResultados() {
        return resultados;
    }

    public long getTempoExecucao() {
        return tempoExecucao;
    }

    public int getTotalArquivos() {
        return totalArquivos;
    }

    public int getTotalOcorrencias() {
        return totalOcorrencias;
    }

    public double getVelocidadeArquivosPorSegundo() {
        return velocidadeArquivosPorSegundo;
    }

    public double getSpeedup() {
        return speedup;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public boolean isParalelo() {
        return paralelo;
    }
}