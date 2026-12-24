package taller

import common._
import Concs._

class Ejercicio {

  // Tal como está, las pruebas quedan en rojo.

  // Punto 1. Bajar por el árbol con el tamaño de cada hijo.

  /** El elemento en la posición i, contada desde 0. */
  def enPosicion[A](xs: Conc[A], i: Int): A = {
    require(0 <= i && i < xs.tam)
    ??? // Completar
  }

  /** El mismo árbol con x en la posición i. */
  def reemplazar[A](xs: Conc[A], i: Int, x: A): Conc[A] = {
    require(0 <= i && i < xs.tam)
    ??? // Completar
  }

  // Punto 2. El espejo de un árbol. La demostración va en docs/espejo.md.

  /** El árbol con los dos hijos de cada Nodo intercambiados. */
  def invertir[A](xs: Conc[A]): Conc[A] = {
    ??? // Completar
  }

  /** Dice si g(xs) tiene el nivel de xs, cumple los invariantes y trae los
    * elementos de xs en orden inverso. */
  def esEspejo[A](xs: Conc[A])(g: Conc[A] => Conc[A]): Boolean = {
    ??? // Completar
  }

  // Punto 3. La unión, con la cuenta de sus llamadas.

  /** Une xs con ys. Ya está escrita. */
  def unir[A](xs: Conc[A], ys: Conc[A]): Union[A] =
    (xs, ys) match {
      case (Vacia(), _) => Union(ys, 1)
      case (_, Vacia()) => Union(xs, 1)
      case _ =>
        if (xs.nivel > ys.nivel + 1) unirDer(xs, ys)
        else if (ys.nivel > xs.nivel + 1) unirIzq(xs, ys)
        else Union(Nodo(xs, ys), 1)
    }

  /** xs supera a ys en 2 niveles o más: ys entra por la derecha de xs. Ya
    * está escrita. */
  def unirDer[A](xs: Conc[A], ys: Conc[A]): Union[A] = xs match {
    case Nodo(l, r) =>
      if (l.nivel >= r.nivel) {
        val u = unir(r, ys)
        Union(Nodo(l, u.arbol), u.llamadas + 1)
      } else r match {
        case Nodo(rl, rr) =>
          val u = unir(rr, ys)
          if (u.arbol.nivel < l.nivel)
            Union(Nodo(l, Nodo(rl, u.arbol)), u.llamadas + 1)
          else
            Union(Nodo(Nodo(l, rl), u.arbol), u.llamadas + 1)
        case _ => Union(Nodo(xs, ys), 1)
      }
    case _ => Union(Nodo(xs, ys), 1)
  }

  /** ys supera a xs en 2 niveles o más: xs entra por la izquierda de ys. */
  def unirIzq[A](xs: Conc[A], ys: Conc[A]): Union[A] = {
    ??? // Completar
  }

  /** El árbol que deja la unión. Ya está escrita. */
  def concat[A](xs: Conc[A], ys: Conc[A]): Conc[A] = unir(xs, ys).arbol

  // Punto 4. Quitar un elemento.

  /** El árbol sin el elemento de la posición i. */
  def quitarEn[A](xs: Conc[A], i: Int): Conc[A] = {
    require(0 <= i && i < xs.tam)
    ??? // Completar
  }

  // Punto 5. Separar los elementos en dos árboles.

  /** Los elementos que cumplen p y los que no, en una sola pasada. */
  def separarSec[A](xs: Conc[A])(p: A => Boolean): (Conc[A], Conc[A]) = {
    ??? // Completar
  }

  /** Lo mismo que separarSec. Un árbol con menos de umbral elementos se
    * resuelve con separarSec; en los demás, los dos hijos de cada Nodo se
    * separan en paralelo. */
  def separarPar[A](xs: Conc[A], umbral: Int)(p: A => Boolean): (Conc[A], Conc[A]) = {
    ??? // Completar
  }
}
