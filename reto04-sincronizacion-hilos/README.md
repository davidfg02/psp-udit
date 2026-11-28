# UDITflix - Gestor de transcodificación

**Módulo:** 0490 - Programación de Servicios y Procesos (PSP)  
**Reto:** 04 - Prueba A

## 1. Problema y objetivo

UDITflix necesita transcodificar seis tráilers de forma concurrente, pero únicamente dispone de dos plazas de procesamiento simultáneo.

El objetivo es desarrollar un programa en Java que controle el acceso al recurso compartido, gestione la espera de las tareas cuando no haya plazas disponibles y garantice la liberación de las plazas al finalizar cada operación.

Los tiempos de transcodificación se simulan mediante `Thread.sleep()`.

| Tráiler | Duración simulada (ms) |
|---|---:|
| intro.mp4 | 1400 |
| teaser.mp4 | 2100 |
| episodio-1.mp4 | 1800 |
| creditos.mp4 | 900 |
| avance.mp4 | 1200 |
| final.mp4 | 1600 |

## 2. Planificación

1. Crear los seis tráilers y almacenarlos en una lista.
2. Implementar el gestor del recurso compartido con dos plazas.
3. Gestionar la ejecución concurrente mediante ExecutorService.
4. Recuperar los resultados mediante Future.
5. Registrar los estados de las tareas y contabilizar las transcodificaciones completadas.
6. Garantizar la liberación segura de las plazas mediante finally.
7. Realizar tres ejecuciones para comprobar el funcionamiento del programa.

## 3. Arquitectura

El proyecto está desarrollado en Java 17 utilizando Maven e IntelliJ IDEA.

Todas las clases pertenecen al paquete `org.example`.

### Estructura del proyecto

```text
src/main/java/org/example/
├── Main.java
├── Trailer.java
├── Estado.java
├── GestorTranscodificacion.java
└── TareaTranscodificacion.java
```

### Clases

| Clase | Descripción |
|---|---|
| Main | Contiene el método principal, crea las tareas, gestiona el pool de hilos y muestra los resultados. |
| Trailer | Almacena el nombre y la duración simulada de cada tráiler. |
| Estado | Enumeración que contiene los posibles estados de una tarea. |
| GestorTranscodificacion | Controla la reserva y liberación de las dos plazas disponibles. |
| TareaTranscodificacion | Ejecuta la transcodificación simulada y actualiza los estados de cada tarea. |

## 4. Conceptos y funcionamiento

### 4.1. Recurso compartido y sincronización

El gestor de transcodificación controla un máximo de dos operaciones simultáneas.

Se utiliza `synchronized` para proteger los métodos de reserva y liberación de plazas, evitando que varios hilos modifiquen simultáneamente el número de operaciones activas.

Cuando las dos plazas están ocupadas, los hilos deben esperar mediante `wait()`.

La disponibilidad se comprueba mediante un `while` en lugar de un `if`, ya que cuando un hilo despierta debe comprobar nuevamente si existe una plaza disponible.

Cuando una tarea termina, libera su plaza y se ejecuta `notifyAll()` para avisar a los hilos que están esperando.

### 4.2. ExecutorService y Future

Se utiliza `ExecutorService` para gestionar un pool de seis hilos.

Aunque existen seis hilos, únicamente dos pueden realizar una transcodificación simultáneamente, debido al límite establecido por el gestor.

Las tareas se envían mediante `submit()` y los objetos `Future<String>` devueltos se almacenan en una lista.

Mediante `get()` se recupera el resultado de cada tarea.

Finalmente, se utiliza `shutdown()` para cerrar el pool y `awaitTermination()` para esperar a que finalice su ejecución.

### 4.3. Seguimiento de las tareas

Se utiliza `AtomicInteger` para contabilizar las transcodificaciones completadas de forma segura entre los diferentes hilos.

También se utiliza `ConcurrentHashMap` para almacenar y actualizar el estado de cada tráiler.

Los estados definidos son:

- `PENDIENTE`: la tarea ha sido enviada.
- `EN_ESPERA`: la tarea está esperando una plaza disponible.
- `TRANSCODIFICANDO`: la tarea está procesando el vídeo.
- `COMPLETADO`: la tarea ha terminado correctamente.
- `INTERRUMPIDO`: la tarea ha sufrido una interrupción.

El gestor registra también el máximo de transcodificaciones simultáneas observado durante la ejecución.

### 4.4. Liberación segura de las plazas

Para garantizar que una plaza se libera correctamente, se utiliza un bloque `finally`.

La variable booleana `plazaReservada` permite comprobar si la tarea ha reservado una plaza antes de liberarla.

```java
finally {
    if (plazaReservada) {
        gestor.liberar(trailer.nombre());
    }
}
```

De esta forma, aunque se produzca una excepción o una interrupción, la plaza reservada se libera correctamente.

Si una tarea es interrumpida mientras está esperando y todavía no ha reservado ninguna plaza, no se realiza ninguna liberación.

### 4.5. Interbloqueo (deadlock)

El interbloqueo se produce cuando dos o más tareas quedan bloqueadas esperando recursos que están siendo utilizados por otras tareas bloqueadas.

Por ejemplo, tenemos dos tareas, A y B, y dos recursos compartidos: Catálogo y Almacén.

1. La tarea A adquiere el recurso Catálogo.
2. La tarea B adquiere el recurso Almacén.
3. La tarea A intenta adquirir Almacén, pero está ocupado por B.
4. La tarea B intenta adquirir Catálogo, pero está ocupado por A.

```text
Tarea A posee Catálogo y espera Almacén.
Tarea B posee Almacén y espera Catálogo.
```

Ambas tareas quedan esperando indefinidamente porque ninguna puede continuar ni liberar el recurso que tiene reservado.

