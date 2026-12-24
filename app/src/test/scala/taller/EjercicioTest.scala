package taller

import java.util.concurrent.ForkJoinTask
import java.util.concurrent.atomic.AtomicInteger
import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner
import Concs._

@RunWith(classOf[JUnitRunner])
class EjercicioTest extends AnyFunSuite {
  val obj = new Ejercicio()

  // Árboles para las pruebas

  def n[A](l: Conc[A], r: Conc[A]): Conc[A] = Nodo(l, r)
  def s[A](x: A): Conc[A] = Simple(x)
  def par(a: Char, b: Char): Conc[Char] = n(s(a), s(b))
  val vacia: Conc[Char] = Vacia()

  // ((a b) (c (d e)))
  val t: Conc[Char] = n(par('a', 'b'), n(s('c'), par('d', 'e')))

  // Los enteros de [i, j), partiendo por mitades.
  def mitades(i: Int, j: Int): Conc[Int] =
    if (j <= i) Vacia()
    else if (j - i == 1) Simple(i)
    else {
      val m = i + (j - i) / 2
      Nodo(mitades(i, m), mitades(m, j))
    }

  // Todas las formas de nivel h que cumplen los invariantes.
  def formas(h: Int): List[Conc[Int]] =
    if (h == 0) List(Simple(0))
    else if (h == 1) List(Nodo(Simple(0), Simple(0)))
    else {
      val altas = formas(h - 1)
      val bajas = formas(h - 2)
      (for (l <- altas; r <- altas) yield Nodo(l, r)) ++
        (for (l <- altas; r <- bajas) yield Nodo(l, r)) ++
        (for (l <- bajas; r <- altas) yield Nodo(l, r))
    }

  // Escribe desde, desde + 1, ... en las hojas, de izquierda a derecha.
  def numerar(xs: Conc[Int], desde: Int): Conc[Int] = xs match {
    case Vacia() => Vacia()
    case Simple(_) => Simple(desde)
    case Nodo(l, r) => Nodo(numerar(l, desde), numerar(r, desde + l.tam))
  }

  def espejo[A](xs: Conc[A]): Conc[A] = xs match {
    case Nodo(l, r) => Nodo(espejo(r), espejo(l))
    case _ => xs
  }

  val hasta3: List[Conc[Int]] =
    (0 to 3).toList.flatMap(h => formas(h)).map(f => numerar(f, 0))
  val hasta4: List[Conc[Int]] = hasta3 ++ formas(4).map(f => numerar(f, 0))

  // Punto 1: enPosicion y reemplazar

  test("enPosicion en t y en un árbol de un elemento") {
    assert(obj.enPosicion(t, 0) == 'a')
    assert(obj.enPosicion(t, 1) == 'b')
    assert(obj.enPosicion(t, 2) == 'c')
    assert(obj.enPosicion(t, 4) == 'e')
    assert(obj.enPosicion(s('z'), 0) == 'z')
  }

  test("enPosicion coincide con la lista en todas las formas de nivel 0 a 4") {
    assert(hasta4.forall(xs =>
      (0 until xs.tam).toList.map(i => obj.enPosicion(xs, i)) == aLista(xs)))
  }

  test("enPosicion en un árbol de 2^30 elementos, sin pasarlo a una lista") {
    // Los dos hijos de cada Nodo son el mismo objeto: son 30 nodos en memoria.
    def doble(k: Int): Conc[Int] =
      if (k == 0) Simple(7)
      else {
        val hijo = doble(k - 1)
        Nodo(hijo, hijo)
      }
    val grande = Nodo(doble(29), Nodo(doble(28), doble(28)))
    val valor =
      try obj.enPosicion(grande, grande.tam - 1)
      catch {
        case _: OutOfMemoryError => fail("se armó una colección con todos los elementos")
      }
    assert(valor == 7)
  }

  test("reemplazar en t y en un árbol de un elemento") {
    assert(mostrar(obj.reemplazar(t, 0, 'x')) == "((x b) (c (d e)))")
    assert(mostrar(obj.reemplazar(t, 3, 'x')) == "((a b) (c (x e)))")
    assert(mostrar(obj.reemplazar(s('z'), 0, 'x')) == "x")
  }

