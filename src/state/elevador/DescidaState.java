package state.elevador;
public class DescidaState extends ElevadorState{
    @Override
    public String doThis(int andar) {
        return "Descendo [" + andar + "]";
    }
}
