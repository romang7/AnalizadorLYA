import java.io.*;
import java.util.*;

public class CodigoIntermedioOptimizado {

    public static void optimize(String inputFile, String outputFile) throws IOException {
        List<String[]> cuadruplas = cargarCuadruplas(inputFile);
        cuadruplas = aplicarOptimizacionesFuertes(cuadruplas);
        guardarCuadruplas(outputFile, cuadruplas);
    }

    // Lee el archivo de entrada y convierte cada línea en una cuádrupla de 4 elementos
    private static List<String[]> cargarCuadruplas(String archivo) throws IOException {
        List<String[]> lista = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(archivo));
        String linea;
        while ((linea = reader.readLine()) != null) {
            String[] partes = linea.trim().split(",\s*");
            if (partes.length == 4) {
                lista.add(partes);
            }
        }
        reader.close();
        return lista;
    }

    // Escribe las cuádruplas optimizadas en el archivo de salida
    private static void guardarCuadruplas(String archivo, List<String[]> cuadruplas) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(archivo));
        for (String[] c : cuadruplas) {
            writer.write(String.join(", ", c));
            writer.newLine();
        }
        writer.close();
    }

    // Aplica optimizaciones aritméticas y propagación de constantes a las cuádruplas
    private static List<String[]> aplicarOptimizacionesFuertes(List<String[]> input) {
        List<String[]> output = new ArrayList<>();
        Map<String, String> constantes = new HashMap<>();
        Map<String, Double> valoresConstantes = new HashMap<>();
        Map<String, String[]> operaciones = new LinkedHashMap<>();
        int tempCounter = 0;

        for (String[] quad : input) {
            String op = quad[0];
            String arg1 = quad[1];
            String arg2 = quad[2];
            String res = quad[3];

            if (constantes.containsKey(arg1)) arg1 = constantes.get(arg1);
            if (constantes.containsKey(arg2)) arg2 = constantes.get(arg2);

            // Agrupar operaciones aritméticas válidas con constantes
            if (esOperacionAritmetica(op) && esConstanteNumerica(arg1) && esConstanteNumerica(arg2)) {
                double val1 = Double.parseDouble(arg1);
                double val2 = Double.parseDouble(arg2);
                double result = switch (op) {
                    case "+" -> val1 + val2;
                    case "-" -> val1 - val2;
                    case "*" -> val1 * val2;
                    case "/" -> val2 != 0 ? val1 / val2 : 0;
                    case "%" -> val1 % val2;
                    default -> 0;
                };
                String resultStr = result == (int) result ? Integer.toString((int) result) : Double.toString(result);
                String temp = "t" + tempCounter++;
                constantes.put(temp, resultStr);
                valoresConstantes.put(temp, result);
                output.add(new String[]{op, arg1, arg2, temp});
                output.add(new String[]{"=", temp, "", res});
                constantes.put(res, resultStr);
                continue;
            }

            // Asignaciones simples y propagación
            if (op.equals("=") && !arg1.isEmpty() && arg2.isEmpty()) {
                if (esConstanteNumerica(arg1) || esCadenaOLiteral(arg1)) {
                    constantes.put(res, arg1);
                    if (esConstanteNumerica(arg1)) {
                        valoresConstantes.put(res, Double.parseDouble(arg1));
                    }
                } else if (constantes.containsKey(arg1)) {
                    constantes.put(res, constantes.get(arg1));
                    arg1 = constantes.get(arg1);
                }
            }

            output.add(new String[]{op, arg1, arg2, res});
        }

        return output;
    }

    // Verifica si el operador es una operación aritmética básica
    private static boolean esOperacionAritmetica(String op) {
        return op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/") || op.equals("%");
    }

    // Verifica si el string representa un número válido (entero o flotante)
    private static boolean esConstanteNumerica(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Verifica si el string representa una cadena de texto o un literal booleano
    private static boolean esCadenaOLiteral(String s) {
        return s.startsWith("\"") || s.equals("verdadero") || s.equals("falso");
    }

    // Método principal que ejecuta la optimización a partir de los argumentos de entrada y salida
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Uso: java CodigoIntermedioOptimizado <entrada.txt> <salida_optima.txt>");
            return;
        }
        optimize(args[0], args[1]);
    }
}
