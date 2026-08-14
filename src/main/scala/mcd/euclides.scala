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
  def mcd(a: Int, b: Int): Int ={
    if b == 0 then
      a
    else
      val mod = a%b
      mcd(b, mod)
  }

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