Para evitar este problema, se puede establecer un orden global de adquisición de los recursos.

Por ejemplo:

```text
1. Catálogo
2. Almacén
```

Si todas las tareas adquieren los recursos siguiendo el mismo orden, se evita la espera circular y, por tanto, el interbloqueo provocado por este caso.

### 4.6. Inanición (starvation)

La inanición se produce cuando un hilo permanece esperando indefinidamente para acceder a un recurso porque otros hilos consiguen acceder antes que él de forma repetida.

En este programa, cuando se ejecuta `notifyAll()`, todos los hilos que están esperando despiertan y compiten por conseguir una plaza disponible.

El uso de `synchronized` no garantiza que los hilos accedan al recurso siguiendo su orden de llegada.

Por tanto, una política de acceso no justa podría provocar que una tarea que lleva mucho tiempo esperando siga sin conseguir una plaza mientras otras tareas acceden antes que ella.

## 5. Instrucciones de ejecución

### Requisitos

- Java 17.
- IntelliJ IDEA.
- Maven.

### Pasos

1. Descargar o clonar el repositorio de GitHub.
2. Abrir el proyecto en IntelliJ IDEA.
3. Configurar el JDK 17.
4. Abrir la clase `Main.java`.
5. Ejecutar el método `main()`.
6. Comprobar los cambios de estado de las tareas en la consola.
7. Comprobar que el máximo de transcodificaciones simultáneas no supera dos y que todas las tareas finalizan correctamente.

## 6. Diario de decisiones

| Decisión | Justificación |
|---|---|
| Utilizar una lista de tráilers | Evitar repetir el código para cada vídeo. |
| Utilizar una clase Trailer tradicional | Almacenar el nombre y la duración mediante atributos, constructor y métodos de acceso. |
| Utilizar seis hilos | Permitir que las seis tareas compitan por las dos plazas disponibles. |
| Limitar el recurso a dos plazas | Cumplir el requisito de procesamiento simultáneo. |
| Utilizar synchronized | Proteger el acceso al recurso compartido. |
| Utilizar while en lugar de if | Comprobar nuevamente la disponibilidad de plazas después de despertar un hilo. |
| Utilizar notifyAll() | Avisar a todos los hilos que están esperando. |
| Utilizar ExecutorService y Future | Gestionar las tareas concurrentes y recuperar sus resultados. |
| Utilizar AtomicInteger | Contabilizar las tareas completadas de forma segura. |
| Utilizar ConcurrentHashMap | Registrar los estados de las tareas de forma segura. |
| Utilizar finally | Garantizar la liberación de las plazas reservadas. |

## 7. Pruebas y evidencias

Se deben realizar tres ejecuciones completas del programa para comprobar que funciona correctamente.

### 7.1. Tabla de resultados

| Dato | Ejecución 1 | Ejecución 2 | Ejecución 3 |
|---|---|---|---|
| Tareas enviadas | 6 | Pendiente | Pendiente |
| Tareas completadas | 6 | Pendiente | Pendiente |
| Máximo simultáneo | 2 | Pendiente | Pendiente |
| Tareas que han esperado | 4 | Pendiente | Pendiente |
| Operaciones activas al finalizar | 0 | Pendiente | Pendiente |
| Estados registrados correctamente | Sí | Pendiente | Pendiente |
| Resultado | OK | Pendiente | Pendiente |

### 7.2. Ejecución 1

En la primera ejecución se han enviado y completado correctamente las seis tareas.

Las tareas que han tenido que esperar por falta de plazas han sido:

- creditos.mp4
- episodio-1.mp4
- avance.mp4
- final.mp4

El máximo de transcodificaciones simultáneas ha sido dos y no han quedado plazas ocupadas al finalizar.

Resumen obtenido en la consola:

```text
=== RESUMEN FINAL ===
Tareas enviadas: 6
Tareas completadas: 6
Máximo simultáneo observado: 2
Operaciones activas al finalizar: 0
intro.mp4: COMPLETADO
teaser.mp4: COMPLETADO
episodio-1.mp4: COMPLETADO
creditos.mp4: COMPLETADO
avance.mp4: COMPLETADO
final.mp4: COMPLETADO
Comprobación final: OK

Process finished with exit code 0
```

**Evidencia:** pendiente de adjuntar captura de consola.

### 7.3. Ejecución 2

Pendiente de realizar y adjuntar evidencia.

### 7.4. Ejecución 3

Pendiente de realizar y adjuntar evidencia.

## 8. Reflexión técnica

Durante el desarrollo de este reto he trabajado con la ejecución concurrente de tareas y la sincronización de hilos para controlar el acceso a un recurso compartido.

He comprendido la importancia de utilizar `synchronized` para evitar problemas cuando varios hilos acceden al mismo recurso, así como el funcionamiento de `wait()` y `notifyAll()` para gestionar la espera de las tareas.

También he aprendido que es necesario utilizar `while` para comprobar la disponibilidad de las plazas cada vez que un hilo despierta.

El uso de `ExecutorService` y `Future` permite gestionar la ejecución de las tareas y recuperar sus resultados, mientras que `AtomicInteger` y `ConcurrentHashMap` permiten realizar el seguimiento de forma segura.

Por último, el bloque `finally` permite garantizar que las plazas reservadas se liberen incluso cuando se produce una interrupción o una excepción.

En la primera ejecución se ha comprobado que las seis tareas finalizan correctamente, que el máximo de operaciones simultáneas no supera dos y que todas las plazas quedan disponibles al finalizar.

El orden de ejecución de los tráilers puede variar entre diferentes ejecuciones debido a la concurrencia de los hilos.

## 9. Vídeo de defensa técnica

**Enlace al vídeo:** pendiente de añadir.