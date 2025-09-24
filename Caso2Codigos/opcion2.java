import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class opcion2 {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java opcion2 <num_procesos> <num_marcos_totales>");
            return;
        }

        int numProcesos = Integer.parseInt(args[0]);
        int numMarcosTotales = Integer.parseInt(args[1]);

        if (numMarcosTotales % numProcesos != 0) {
            System.err.println("Error: El número de marcos debe ser un múltiplo del número de procesos.");
            return;
        }

        System.out.println("Inicio:");
        List<Proceso> listaProcesos = new ArrayList<>();
        for (int i = 0; i < numProcesos; i++) {
            try {
                listaProcesos.add(cargarProceso(i));
            } catch (IOException e) {
                System.err.println("Error al cargar el archivo proc" + i + ".txt: " + e.getMessage());
                return;
            }
        }

        int marcosPorProceso = numMarcosTotales / numProcesos;
        for (int i = 0; i < numProcesos; i++) {
            for (int j = 0; j < marcosPorProceso; j++) {
                listaProcesos.get(i).asignarMarco(i * marcosPorProceso + j);
            }
        }

        System.out.println("Simulación:");
        Queue<Proceso> colaScheduler = new LinkedList<>(listaProcesos);
        boolean[] falloEnTurnoAnterior = new boolean[numProcesos];

        while (!colaScheduler.isEmpty()) {
            Proceso procesoActual = colaScheduler.poll();
            
            System.out.println("Turno proc: " + procesoActual.id);
            System.out.println("PROC " + procesoActual.id + " analizando linea_: " + procesoActual.lineaActual);

            for (Pagina p : procesoActual.tablaDePaginas.values()) {
                p.contadorLRU >>>= 1;
            }

            String referencia = procesoActual.referencias.peek();
            String[] partes = referencia.split(",");
            int paginaVirtual = Integer.parseInt(partes[1]);

            procesoActual.tablaDePaginas.putIfAbsent(paginaVirtual, new Pagina());
            Pagina pagina = procesoActual.tablaDePaginas.get(paginaVirtual);

            if (falloEnTurnoAnterior[procesoActual.id]) {
                falloEnTurnoAnterior[procesoActual.id] = false;
                pagina.contadorLRU |= (1L << 63);
                procesoActual.hits++;
                System.out.println("PROC " + procesoActual.id + " hits: " + procesoActual.hits);
                procesoActual.referencias.poll();
                procesoActual.lineaActual++;
            } else if (pagina.presente) {
                pagina.contadorLRU |= (1L << 63);
                procesoActual.hits++;
                System.out.println("PROC " + procesoActual.id + " hits: " + procesoActual.hits);
                procesoActual.referencias.poll();
                procesoActual.lineaActual++;
            } else {
                procesoActual.fallosDePagina++;
                falloEnTurnoAnterior[procesoActual.id] = true;
                System.out.println("PROC " + procesoActual.id + " falla de pag: " + paginaVirtual);

                int marcoAsignado = encontrarMarcoLibre(procesoActual);
                if (marcoAsignado != -1) {
                    procesoActual.accesosSwap++;
                    pagina.presente = true;
                    pagina.numeroMarco = marcoAsignado;
                    pagina.contadorLRU = (1L << 63);
                } else {
                    procesoActual.accesosSwap += 2;
                    
                    Pagina victima = null;
                    long minLRU = Long.MAX_VALUE;
                    for(Pagina p : procesoActual.tablaDePaginas.values()){
                        if(p.presente && p.contadorLRU < minLRU){
                            minLRU = p.contadorLRU;
                            victima = p;
                        }
                    }
                    
                    int marcoReutilizado = victima.numeroMarco;
                    victima.presente = false;
                    victima.numeroMarco = -1;
                    victima.contadorLRU = 0;

                    pagina.presente = true;
                    pagina.numeroMarco = marcoReutilizado;
                    pagina.contadorLRU = (1L << 63);
                }
            }
            
            System.out.println("PROC " + procesoActual.id + " envejecimiento");

            if (!procesoActual.haTerminado()) {
                colaScheduler.add(procesoActual);
            } else {
                System.out.println("========================");
                System.out.println("Termino proc: " + procesoActual.id);
                System.out.println("========================");
                if (!colaScheduler.isEmpty()) {
                    Proceso procesoConMasFallos = null;
                    int maxFallos = -1;
                    for (Proceso p : colaScheduler) {
                        if (p.fallosDePagina > maxFallos) {
                            maxFallos = p.fallosDePagina;
                            procesoConMasFallos = p;
                        }
                    }
                    if (procesoConMasFallos != null) {
                        for(Integer marco : procesoActual.marcosAsignados){
                            System.out.println("PROC " + procesoActual.id + " removiendo marco: " + marco);
                        }
                        procesoConMasFallos.reasignarMarcos(procesoActual.marcosAsignados);
                    }
                }
            }
        }
        if(numProcesos > 1) {
            System.out.println("========================");
            System.out.println("Termino proc: " + (numProcesos - 1));
            System.out.println("========================");
        }

        System.out.println("\n--- Datos de salida: ---");
        for (Proceso p : listaProcesos) {
            double totalRefs = p.totalReferenciasInicial;
            double fallos = p.fallosDePagina;
            double hits = totalRefs - fallos;
            double tasaFallos = (totalRefs > 0) ? (fallos / totalRefs) : 0;
            double tasaExito = (totalRefs > 0) ? (hits / totalRefs) : 0;

            System.out.println("\nProceso: " + p.id);
            System.out.println("- Num referencias: " + p.totalReferenciasInicial);
            System.out.println("- Fallas: " + p.fallosDePagina);
            System.out.println("- Hits: " + (int)hits);
            System.out.println("- SWAP: " + p.accesosSwap);
            System.out.printf("- Tasa fallas: %.4f\n", tasaFallos);
            System.out.printf("- Tasa éxito: %.4f\n", tasaExito);
        }
    }

    private static Proceso cargarProceso(int id) throws IOException {
        List<String> referencias = new ArrayList<>();
        System.out.println("PROC " + id + " == Leyendo archivo de configuración ==");
        BufferedReader reader = new BufferedReader(new FileReader("proc" + id + ".txt"));
        
        String lineaTP = reader.readLine();
        System.out.println("PROC " + id + " leyendo TP. Tam Páginas: " + lineaTP.split(":")[1]);
        String lineaNF = reader.readLine();
        System.out.println("PROC " + id + " leyendo NF. Num Filas: " + lineaNF.split(":")[1]);
        String lineaNC = reader.readLine();
        System.out.println("PROC " + id + " leyendo NC. Num Cols: " + lineaNC.split(":")[1]);
        String lineaNR = reader.readLine();
        System.out.println("PROC " + id + " leyendo NR. Num Referencias: " + lineaNR.split(":")[1]);
        String lineaNP = reader.readLine();
        System.out.println("PROC " + id + " leyendo NP. Num Paginas: " + lineaNP.split(":")[1]);
        
        String linea;
        while ((linea = reader.readLine()) != null) {
            referencias.add(linea);
        }
        reader.close();
        System.out.println("PROC " + id + " == Terminó de leer archivo de configuración ==");
        return new Proceso(id, referencias);
    }

    private static int encontrarMarcoLibre(Proceso p) {
        for (int marco : p.marcosAsignados) {
            boolean ocupado = false;
            for (Pagina pag : p.tablaDePaginas.values()) {
                if (pag.presente && pag.numeroMarco == marco) {
                    ocupado = true;
                    break;
                }
            }
            if (!ocupado) {
                return marco;
            }
        }
        return -1;
    }
}