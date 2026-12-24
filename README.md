# Ejercicio 17. Conc-trees

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Cinco puntos sobre un árbol que se parte en $O(1)$ y se une en $O(\log n)$.
Primero se baja por él para leer y cambiar una posición; después se invierte
y se demuestra que la inversión conserva el nivel; luego se escribe la mitad
que falta de la unión, y con la unión completa se quita un elemento y se
separan los elementos en dos árboles, en paralelo.

## El tipo `Conc`

`Conc.scala` ya trae el árbol. Los elementos están en las hojas y cada `Nodo`
guarda su nivel y su tamaño, que se calculan una sola vez, al crearlo:

```scala
sealed trait Conc[A] {
  def nivel: Int
  def tam: Int
}
case class Vacia[A]() extends Conc[A]                         // nivel 0, tam 0
case class Simple[A](x: A) extends Conc[A]                    // nivel 0, tam 1
case class Nodo[A](izq: Conc[A], der: Conc[A]) extends Conc[A]
```

El nivel de un `Nodo` es uno más que el mayor de los niveles de sus hijos. Un
Conc-tree cumple dos invariantes:

1. `Vacia` nunca está debajo de un `Nodo`.
2. En cada `Nodo`, los niveles de los dos hijos difieren a lo sumo en 1.

El mismo archivo trae `aLista`, que devuelve los elementos de izquierda a
derecha; `mostrar`, que escribe un paréntesis por cada `Nodo` y un punto por
`Vacia`; y `cumple`, que revisa los dos invariantes.

## Unir dos árboles

Si los niveles difieren a lo sumo en 1, basta un `Nodo` encima de los dos. Si
no, el más bajo entra por un extremo del más alto. Esa bajada tiene tres
salidas, y `unirDer`, que ya está escrita, las muestra para el caso en que
`xs` es el más alto:

| Forma de `xs = Nodo(l, r)` | Lo que se une primero | Resultado |
|---|---|---|
| `l` es tan alto como `r`, o más | `u = r` con `ys` | `Nodo(l, u)` |
| `r = Nodo(rl, rr)` es más alto y `u` queda más bajo que `l` | `u = rr` con `ys` | `Nodo(l, Nodo(rl, u))` |
| `r = Nodo(rl, rr)` es más alto y `u` no queda más bajo que `l` | `u = rr` con `ys` | `Nodo(Nodo(l, rl), u)` |

Aquí la unión devuelve además cuántas llamadas a `unir` hizo, contando la
primera y las recursivas:

```scala
case class Union[A](arbol: Conc[A], llamadas: Int)
```

## `parallel`

El paquete `common` trae la primitiva `parallel`, que evalúa sus dos
argumentos al tiempo y devuelve la pareja de resultados:

```scala
import common._

parallel[A, B](a: => A, b: => B): (A, B)
```

## Lo que hay que resolver

El código va en `app/src/main/scala/taller/Ejercicio.scala` y la demostración
del punto 2, en `docs/espejo.md`. Los árboles se escriben como los escribe
`mostrar`, y `t` es `((a b) (c (d e)))`:

```scala
Nodo(Nodo(Simple('a'), Simple('b')),
     Nodo(Simple('c'), Nodo(Simple('d'), Simple('e'))))
```

### Punto 1: leer y cambiar una posición

```scala
def enPosicion[A](xs: Conc[A], i: Int): A
def reemplazar[A](xs: Conc[A], i: Int, x: A): Conc[A]
```

Las posiciones se cuentan desde 0, de izquierda a derecha. En un `Nodo`, el
tamaño del hijo izquierdo dice en cuál de los dos está la posición `i` y qué
posición le corresponde dentro de ese hijo. `enPosicion` devuelve el elemento.
`reemplazar` devuelve un árbol con la misma forma y con `x` en la posición
`i`; el hijo por el que no se baja pasa entero al árbol nuevo.

