package cl.uchile.dcc
package mcd

package cl.uchile.dcc
package mcd

/*
El siguiente import es necesario sí quieren leer números enteros desde la consola.
Pueden leer un entero de la siguiente forma:

  val a = readInt()
  
y luego usarlo como deseen

  val res = a + 5
  println(s"El resultado del número ingresado más 5 es $res")
  
*/
import scala.io.StdIn.readInt

@main def euclidesInteractivo(): Unit = {
  // Inicio de la zona donde deben editar el código
  // Defino una función que calcule el mcd
  def mcd(a: Int, b: Int): Int ={
    // Si b vale 0 terminó la recursión
    if b == 0 then
      a
    // Si b != 0 tomo el resto entre a y b y llamo recursivamente  
    else
      val mod = a%b
      mcd(b, mod)
  }
  
  // Aquí empieza el programa
  println("Ingrese el primer número (0 para salir): ")
  val a = readInt()
  if a == 0 then
    println("Adiós!")
  else
    println("Ingrese el segundo número: ")
    val b = readInt()
    val answ = mcd(a,b)
    println(s"El mcd de $a y $b es $answ")

  // Fin de la zona donde deben editar el código
}

