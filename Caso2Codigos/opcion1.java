import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Generación de Referencias.
 * Necesita el archivo de configuración "config.txt" en el mismo directorio.
 */
public class opcion1 {

    private static final int TAMANO_BYTE = 4; // 4 bytes por entero

    public static void main(String[] args) {
        String archivoConfig = "config.txt";
        try {

            int tamPagina = 0;
            int numProcesos = 0;
            String[] tamMatricesStr = null;

            BufferedReader reader = new BufferedReader(new FileReader(archivoConfig));
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] partes = linea.split(":");
                if (partes.length != 2) continue;
                String clave = partes[0].trim();
                String valor = partes[1].trim();

                switch (clave) {
                    case "TP":
                        tamPagina = Integer.parseInt(valor);
                        break;
                    case "NPROC":
                        numProcesos = Integer.parseInt(valor);
                        break;
                    case "TAMS":
                        tamMatricesStr = valor.split(",");
                        break;
                }
            }
            reader.close();

            if (tamPagina == 0 || numProcesos == 0 || tamMatricesStr == null || tamMatricesStr.length != numProcesos) {
                System.err.println("Error: Archivo de configuración inválido o incompleto.");
                return;
            }

            System.out.println("TP " + tamPagina);
            System.out.println("NPROC " + numProcesos);

            // Referencias por proceso
            for (int i = 0; i < numProcesos; i++) {
                String[] dims = tamMatricesStr[i].split("x");
                int filas = Integer.parseInt(dims[0]);
                int columnas = Integer.parseInt(dims[1]);
                
                genArchivo(i, filas, columnas, tamPagina);
            }

            System.out.println("\nGeneración de archivos finalizada.");

        } catch (IOException e) {
            System.err.println("Error al leer el archivo de configuración '" + archivoConfig + "': " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Error: Formato numérico incorrecto en el archivo de configuración.");
        }
    }

    /**
     * Genera el archivo de salida para un proceso específico.
     * @param idProceso El ID del proceso (ej: 0, 1, ...).
     * @param filas El número de filas de sus matrices.
     * @param columnas El número de columnas de sus matrices.
     * @param tamPagina El tamaño de página configurado.
     */
    private static void genArchivo(int idProceso, int filas, int columnas, int tamPagina) throws IOException {
        String nombreArchivo = "proc" + idProceso + ".txt";
        PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo));

        // Calcular tamaño en bytes de una matriz 
        int tamanoMatrizEnBytes = filas * columnas * TAMANO_BYTE;

        // Calcular direcciones matriz en el espacio virtual
        int baseMatriz1 = 0;
        int baseMatriz2 = tamanoMatrizEnBytes;
        int baseMatriz3 = 2 * tamanoMatrizEnBytes;

        //  Almacenar líneas de referencia 
        List<String> referenciasFormateadas = new ArrayList<>();

        // sumarMatrices 
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int offsetElemento = (i * columnas + j) * TAMANO_BYTE;
                
                int dv1 = baseMatriz1 + offsetElemento;
                int paginaVirtual1 = dv1 / tamPagina;
                int desplazamiento1 = dv1 % tamPagina;
                referenciasFormateadas.add(String.format("M1:[%d-%d],%d,%d,r", i, j, paginaVirtual1, desplazamiento1));

                int dv2 = baseMatriz2 + offsetElemento;
                int paginaVirtual2 = dv2 / tamPagina;
                int desplazamiento2 = dv2 % tamPagina;
                referenciasFormateadas.add(String.format("M2:[%d-%d],%d,%d,r", i, j, paginaVirtual2, desplazamiento2));

                int dv3 = baseMatriz3 + offsetElemento;
                int paginaVirtual3 = dv3 / tamPagina;
                int desplazamiento3 = dv3 % tamPagina;
                referenciasFormateadas.add(String.format("M3:[%d-%d],%d,%d,w", i, j, paginaVirtual3, desplazamiento3));
            }
        }

        int numReferencias = referenciasFormateadas.size();
        int espacioVirtualTotal = 3 * tamanoMatrizEnBytes;
        int numPaginasVirtuales = (int) Math.ceil((double) espacioVirtualTotal / tamPagina);

        writer.println("TP:" + tamPagina);
        writer.println("NF:" + filas);
        writer.println("NC:" + columnas);
        writer.println("NR:" + numReferencias);
        writer.println("NP:" + numPaginasVirtuales);

        // Escribir la lista de direcciones virtuales formateadas
        for (String ref : referenciasFormateadas) {
            writer.println(ref);
        }

        writer.close();
    }
}