  test("reemplazar cambia una sola posición y conserva la forma") {
    assert(hasta3.forall(xs => (0 until xs.tam).toList.forall(i => {
      val r = obj.reemplazar(xs, i, -1)
      aLista(r) == aLista(xs).updated(i, -1) && numerar(r, 0) == xs
    })))
  }

  test("reemplazar comparte el hijo que no cambia") {
    val izq = par('a', 'b')
    val der = par('c', 'd')
    obj.reemplazar(Nodo(izq, der), 0, 'x') match {
      case Nodo(_, r) => assert(r eq der)
      case otro => fail(mostrar(otro))
    }
    obj.reemplazar(Nodo(izq, der), 3, 'x') match {
      case Nodo(l, _) => assert(l eq izq)
      case otro => fail(mostrar(otro))
    }
  }

  test("enPosicion y reemplazar fallan fuera de rango") {
    // El primer renglón exige que la función ya responda dentro del rango.
    assert(obj.enPosicion(t, 3) == 'd')
    assert(obj.reemplazar(t, 4, 'x').tam == 5)
    intercept[IllegalArgumentException](obj.enPosicion(t, 5))
    intercept[IllegalArgumentException](obj.enPosicion(t, -1))
    intercept[IllegalArgumentException](obj.enPosicion(vacia, 0))
    intercept[IllegalArgumentException](obj.reemplazar(t, 5, 'x'))
    intercept[IllegalArgumentException](obj.reemplazar(vacia, 0, 'x'))
  }

  // Punto 2: invertir y esEspejo

  test("invertir los ejemplos de la tabla") {
    assert(mostrar(obj.invertir(t)) == "(((e d) c) (b a))")
    assert(mostrar(obj.invertir(s('z'))) == "z")
    assert(obj.invertir(vacia) == vacia)
  }

  test("invertir todas las formas de nivel 0 a 4") {
    assert(hasta4.forall(xs => obj.invertir(xs) == espejo(xs)))
    assert(hasta4.forall(xs => obj.invertir(obj.invertir(xs)) == xs))
  }

  test("esEspejo acepta invertir en todas las formas de nivel 0 a 4") {
    assert(obj.esEspejo(t)(xs => obj.invertir(xs)))
    assert(obj.esEspejo(vacia)(xs => obj.invertir(xs)))
    assert(hasta4.forall(xs => obj.esEspejo(xs)(ys => obj.invertir(ys))))
  }

  test("esEspejo mira el orden de los elementos") {
    assert(!obj.esEspejo(t)(xs => xs))
    assert(obj.esEspejo(s('z'))(xs => xs))
    // Solo cambia los hijos de la raíz: ((c (d e)) (a b))
    assert(!obj.esEspejo(t)(xs => xs match {
      case Nodo(l, r) => Nodo(r, l)
      case _ => xs
    }))
  }

  test("esEspejo mira el nivel") {
    // Ocho elementos en nivel 4; g los devuelve al revés, en nivel 3.
    val alto = numerar(Nodo(formas(3).minBy(_.tam), formas(2).minBy(_.tam)), 0)
    assert(alto.tam == 8 && alto.nivel == 4)
    assert(!obj.esEspejo(alto)(_ => espejo(mitades(0, 8))))
  }

  test("esEspejo mira los invariantes") {
    // Mismo nivel y elementos al revés, con hijos de niveles 2 y 0.
    val g = n(n(par('e', 'd'), par('c', 'b')), s('a'))
    assert(g.nivel == t.nivel && !cumple(g))
    assert(!obj.esEspejo(t)(_ => g))
  }

  // Punto 3: unirIzq

  val fg = par('f', 'g')
  // (((c d) e) (f g))
  val ysB: Conc[Char] = n(n(par('c', 'd'), s('e')), fg)
  // (((b (c d)) ((e (f g)) (h i))) ((j (k l)) (m n)))
  val ysC: Conc[Char] = n(
    n(n(s('b'), par('c', 'd')), n(n(s('e'), fg), par('h', 'i'))),
    n(n(s('j'), par('k', 'l')), par('m', 'n')))

