import state.ElevadorState;
import state.Fechada;
import state.Parado;
import state.PortaState;
import state.Subindo;
import state.Aberta;
import state.Descendo;

public class Main {
    public static void main(String[] args) {
        
        ElevadorState e = new Subindo();
        System.out.println(e.obterStatus());
        
        e = new Descendo();
        System.out.println(e.obterStatus());

        e = new Parado();
        System.out.println(e.obterStatus());

        PortaState p = new Aberta();
        System.out.println(p.obterStatus());

        p = new Fechada();
        System.out.println(p.obterStatus());
    }
}