| Llamada | Resultado |
|---|---|
| `enPosicion(t, 0)` | `'a'` |
| `enPosicion(t, 1)` | `'b'` |
| `enPosicion(t, 2)` | `'c'` |
| `enPosicion(t, 4)` | `'e'` |
| `enPosicion(Simple('z'), 0)` | `'z'` |
| `reemplazar(t, 0, 'x')` | `((x b) (c (d e)))` |
| `reemplazar(t, 3, 'x')` | `((a b) (c (x e)))` |
| `reemplazar(Simple('z'), 0, 'x')` | `x` |

Fuera de rango las dos lanzan `IllegalArgumentException`; el `require` ya está
en el esqueleto. Una de las pruebas lee la última posición de un árbol de
$2^{30}$ elementos, que ocupa pocos nodos porque los hijos se comparten. Pasar
ese árbol a una lista agota la memoria.

### Punto 2: el espejo

```scala
def invertir[A](xs: Conc[A]): Conc[A]
def esEspejo[A](xs: Conc[A])(g: Conc[A] => Conc[A]): Boolean
```

`invertir` intercambia los dos hijos de cada `Nodo`, en todos los niveles.
`esEspejo` recibe un árbol y una función `g`, y dice si `g(xs)` cumple tres
condiciones: tiene el mismo nivel que `xs`, cumple los dos invariantes y sus
elementos son los de `xs` en orden inverso. Aquí sí se usa `aLista`, y también
`reverse`.

| Llamada | Resultado |
|---|---|
| `invertir(t)` | `(((e d) c) (b a))` |
| `invertir(Simple('z'))` | `z` |
| `invertir(Vacia())` | `.` |
| `esEspejo(t)(xs => invertir(xs))` | `true` |
| `esEspejo(t)(xs => xs)` | `false` |
| `esEspejo(Simple('z'))(xs => xs)` | `true` |
| `esEspejo(t)(_ => (((e d) (c b)) a))` | `false` |

En la última fila el árbol va escrito como lo muestra `mostrar`. Tiene el
nivel de `t` y los elementos al revés, pero los hijos de la raíz tienen
niveles 2 y 0.

`esEspejo` comprueba la propiedad en los árboles que se le den. Para todos los
demás hace falta demostrarla: en `docs/espejo.md` está planteada la inducción
estructural de `invertir(xs).nivel = xs.nivel`, con la base, la hipótesis y el
paso por completar.

### Punto 3: la mitad que falta de la unión

```scala
def unirIzq[A](xs: Conc[A], ys: Conc[A]): Union[A]
```

`unir`, `unirDer` y `concat` ya están escritas. Falta `unirIzq`, que responde
cuando `ys` supera a `xs` en 2 niveles o más: `xs` entra por la izquierda de
`ys`. Antes de escribirla, llene en papel la tabla de *Unir dos árboles* para
`ys = Nodo(l, r)`. Son las mismas tres salidas, vistas en el espejo.

Se escribe directamente sobre `ys`. Invertir los dos árboles y llamar a
`unirDer` da el mismo resultado, pero recorre todos los nodos: el hijo derecho
de `ys` pasa entero al resultado, sin copiarse.

| `xs` | `ys` | `arbol` | `llamadas` |
|---|---|---|---|
| `a` | `((b c) (d e))` | `((a (b c)) (d e))` | 2 |
| `(a b)` | `(((c d) e) (f g))` | `(((a b) (c d)) (e (f g)))` | 2 |
| `a` | `(((b (c d)) ((e (f g)) (h i))) ((j (k l)) (m n)))` | `((((a b) (c d)) ((e (f g)) (h i))) ((j (k l)) (m n)))` | 3 |

Cada fila usa una salida distinta en la primera llamada. Las pruebas recorren
además todas las parejas de árboles de nivel 0 a 4 y revisan los invariantes,
el orden, que el nivel suba a lo sumo en 1 y que las llamadas no pasen de la
diferencia de niveles, o de una si esa diferencia es 0.

