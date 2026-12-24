# La inversión conserva el nivel

**Propiedad.** Para todo árbol `xs` de tipo `Conc[A]`:

```
invertir(xs).nivel = xs.nivel
```

La demostración es por inducción estructural sobre `xs`. En cada renglón se
escribe a la derecha qué lo justifica: la definición de `invertir`, la
definición de `nivel`, la hipótesis de inducción o una propiedad de `max`.

## Base

`Vacia` y `Simple` no tienen hijos.

Para `xs = Vacia()`:

```
invertir(Vacia()).nivel
  = ...                          por ...
```

Para `xs = Simple(x)`:

```
invertir(Simple(x)).nivel
  = ...                          por ...
```

## Hipótesis de inducción

Sea `xs = Nodo(l, r)`. Se supone que la propiedad vale para:

- `l`, es decir: ...
- `r`, es decir: ...

## Paso

Hay que llegar a `Nodo(l, r).nivel`:

```
invertir(Nodo(l, r)).nivel
  = ...                          por ...
  = ...                          por ...
  = ...                          por ...
  = ...                          por ...
  = Nodo(l, r).nivel             por ...
```

## Consecuencia

Si `xs` cumple los dos invariantes, `invertir(xs)` también los cumple.

- Primer invariante, ninguna `Vacia` debajo de un `Nodo`: ...
- Segundo invariante, los niveles de los hijos difieren a lo sumo en 1. Use la
  propiedad que acaba de demostrar: ...
