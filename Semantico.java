import java.io.*;
import java.util.*;
import java.lang.*;
public class Semantico {
	public static int segunda = 0;
	// Tabla para almacenar tokens declarados
	private static Hashtable tabla = new Hashtable();
	// Listas de tipos de datos compatibles con ciertos tokens
	private static ArrayList<Integer> compatibleInt = new ArrayList();
	private static ArrayList<Integer> compatibleFloat = new ArrayList();
	private static ArrayList<Integer> compatibleString = new ArrayList();
	private static ArrayList<Integer> compatibleBoolean = new ArrayList();

	// Método para guardar el nombre de la variable y su tipo en la tabla Hash
	public static String insertaSimbolo(Token nombre_var, int tipo) {
		if(tabla.containsKey(nombre_var.image)){
			return "~ Error Semántico ~. La variable "+nombre_var.image+" ya ha sido declarada, línea "+nombre_var.beginLine+", columna "+nombre_var.beginColumn + "\nFavor de eliminarlo.\n";
		}
		else {
			tabla.put(nombre_var.image, tipo);
			return "";
		}
	}
	
	public static void setTables() {
		// Declaramos qué tipos de datos son compatibles con entero, flotante, string y booleano, según el kind del token
		compatibleInt.add(55); // token <NUMERO>
		compatibleInt.add(21); // token <ENTERO>
		compatibleInt.add(58); // token <VALOR_ENTERO>
		compatibleInt.add(56); // token <NOMBREVAR>
		
		compatibleFloat.add(59); // token <VALOR_FLOTANTE>
		compatibleFloat.add(22); // token <FLOTANTE>
		compatibleInt.add(56); // token <NOMBREVAR>
		
		compatibleString.add(57); // token <IDENTIFICADOR>
		compatibleString.add(23); // token <CADENA>
		
		compatibleBoolean.add(51); // token <VERDADERO>
		compatibleBoolean.add(52); // token <FALSO>
		compatibleBoolean.add(25); // token <BOOLEAN>
	}
	public static String checaVariable(Token checaToken) {
		try {
				int tipoIdentificador1 = (Integer)tabla.get(checaToken.image);
				return "";
		} catch(Exception ex) {
			return "~ Error Semántico ~. Variable '"+checaToken.image+"' no declarada en la línea "+checaToken.beginLine+ ", columna "+checaToken.beginColumn + "\nFavor de declarar la variable. \n";
		}
	}

	private static boolean esLiteral(Token t) { //Es parte de validaOperacion
    	return t.kind == 55 || t.kind == 57 || t.kind == 58 || t.kind == 59;//<NUMERO>, <IDENTIFICADOR>, <VALOR_ENTERO>, <VALOR_FLOTANTE>
	}

	public static String validaOperacion(Token variableDestino, Token operando1, Token operando2) { //Es utilizado en OPERACIONARIT()
		try {
			int tipoVar = (Integer) tabla.get(variableDestino.image);  // tipo del resultado
			int tipo1 = esLiteral(operando1) ? operando1.kind : (Integer) tabla.get(operando1.image);
			int tipo2 = esLiteral(operando2) ? operando2.kind : (Integer) tabla.get(operando2.image);

			// Si alguno es cadena entonces será error
			if (tipo1 == 23 || tipo2 == 23 || tipo1 == 59 || tipo2 == 59) {//<CADENA>,<VALOR_FLOTANTE>
				return "~ Error Semántico. No se puede operar con tipo cadena en la línea " + variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nCambia el tipo de variable.";
			}

			// Si alguno es booleano, no se puede operar aritméticamente
			if (tipo1 == 25 || tipo2 == 25 || tipo1 == 51 || tipo2 == 51 || tipo1 == 52 || tipo2 == 52) {//<BOOLEAN>, <VERDADERO>, <FALSO>
    			return "~ Error Semántico. No se puede operar con tipo booleano en la línea " + variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nLos valores booleanos no son válidos en operaciones aritméticas.";
			}
			// Si resultado es booleano no se hará la operación
			if (tipoVar == 25) {//<BOOLEAN>
   				return "~ Error Semántico. No se puede asignar una operación numérica a una variable tipo booleano '" + variableDestino.image + "' en línea " + variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nFavor de cambiar el tipo de variable.";
			}

			// Si variable es cadena, pero operandos no entonces no se puede asignar
        	if (tipoVar == 23 && tipo1 != 23 && tipo2 != 23 && tipo1 != 59 && tipo2 != 59) {//<CADENA>, <VALOR FLOTANTE>
           		return "~ Error Semántico. No se puede asignar una operación numérica a una variable tipo cadena '" + variableDestino.image + "' en línea " + variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nCambia el tipo de variable.";
        	}

			// Si alguno es flotante entonces el resultado es flotante
			boolean operacionEsFloat = compatibleFloat.contains(tipo1) || compatibleFloat.contains(tipo2);

			// No se puede guardar flotante en entero
			if (tipoVar == 21 && operacionEsFloat) {//<ENTERO
				return "~ Error Semántico. No se puede asignar un flotante a una variable entera '" + variableDestino.image + "' en línea " + variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nCambia el tipo de variable.";
			}

			return "";
		} catch (Exception e) {
			return "~ Error Semántico. Variable no declarada en operación de asignación en la línea "+ variableDestino.beginLine + ", columna " + variableDestino.beginColumn + ".\nFavor de declararla.";
		}
	}

	public static String checaAsignacion(Token tokenIzq, Token tokenAsig) { //Es utilizado en DECLARARVAR()
    try {
        int tipoIzq = (Integer) tabla.get(tokenIzq.image);
        int tipoAsig = tokenAsig.kind;  // usamos el tipo real del token, no lo buscado en tabla

        if (tipoIzq == 21) { // tipo declarado como ENTERO
            if (tipoAsig != 21 && tipoAsig != 58 && tipoAsig != 55) { //Diferente de <ENTERO>, <VALOR_ENTERO> y <NUMERO>
                return "~ Error Semántico ~. Incompatibilidad con la variable 'entero' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros.\n";
            }
        }

		if (tipoIzq == 22) { // tipo declarado como FLOTANTE
            if (tipoAsig != 22 && tipoAsig != 59 && (tipoAsig == 55 || tipoAsig != 57)) { //Diferente de <FLOTANTE>, <VALOR_FLOTANTE>, y en conjunto de igual a <NUMERO> o diferente de <IDENTIFICADOR>
                return "~ Error Semántico ~. Incompatibilidad con la variable 'flotante' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de usar números enteros con decimales.\n";
            }
        }

        if (tipoIzq == 23) { // tipo declarado como CADENA
            if (tipoAsig != 23 && tipoAsig == 59 && tipoAsig == 58 && tipoAsig != 57) { //Diferente de <CADENA>, <IDENTIFICADOR>(57), e iguales a <VALOR_FLOTANTE>, <VALOR_ENTERO>
                return "~ Error Semántico ~. Incompatibilidad con la variable 'cadena' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn + ".\nFavor de quitar números y usar palabras dentro de comillas.\n";
            }
        }
    
        if (tipoIzq == 25) { // tipo declarado como BOOLEAN
            if (tipoAsig != 51 && tipoAsig != 52) { //Diferente de <VERDADERO> o <FALSO>
                return "~Error Semántico ~. Incompatibilidad con la variable 'bool' que contiene el nombre de '" + tokenIzq.image + "' en la línea " + tokenAsig.beginLine + ", columna " + tokenAsig.beginColumn+ ".\nFavor de poner verdadero o falso.\n";
            }
        }
        return "";
    } catch (Exception ex) {
        return "";
    }
}

}