### Punto 4: quitar un elemento

```scala
def quitarEn[A](xs: Conc[A], i: Int): Conc[A]
```

Devuelve el árbol sin el elemento de la posición `i`. Se baja como en el punto
1, y al regresar hay que decidir con qué se juntan los dos hijos. El hijo que
perdió un elemento puede haber bajado de nivel, o ser ahora `Vacia`.

| Llamada | Resultado |
|---|---|
| `quitarEn(t, 0)` | `((b c) (d e))` |
| `quitarEn(t, 2)` | `((a b) (d e))` |
| `quitarEn(t, 4)` | `((a b) (c d))` |
| `quitarEn(Nodo(Simple('a'), Simple('b')), 1)` | `a` |
| `quitarEn(Simple('z'), 0)` | `.` |

La primera fila necesita `unirIzq`. Fuera de rango lanza
`IllegalArgumentException`, y ese `require` también está escrito.

### Punto 5: separar en dos árboles

```scala
def separarSec[A](xs: Conc[A])(p: A => Boolean): (Conc[A], Conc[A])
def separarPar[A](xs: Conc[A], umbral: Int)(p: A => Boolean): (Conc[A], Conc[A])
```

Las dos devuelven una pareja: los elementos que cumplen `p` y los que no, cada
grupo en su orden original y en un árbol que cumple los invariantes. Se hace en
una sola pasada, así que `p` se evalúa una vez por elemento.

`separarSec` no usa paralelismo. `separarPar` resuelve con `separarSec` los
árboles con menos de `umbral` elementos; en los demás, separa los dos hijos de
cada `Nodo` con `parallel`. Cada hijo devuelve una pareja, y con dos parejas
hay que armar una.

| Llamada | Resultado |
|---|---|
| `separarSec(t)(vocal)` | `(a e)` y `(b (c d))` |
| `separarSec(t)(c => c <= 'e')` | `((a b) (c (d e)))` y `.` |
| `separarSec(Simple('z'))(vocal)` | `.` y `z` |
| `separarSec(Vacia())(vocal)` | `.` y `.` |
| `separarPar(t, 2)(vocal)` | `(a e)` y `(b (c d))` |
| `separarPar(t, 100)(vocal)` | `(a e)` y `(b (c d))` |
| `separarPar(Simple('a'), 1)(vocal)` | `a` y `.` |
| `separarPar(Vacia(), 0)(vocal)` | `.` y `.` |

`vocal` dice si un carácter es una vocal. Una de las pruebas cuenta las
llamadas a `parallel`: en un árbol balanceado de 8 elementos son 0 con
`umbral = 9`, 1 con `umbral = 8`, 3 con `umbral = 4` y 7 con `umbral = 1`.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel
app/src/main/scala/taller/
    App.scala          programa de arranque
    Conc.scala         el tipo Conc, Union, aLista, mostrar y cumple
    Ejercicio.scala    aquí va el código de los cinco puntos

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    EjercicioTest.scala   los casos de las cinco tablas

docs/espejo.md         aquí va la demostración del punto 2
```

Su código va en `main`. Las pruebas viven aparte y no se tocan.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
```

Las pruebas arrancan en rojo y el trabajo es ponerlas en verde. Las de los
puntos 4 y 5 usan `concat`, así que varias dependen del punto 3. El informe
completo queda en `app/build/reports/tests/test/index.html`.

## Cómo se trabaja

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. Verifique en **Actions** que la última ejecución quedó en verde.

## Restricciones

Este curso trabaja sin estado mutable: nada de `var`, `while`, `return` ni
variables que cambien. El resultado correcto por el camino equivocado no
cuenta como resultado correcto.

`aLista` se usa en `esEspejo` y en ninguna otra función del ejercicio: los
demás puntos trabajan sobre el árbol.
