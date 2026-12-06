package state.elevador;
public class ParadoState extends ElevadorState{
    @Override
    public String doThis(int andar) {
        return "Atual [" + andar + "]";
    }
}
