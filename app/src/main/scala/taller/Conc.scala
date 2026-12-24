package taller

// Un árbol que guarda su nivel y su tamaño. Los elementos están en las
// hojas, de izquierda a derecha.
sealed trait Conc[A] {
  def nivel: Int
  def tam: Int
}

case class Vacia[A]() extends Conc[A] {
  val nivel = 0
  val tam = 0
}

case class Simple[A](x: A) extends Conc[A] {
  val nivel = 0
  val tam = 1
}

case class Nodo[A](izq: Conc[A], der: Conc[A]) extends Conc[A] {
  val nivel = 1 + math.max(izq.nivel, der.nivel)
  val tam = izq.tam + der.tam
}

// Lo que devuelve una unión: el árbol y cuántas llamadas a unir se hicieron,
// contando la primera y las recursivas.
case class Union[A](arbol: Conc[A], llamadas: Int)

object Concs {

  // Los elementos, de izquierda a derecha.
  def aLista[A](xs: Conc[A]): List[A] = {
    def aux(t: Conc[A], acc: List[A]): List[A] = t match {
      case Vacia() => acc
      case Simple(x) => x :: acc
      case Nodo(l, r) => aux(l, aux(r, acc))
    }
    aux(xs, Nil)
  }

  // Un paréntesis por Nodo, y un punto donde haya una Vacia: ((a b) c).
  def mostrar[A](xs: Conc[A]): String = xs match {
    case Vacia() => "."
    case Simple(x) => x.toString
    case Nodo(l, r) => s"(${mostrar(l)} ${mostrar(r)})"
  }

  // Los dos invariantes: ninguna Vacia debajo de un Nodo, y en cada Nodo los
  // niveles de los hijos difieren a lo sumo en 1.
  def cumple[A](xs: Conc[A]): Boolean = xs match {
    case Nodo(Vacia(), _) => false
    case Nodo(_, Vacia()) => false
    case Nodo(l, r) =>
      math.abs(l.nivel - r.nivel) <= 1 && cumple(l) && cumple(r)
    case _ => true
  }
}
