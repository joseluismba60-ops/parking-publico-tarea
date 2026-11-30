# Tarea · Parking público · Semáforos, synchronized y monitores

PSP · Tema 6 · 2.º A DAM · 2026/2027 · Nombre y apellidos: Jose Luis Mba

---

## Estado de la tarea

| Nivel | Clase | Qué hay que hacer | Hecho |
| :---: | :--- | :--- | :---: |
| **1** | `Nivel1SinControl` | Ejecutar y observar la condición de carrera | SI |
| **2** | `Nivel2Synchronized` | Parking como monitor con `synchronized` | SI |
| **3** | `Nivel3Semaforos` | Semáforo justo de plazas, coche impaciente y cajero binario | SI |
| **4** | `Nivel4Monitor` | Monitor manual con `while` + `wait()` + `notifyAll()` | SI |

---

## Capturas de pantalla (Niveles en OK)

### Nivel 2: Synchronized
![Nivel 2](nivel2.png)

### Nivel 3: Semáforos
![Nivel 3](nivel3.png)

### Nivel 4: Monitor
![Nivel 4](nivel4.png)

---

## Preguntas «Para pensar»

### Nivel 1: Sin control
1. **Quita la línea `Util.dormir(5);` de `entrar()` y ejecuta diez veces. ¿Sigue fallando siempre? ¿Significa eso que el programa ya es correcto?**  
   No falla en todas las ejecuciones porque la ventana de tiempo en la que se intersecan los hilos se reduce enormemente. Sin embargo, no es correcto: la condición de carrera sigue existiendo de manera latente y fallará de forma impredecible si cambia la velocidad de la CPU o la planificación del sistema operativo.

2. **Si cambias `libres--` por `libres = libres - 1`, ¿se arregla algo? ¿Por qué?**  
   No se arregla nada. Ambas expresiones compilan en las mismas tres instrucciones a nivel de bytecode (lectura, modificación y escritura en memoria). Si dos hilos leen el mismo valor antes de escribir el resultado, se pierde una actualización de la variable.

### Nivel 2: Synchronized
3. **`entrar()` devuelve las plazas que quedan en vez de que el coche las lea después con `getLibres()`. ¿Qué podría pasar si las leyera después?**  
   Ocurriría una lectura inconsistente. Si el hilo consulta la variable `libres` en una instrucción posterior fuera del método sincronizado de entrada, otro coche podría haber entrado o salido justo en medio, mostrando una cifra que no coincide con el estado exacto en el momento del acceso.

4. **Quita `synchronized` solo de `salir()`. ¿Qué comprobación puede fallar ahora?**  
   Falla tanto el recuento final de plazas como la visibilidad entre hilos. Al no sincronizarse el incremento en `salir()`, se producen condiciones de carrera al modificar la variable y no se garantiza que los cambios sean visibles de inmediato para los hilos que leen con `getLibres()`.

### Nivel 3: Semáforos
5. **Cambia `new Semaphore(PLAZAS, true)` por `new Semaphore(PLAZAS)`. Ejecuta varias veces. ¿Siguen entrando en orden de llegada? ¿Qué problema podría aparecer con muchos coches?**  
   No se garantiza el orden estricto de llegada (FIFO). Al desactivar la equidad (`fairness = true`), el planificador puede asignar permisos a cualquier hilo, provocando potencialmente **inanición** (*starvation*) en algunos hilos que podrían quedarse esperando indefinidamente.

6. **Mueve `plazas.release()` fuera del `finally`, justo después de pagar. Con el código actual sigue funcionando. ¿En qué situación dejaría de hacerlo?**  
   Dejaría de funcionar si ocurre una excepción no controlada mientras el coche está aparcado o pagando. En ese caso, la instrucción `release()` no se ejecutaría nunca, perdiendo el permiso permanentemente y reduciendo la capacidad del parking.

7. **¿Qué pasaría si el cajero fuera `new Semaphore(2)` o `new Semaphore(0)`?**
    - Con `Semaphore(2)`: Permitiría que dos coches pagaran al mismo tiempo, perdiendo la exclusión mutua en la caja registradora.
    - Con `Semaphore(0)`: Ningún coche obtendría permisos para pagar, provocando un **interbloqueo** (*deadlock*) en el que todos quedarían bloqueados.

### Nivel 4: Monitor con `wait()` y `notifyAll()`
8. **En el panel, ¿en qué estado está un coche que espera plaza? ¿Y uno que está aparcado? ¿Por qué no son el mismo?**
    - El coche que espera plaza está en estado **`WAITING`** (o `TIMED_WAITING`), tras haber liberado el monitor con `wait()`.
    - El coche aparcado está en estado **`TIMED_WAITING`** o **`RUNNABLE`** durante la simulación de tiempo (`Util.dormir(100)`). No son iguales porque el primero está bloqueado explícitamente a la espera de que cambie una condición lógica.

9. **Cambia `notifyAll()` por `notify()`. Aquí sigue funcionando: todos los que esperan quieren lo mismo, una plaza. ¿En qué tipo de programa dejaría de funcionar? Piensa en el productor-consumidor.**  
   Dejaría de funcionar en arquitecturas con diferentes tipos de condiciones (como Productor-Consumidor con búfer acotado). Con `notify()`, el monitor despierta a un único hilo arbitrario; si un productor despierta a otro productor cuando el búfer está lleno, este volverá a dormirse y no se notificará a ningún consumidor, bloqueando la ejecución (*signal loss*).

10. **Cambia el `while` por `if` y ejecuta muchas veces. Probablemente no falle. ¿Quiere eso decir que es correcto?**  
    No, no es correcto. El uso de `if` no protege frente a **despertamientos espurios** (*spurious wakeups*) o carreras al reanudar la ejecución. Si dos hilos son despertados por `notifyAll()`, el primero ocupará la plaza disponible y el segundo, sin volver a verificar la condición en el bucle, decrementará `libres` dejando la variable en valores negativos.

---

## Uso de Inteligencia Artificial

Se ha utilizado inteligencia artificial como herramienta de apoyo para verificar la correcta implementación de los patrones de concurrencia (`Semaphore`, `synchronized` y `wait/notifyAll`). 