  test("unirIzq: el hijo izquierdo no es el más alto") {
    val u = obj.unirIzq(s('a'), n(par('b', 'c'), par('d', 'e')))
    assert(mostrar(u.arbol) == "((a (b c)) (d e))")
    assert(u.llamadas == 2)
  }

  test("unirIzq: el hijo izquierdo es el más alto y la unión sube") {
    val u = obj.unirIzq(par('a', 'b'), ysB)
    assert(mostrar(u.arbol) == "(((a b) (c d)) (e (f g)))")
    assert(u.llamadas == 2)
  }

  test("unirIzq: la unión queda más baja que el hijo derecho") {
    val u = obj.unirIzq(s('a'), ysC)
    assert(mostrar(u.arbol) ==
      "((((a b) (c d)) ((e (f g)) (h i))) ((j (k l)) (m n)))")
    assert(u.llamadas == 3)
  }

  test("unir en todas las parejas de formas de nivel 0 a 4") {
    val derechos = hasta4.map(ys => numerar(ys, 100))
    assert(hasta4.forall(xs => derechos.forall(ys => {
      val u = obj.unir(xs, ys)
      val mayor = math.max(xs.nivel, ys.nivel)
      cumple(u.arbol) &&
        aLista(u.arbol) == aLista(xs) ++ aLista(ys) &&
        u.arbol.nivel - mayor <= 1 &&
        u.llamadas <= math.max(1, math.abs(xs.nivel - ys.nivel))
    })))
  }

  test("unirIzq es el espejo de unirDer, con las mismas llamadas") {
    val parejas =
      for (xs <- hasta4; ys <- hasta4 if ys.nivel > xs.nivel + 1) yield (xs, ys)
    assert(parejas.forall(pareja => {
      val (xs, ys) = pareja
      val izq = obj.unirIzq(xs, ys)
      val der = obj.unirDer(espejo(ys), espejo(xs))
      izq.arbol == espejo(der.arbol) && izq.llamadas == der.llamadas
    }))
  }

  test("unirIzq comparte el hijo derecho de ys") {
    val der = par('d', 'e')
    obj.unirIzq(s('a'), n(par('b', 'c'), der)).arbol match {
      case Nodo(_, r) => assert(r eq der)
      case otro => fail(mostrar(otro))
    }
  }

  // Punto 4: quitarEn

  test("quitarEn los ejemplos de la tabla") {
    assert(mostrar(obj.quitarEn(t, 0)) == "((b c) (d e))")
    assert(mostrar(obj.quitarEn(t, 2)) == "((a b) (d e))")
    assert(mostrar(obj.quitarEn(t, 4)) == "((a b) (c d))")
    assert(mostrar(obj.quitarEn(par('a', 'b'), 1)) == "a")
    assert(obj.quitarEn(s('z'), 0) == vacia)
  }

  test("quitarEn cada posición de todas las formas de nivel 0 a 4") {
    assert(hasta4.forall(xs => (0 until xs.tam).toList.forall(i => {
      val r = obj.quitarEn(xs, i)
      cumple(r) && aLista(r) == aLista(xs).filter(_ != i)
    })))
  }

  test("quitarEn todos los elementos, de a uno, llega a Vacia") {
    def vaciar(xs: Conc[Int], k: Int): Conc[Int] =
      if (k == 0) xs else vaciar(obj.quitarEn(xs, xs.tam / 2), k - 1)
    assert(vaciar(mitades(0, 100), 100) == Vacia[Int]())
    assert(cumple(vaciar(mitades(0, 100), 63)))
  }

  test("quitarEn comparte el hijo que no cambia") {
    val izq = par('a', 'b')
    val der = par('c', 'd')
    obj.quitarEn(Nodo(izq, der), 0) match {
      case Nodo(_, r) => assert(r eq der)
      case otro => fail(mostrar(otro))
    }
    obj.quitarEn(Nodo(izq, der), 3) match {
      case Nodo(l, _) => assert(l eq izq)
      case otro => fail(mostrar(otro))
    }
  }

