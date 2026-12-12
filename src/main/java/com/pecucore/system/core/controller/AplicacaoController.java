package com.pecucore.system.core.controller;

import com.pecucore.system.core.config.AgroCoreProperties;
import com.pecucore.system.core.dto.aplicacao.AplicacaoResponseDTO;
import com.pecucore.system.core.extensao.aplicacao.DescricaoAplicacao;
import com.pecucore.system.core.extensao.desempenho.IndicadorDesempenho;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aplicação", description = "Aplicação ativa do framework: espécie, nomes e indicador de desempenho")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/aplicacao")
public class AplicacaoController {

    @Autowired
    private AgroCoreProperties agroCoreProperties;

    @Autowired
    private DescricaoAplicacao descricaoAplicacao;

    @Autowired
    private IndicadorDesempenho indicadorDesempenho;

    @GetMapping
    @Operation(summary = "Consultar a aplicação ativa (nome do sistema, espécie, identificador do animal e indicador de desempenho)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aplicação consultada com sucesso")
    })
    public ResponseEntity<AplicacaoResponseDTO> getAplicacao() {
        return ResponseEntity.ok(new AplicacaoResponseDTO(
                agroCoreProperties.aplicacao(),
                descricaoAplicacao.getIdentidade(),
                indicadorDesempenho.getDefinicao()
        ));
    }
}