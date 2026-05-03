package com.example.clientGRPC.controller;

import com.example.watherGRP.*;
import com.example.clientGRPC.DTO.*;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/")
public class WeatherController {

    @GrpcClient("weatherService")
    private WeatherServiceGrpc.WeatherServiceBlockingStub stub;

    // =========================
    // 1. Adicionar cidade
    // =========================
    @PostMapping("/cidade")
    public ResponseEntity<?> addCidade(
            @RequestParam String nome,
            @RequestParam(defaultValue = "25.0") double temperatura) {
        try {
            ReqAdicionarCidade request = ReqAdicionarCidade.newBuilder()
                    .setName(nome)
                    .setTemperatura(temperatura)
                    .build();

            RespostaAdicionarCidade response = stub.addCidade(request);

            return ResponseEntity.ok(response.getMensagem());

        } catch (StatusRuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erro ao cadastrar cidade");
        }
    }

    // =========================
    // 2. Listar cidades
    // =========================
    @GetMapping("/cidades")
    public ResponseEntity<?> listarCidades() {
        try {
            ListaDeCidades response = stub.listarCidadesCadastradas(
                    Empty.newBuilder().build());

            return ResponseEntity.ok(response.getCidadesList());

        } catch (StatusRuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao listar cidades");
        }
    }

    // =========================
    // 3. Temperatura
    // =========================
    @GetMapping("/temperatura")
    public ResponseEntity<?> getTemperatura(@RequestParam String cidade) {
        try {
            ReqCidade request = ReqCidade.newBuilder()
                    .setName(cidade)
                    .build();

            RespostaTempCidade response = stub.getTemperatura(request);

            TemperaturaDTO dto = new TemperaturaDTO();
            dto.cidade = response.getCidade();
            dto.setTemperatura(response.getTemperatura());

            return ResponseEntity.ok(dto);

        } catch (StatusRuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cidade não encontrada");
        }
    }

    // =========================
    // 4. Previsão
    // =========================
    @GetMapping("/previsao")
    public ResponseEntity<?> getPrevisao(@RequestParam String cidade) {
        try {
            ReqCidade request = ReqCidade.newBuilder()
                    .setName(cidade)
                    .build();

            RespostaPrevisaoCincoDias response = stub.getPrevisao(request);

            PrevisaoDTO dto = new PrevisaoDTO();
            dto.cidade = response.getCidade();

            List<PrevisaoDiaDTO> lista = new ArrayList<>();

            for (PrevisaoDoDia dia : response.getPrevisaoList()) {
                PrevisaoDiaDTO item = new PrevisaoDiaDTO();
                item.dia = dia.getDia();
                item.setTemperatura(dia.getTemperatura());
                lista.add(item);
            }

            dto.previsao = lista;

            return ResponseEntity.ok(dto);

        } catch (StatusRuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cidade não encontrada");
        }
    }

    // =========================
    // 5. Estatísticas
    // =========================
    @GetMapping("/estatisticas")
    public ResponseEntity<?> getEstatisticas(@RequestParam String cidade) {
        try {
            ReqCidade request = ReqCidade.newBuilder()
                    .setName(cidade)
                    .build();

            RespostaEstatistica response = stub.getEstatisticasCidade(request);

            EstatisticaDTO dto = new EstatisticaDTO();
            dto.cidade = response.getCidade();
            dto.setMedia(response.getMedia());
            dto.setMinima(response.getMinima());
            dto.setMaxima(response.getMaxima());

            return ResponseEntity.ok(dto);

        } catch (StatusRuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cidade não encontrada");
        }
    }
}