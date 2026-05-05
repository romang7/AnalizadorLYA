import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CodigoIntermedio {
    private static List<Quadruple> quadruples = new ArrayList<>();
    private static int tempCount = 0;
    private static int labelCount = 0;  // 👈 Contador de etiquetas

    // Generar una nueva variable temporal
    public static String newTemp() {
        return "t" + (tempCount++);
    }

    // Generar una nueva etiqueta para saltos (labels)
    public static String newLabel() {
        return "Lt" + (labelCount++);
    }

    // Agregar un cuádruplo a la lista
    public static void addQuadruple(String op, String arg1, String arg2, String result) {
        quadruples.add(new Quadruple(op, arg1, arg2, result));
    }

    // Exportar los cuádruplos a un archivo
    public static void exportToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Quadruple q : quadruples) {
                writer.write(q.toString());
                writer.newLine();
            }
            System.out.println("Código intermedio guardado en: " + filename);
        } catch (IOException e) {
            System.err.println("Error al guardar cuádruplos: " + e.getMessage());
        }
    }

    // Reiniciar la lista de cuádruplos
    public static void reset() {
        quadruples.clear();
        tempCount = 0;
        labelCount = 0;  // Reiniciar también el contador de etiquetas
    }
}

