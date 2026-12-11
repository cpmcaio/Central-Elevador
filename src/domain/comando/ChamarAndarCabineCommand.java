package domain.comando;

import java.util.Objects;

import domain.elevador.Requisicao;

public class ChamarAndarCabineCommand implements Comando {

    private final CentralDeComando central;
    private final int andar;

    public ChamarAndarCabineCommand(CentralDeComando central, int andar) {
        this.central = Objects.requireNonNull(central, "central");
        this.andar = andar;
    }

    @Override
    public void executar() {
        Requisicao requisicao = Requisicao.daCabine(andar);
        central.registrarRequisicao(requisicao);
    }
}
