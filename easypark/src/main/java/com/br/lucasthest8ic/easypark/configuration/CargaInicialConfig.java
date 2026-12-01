package com.br.lucasthest8ic.easypark.configuration;

import com.br.lucasthest8ic.easypark.enums.TipoVaga;
import com.br.lucasthest8ic.easypark.model.Estacionamento;
import com.br.lucasthest8ic.easypark.model.Vaga;
import com.br.lucasthest8ic.easypark.repository.EstacionamentoRepository;
import com.br.lucasthest8ic.easypark.repository.VagaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class CargaInicialConfig implements CommandLineRunner {

    private final EstacionamentoRepository estacionamentoRepository;
    private final VagaRepository vagaRepository;

    public CargaInicialConfig(EstacionamentoRepository estacionamentoRepository, VagaRepository vagaRepository) {
        this.estacionamentoRepository = estacionamentoRepository;
        this.vagaRepository = vagaRepository;
    }

    @Override
    public void run(String... args) {
        if (estacionamentoRepository.count() == 0) {
            // Estacionamento 1: 40 vagas
            Estacionamento estacionamento1 = new Estacionamento();
            estacionamento1.setNome("EasyPark Centro");
            estacionamento1.setNumeroVaga(40);
            estacionamento1 = estacionamentoRepository.save(estacionamento1);

            List<Vaga> vagasEstacionamento1 = criarVagasParaEstacionamento(estacionamento1, 40);
            vagaRepository.saveAll(vagasEstacionamento1);

            // Estacionamento 2: 80 vagas
            Estacionamento estacionamento2 = new Estacionamento();
            estacionamento2.setNome("EasyPark Shopping");
            estacionamento2.setNumeroVaga(80);
            estacionamento2 = estacionamentoRepository.save(estacionamento2);

            List<Vaga> vagasEstacionamento2 = criarVagasParaEstacionamento(estacionamento2, 80);
            vagaRepository.saveAll(vagasEstacionamento2);
        }
    }

    private List<Vaga> criarVagasParaEstacionamento(Estacionamento estacionamento, int quantidadeTotal) {
        List<Vaga> vagas = new ArrayList<>();
        for (int i = 1; i <= quantidadeTotal; i++) {
            Vaga vaga = new Vaga();
            vaga.setNumeroVaga(i);
            vaga.setEstacionamento(estacionamento);
            vaga.setTipoVaga(definirTipoVaga(i, quantidadeTotal));
            vagas.add(vaga);
        }
        return vagas;
    }

    private TipoVaga definirTipoVaga(int numero, int totalVagas) {
        // 5% das vagas para PCD (ex: 2 vagas no de 40, 4 vagas no de 80)
        int limitePcd = (int) Math.ceil(totalVagas * 0.05);
        // 10% seguintes para IDOSO (ex: 4 vagas no de 40, 8 vagas no de 80)
        int limiteIdoso = limitePcd + (int) Math.ceil(totalVagas * 0.10);

        if (numero <= limitePcd) {
            return TipoVaga.PCD;
        }
        if (numero <= limiteIdoso) {
            return TipoVaga.IDOSO;
        }
        return TipoVaga.COMUM;
    }
}