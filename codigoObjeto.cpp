#include <stdio.h>
#include <conio.h>
#include <iostream>
using namespace std;
int main() {
long long int cantidad;
cantidad = 0;
long long int i;
i = 0;
long long int mayor;
mayor = 0;
long long int posicionMayor;
posicionMayor = 0;
long long int lugar;
lugar = 1;
long long int lista[] = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
cout << "--- COMPARADOR DE NUMEROS ---" << endl;
cout << "¿Cuantos numeros vas a comparar? (Maximo 10):" << endl;
cin >> cantidad;
if (cantidad > 10) {
cout << "Error: El maximo permitido es 10." << endl;
} else {
cout << "--- Ingresa los numeros ---" << endl;
for(i = 0; i < cantidad; i = i + 1) {
cout << "Dame el numero en posicion " << lugar << ":" << endl;
cin >> lista[i];
auto t1 = lugar + 1;
lugar = t1;
}
cout << "--- Calculando el mayor ---" << endl;
mayor = lista[0];
posicionMayor = 0;
for(i = 0; i < cantidad; i = i + 1) {
if (lista[i] > mayor) {
mayor = lista[i];
posicionMayor = i;
}
}
cout << "El numero mas grande es: " << mayor << endl;
auto t3 = posicionMayor + 1;
posicionMayor = t3;
cout << "Se encuentra en la posicion: " << posicionMayor << endl;
}
return 0;
}
