import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Proceso {
    final int id;
    final int totalReferenciasInicial;
    
    // Estructuras 
    Map<Integer, Pagina> tablaDePaginas;
    Queue<String> referencias;
    List<Integer> marcosAsignados;

    // Estadísticas 
    int fallosDePagina;
    int accesosSwap;
    int hits;
    int lineaActual;

    public Proceso(int id, List<String> listaReferencias) {
        this.id = id;
        this.referencias = new LinkedList<>(listaReferencias);
        this.totalReferenciasInicial = listaReferencias.size();
        this.tablaDePaginas = new HashMap<>();
        this.marcosAsignados = new ArrayList<>();
        this.fallosDePagina = 0;
        this.accesosSwap = 0;
        this.hits = 0;
        this.lineaActual = 0;
    }

    public boolean haTerminado() {
        return referencias.isEmpty();
    }

    public void asignarMarco(int numeroMarco) {
        this.marcosAsignados.add(numeroMarco);
        System.out.println("Proceso " + this.id + ": recibe marco " + numeroMarco);
    }

    public void reasignarMarcos(List<Integer> nuevosMarcos) {
        for(Integer marco : nuevosMarcos) {
            System.out.println("PROC " + this.id + " asignando marco nuevo " + marco);
        }
        this.marcosAsignados.addAll(nuevosMarcos);
    }
}