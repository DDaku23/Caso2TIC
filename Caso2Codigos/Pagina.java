public class Pagina {
    boolean presente;
    int numeroMarco;
    long contadorLRU; 

    public Pagina() {
        this.presente = false;
        this.numeroMarco = -1;
        this.contadorLRU = 0;
    }
}