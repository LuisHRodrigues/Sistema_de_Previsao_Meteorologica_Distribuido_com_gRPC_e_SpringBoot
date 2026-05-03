package com.example.watherGRPC.service;

import com.example.watherGRP.Empty;
import com.example.watherGRP.ListaDeCidades;
import com.example.watherGRP.PrevisaoDoDia;
import com.example.watherGRP.ReqAdicionarCidade;
import com.example.watherGRP.ReqCidade;
import com.example.watherGRP.RespostaAdicionarCidade;
import com.example.watherGRP.RespostaEstatistica;
import com.example.watherGRP.RespostaPrevisaoCincoDias;
import com.example.watherGRP.RespostaTempCidade;
import com.example.watherGRP.WeatherServiceGrpc;
import io.grpc.stub.StreamObserver;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@org.springframework.grpc.server.service.GrpcService
public class WeatherServiceImpl extends WeatherServiceGrpc.WeatherServiceImplBase {

    // Armazena histórico de temperaturas por cidade
    private final Map<String, List<Double>> data = new HashMap<>();

    // =========================
    // 1. Cadastrar cidade
    // =========================
    @Override
    public void addCidade(ReqAdicionarCidade request, StreamObserver<RespostaAdicionarCidade> responseObserver) {

        String city = request.getName().trim();

        if (city.isEmpty()) {
            responseObserver.onError(
                    new IllegalArgumentException("Nome da cidade não pode ser vazio"));
            return;
        }

        if (data.containsKey(city)) {
            responseObserver.onError(
                    new IllegalArgumentException("Cidade já cadastrada"));
            return;
        }

        List<Double> temps = new ArrayList<>();
        temps.add(request.getTemperatura());

        data.put(city, temps);

        RespostaAdicionarCidade response = RespostaAdicionarCidade.newBuilder()
                .setMensagem("Cidade cadastrada com sucesso")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // =========================
    // 2. Listar cidades
    // =========================
    @Override
    public void listarCidadesCadastradas(Empty request, StreamObserver<ListaDeCidades> responseObserver) {

        ListaDeCidades response = ListaDeCidades.newBuilder()
                .addAllCidades(data.keySet())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // =========================
    // 3. Obter temperatura atual
    // =========================
    @Override
    public void getTemperatura(ReqCidade request, StreamObserver<RespostaTempCidade> responseObserver) {

        String city = request.getName();
        List<Double> temps = data.get(city);

        if (temps == null || temps.isEmpty()) {
            responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                            .withDescription("Cidade não encontrada")
                            .asRuntimeException());
            return;
        }

        double temp = temps.get(temps.size() - 1);

        RespostaTempCidade response = RespostaTempCidade.newBuilder()
                .setCidade(city)
                .setTemperatura(temp)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // =========================
    // 4. Previsão 5 dias (simulada)
    // =========================
    @Override
    public void getPrevisao(ReqCidade request, StreamObserver<RespostaPrevisaoCincoDias> responseObserver) {

        String city = request.getName();

        if (!data.containsKey(city)) {
            responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                            .withDescription("Cidade não encontrada")
                            .asRuntimeException());
            return;
        }

        List<String> dias = List.of("Seg", "Ter", "Qua", "Qui", "Sex");

        RespostaPrevisaoCincoDias.Builder builder = RespostaPrevisaoCincoDias.newBuilder().setCidade(city);

        for (String dia : dias) {
            double temp = ThreadLocalRandom.current().nextDouble(20, 35);

            builder.addPrevisao(
                    PrevisaoDoDia.newBuilder()
                            .setDia(dia)
                            .setTemperatura(temp)
                            .build());
        }

        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    // =========================
    // 5. Estatísticas climáticas
    // =========================
    @Override
    public void getEstatisticasCidade(ReqCidade request, StreamObserver<RespostaEstatistica> responseObserver) {

        String cidade = request.getName();

        List<Double> temps = data.get(cidade);

        if (temps == null || temps.isEmpty()) {
            responseObserver.onError(
                    new IllegalArgumentException("Cidade não encontrada"));
            return;
        }

        double min = Collections.min(temps);
        double max = Collections.max(temps);
        double med = temps.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        RespostaEstatistica response = RespostaEstatistica.newBuilder()
                .setCidade(cidade)
                .setMinima(min)
                .setMaxima(max)
                .setMedia(med)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}