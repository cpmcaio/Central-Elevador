package domain.comando;

import java.util.ArrayList;
import java.util.List;

import domain.elevador.Direcao;

/**
 * Command — Client. Monta os botões e liga cada um ao seu comando concreto, com a central como receptor.
 * É o único lugar que faz {@code new} dos comandos.
 */
public class ConfiguradorDePaineis {

    public PainelCabine criarPainelCabine(CentralDeComando c, int ultimoAndar) {
        List<Botao> botoesAndar = new ArrayList<>();

        for (int andar = 0; andar <= ultimoAndar; andar++) {
            Comando comando = new ChamarAndarCabineCommand(c, andar);
            botoesAndar.add(new Botao("" + andar, comando));
        }

        Botao abrir = new Botao("Abrir", new AbrirPortaCommand(c));
        Botao fechar = new Botao("Fechar", new FecharPortaCommand(c));

        return new PainelCabine(botoesAndar, abrir, fechar);
    }

    public List<BotoeiraPavimento> criarBotoeiras(CentralDeComando c, int ultimoAndar) {
        List<BotoeiraPavimento> botoeiras = new ArrayList<>();

        for (int andar = 0; andar <= ultimoAndar; andar++) {
            boolean ehTerreo = andar == 0;
            boolean ehUltimoAndar = andar == ultimoAndar;

            Botao subir = null;
            Botao descer = null;

            if (!ehUltimoAndar) {
                Comando comando = new ChamadaPavimentoCommand(c, andar, Direcao.SUBIR);
                subir = new Botao("↑", comando);
            }
            if (!ehTerreo) {
                Comando comando = new ChamadaPavimentoCommand(c, andar, Direcao.DESCER);
                descer = new Botao("↓", comando);
            }

            botoeiras.add(new BotoeiraPavimento(andar, subir, descer));
        }

        return botoeiras;
    }
}