  test("quitarEn falla fuera de rango") {
    assert(obj.quitarEn(t, 3).tam == 4)
    intercept[IllegalArgumentException](obj.quitarEn(t, 5))
    intercept[IllegalArgumentException](obj.quitarEn(t, -1))
    intercept[IllegalArgumentException](obj.quitarEn(vacia, 0))
  }

  // Punto 5: separarSec y separarPar

  def vocal(c: Char): Boolean = "aeiou".contains(c)

  // Cuenta las llamadas a parallel y resuelve las dos tareas en el mismo hilo.
  class Contador extends common.TaskScheduler {
    val llamadas = new AtomicInteger(0)
    private val base = new common.DefaultTaskScheduler
    def schedule[T](body: => T): ForkJoinTask[T] = base.schedule(body)
    override def parallel[A, B](taskA: => A, taskB: => B): (A, B) = {
      llamadas.incrementAndGet()
      (taskA, taskB)
    }
  }

  def llamadasAParallel(xs: Conc[Int], umbral: Int): Int = {
    val contador = new Contador
    common.scheduler.withValue(contador)(obj.separarPar(xs, umbral)(x => x % 2 == 0))
    contador.llamadas.get
  }

  def mostrarDos[A](dos: (Conc[A], Conc[A])): (String, String) =
    (mostrar(dos._1), mostrar(dos._2))

  test("separarSec los ejemplos de la tabla") {
    assert(mostrarDos(obj.separarSec(t)(vocal)) == ("(a e)", "(b (c d))"))
    assert(mostrarDos(obj.separarSec(t)(c => c <= 'e')) == ("((a b) (c (d e)))", "."))
    assert(mostrarDos(obj.separarSec(s('z'))(vocal)) == (".", "z"))
    assert(mostrarDos(obj.separarSec(vacia)(vocal)) == (".", "."))
  }

  test("separarSec y separarPar en todas las formas de nivel 0 a 4") {
    val condiciones = List[Int => Boolean](x => x % 2 == 0, x => x < 3, x => x == 5, _ => false)
    assert(hasta4.forall(xs => condiciones.forall(p => {
      val (si, no) = obj.separarSec(xs)(p)
      cumple(si) && cumple(no) &&
        aLista(si) == aLista(xs).filter(p) &&
        aLista(no) == aLista(xs).filter(x => !p(x)) &&
        obj.separarPar(xs, 4)(p) == (si, no)
    })))
  }

  test("separarSec y separarPar evalúan p una vez por elemento") {
    val evaluadas = new AtomicInteger(0)
    val p = (x: Int) => evaluadas.incrementAndGet() > 0 && x % 2 == 0
    obj.separarSec(mitades(0, 50))(p)
    assert(evaluadas.get == 50)
    obj.separarPar(mitades(0, 50), 8)(p)
    assert(evaluadas.get == 100)
  }

  test("separarPar los ejemplos de la tabla") {
    assert(mostrarDos(obj.separarPar(t, 2)(vocal)) == ("(a e)", "(b (c d))"))
    assert(mostrarDos(obj.separarPar(t, 100)(vocal)) == ("(a e)", "(b (c d))"))
    assert(mostrarDos(obj.separarPar(s('a'), 1)(vocal)) == ("a", "."))
    assert(mostrarDos(obj.separarPar(vacia, 0)(vocal)) == (".", "."))
  }

  test("separarPar con diez mil enteros y partes de tamaños muy distintos") {
    val xs = mitades(1, 10001)
    val (si, no) = obj.separarPar(xs, 256)(x => x % 1000 == 0)
    assert(aLista(si) == (1 to 10).toList.map(x => x * 1000))
    assert(no.tam == 9990)
    assert(cumple(si) && cumple(no))
  }

  test("separarPar llama a parallel una vez por cada Nodo con umbral elementos o más") {
    val xs = mitades(0, 8)
    assert(llamadasAParallel(xs, 9) == 0)
    assert(llamadasAParallel(xs, 8) == 1)
    assert(llamadasAParallel(xs, 4) == 3)
    assert(llamadasAParallel(xs, 1) == 7)
  }
}
