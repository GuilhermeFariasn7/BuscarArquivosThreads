package com.trabalho.controller;

import com.trabalho.dto.ResultadoBuscaDTO;
import com.trabalho.service.BuscaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/buscar")
public class BuscaController {

    private final BuscaService buscaService;

    public BuscaController(
            BuscaService buscaService
    ) {

        this.buscaService =
                buscaService;
    }

    @GetMapping("/")
    public String home() {

        return "index";
    }

    @ResponseBody
    @GetMapping("/semparalelismo")
    public ResultadoBuscaDTO buscaSemParalelismo(

            @RequestParam String termo,

            @RequestParam(
                    defaultValue = "all"
            )
            String dataset,

            @RequestParam(
                    defaultValue = "d"
            )
            String formaBusca
    ) {

        return buscaService
                .buscarSemParalelismo(
                        termo,
                        dataset,
                        formaBusca
                );
    }

    @ResponseBody
    @GetMapping("/paralelismo")
    public ResultadoBuscaDTO buscaParalelismo(

            @RequestParam String termo,

            @RequestParam(
                    defaultValue = "all"
            )
            String dataset,

            @RequestParam(
                    defaultValue = "d"
            )
            String formaBusca
    ) {

        return buscaService
                .buscarParalelismo(
                        termo,
                        dataset,
                        formaBusca
                );
    }

    @ResponseBody
    @GetMapping("/regex")
    public ResultadoBuscaDTO buscaRegex(

            @RequestParam String termo,

            @RequestParam(
                    defaultValue = "all"
            )
            String dataset,

            @RequestParam(
                    defaultValue = "d"
            )
            String formaBusca
    ) {

        return buscaService
                .buscarRegex(
                        termo,
                        dataset,
                        formaBusca
                );
    }

    @ResponseBody
    @GetMapping("/boyer")
    public ResultadoBuscaDTO buscaBoyer(

            @RequestParam String termo,

            @RequestParam(
                    defaultValue = "all"
            )
            String dataset,

            @RequestParam(
                    defaultValue = "d"
            )
            String formaBusca
    ) {

        return buscaService
                .buscarBoyerMoore(
                        termo,
                        dataset,
                        formaBusca
                );
    }
}