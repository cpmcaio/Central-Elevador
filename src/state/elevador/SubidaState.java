package state.elevador;
public class SubidaState extends ElevadorState{
    @Override
    public String doThis(int andar) {
        return "Subindo [" + andar + "]";
    }
}
