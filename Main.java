public class Main {
    public static void main(String[] args) {
        ElevadorState e = new SubidaState();
        PortaState p = new FechadoState();

        System.out.println(e.doThis(5));
        System.out.println(p.doThis());
        System.out.println();

        e = new DescidaState();

        System.out.println(e.doThis(9));
        System.out.println(p.doThis());
        System.out.println();

        e = new ParadoState();
        p = new AbertoState();

        System.out.println(e.doThis(9));
        System.out.println(p.doThis());
        
    }
}
