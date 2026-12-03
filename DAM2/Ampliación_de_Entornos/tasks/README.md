# Gestor de Tareas

Proyecto de consola en Java 8 (Maven) para gestionar tareas por proyectos, refactorizado para eliminar la Obsesion por los Tipos Primitivos.

## Comandos

```
view by project | view by date | view by deadline
today
add project <nombre>
add task <proyecto> [id=<ID>] <descripcion>
check <ID> | uncheck <ID> | delete <ID>
deadline <ID> <aaaa-mm-dd>
help | quit
```

- El ID personalizado solo admite letras y numeros. Si no se escribe `id=`, se genera un numero automatico (que salta los ya usados).
- `view by project` sustituye al antiguo `show`.

## Estructura

- `domain`: el modelo del negocio. No sabe nada de la consola.
- `infrastructure`: la consola (leer comandos y escribir resultados).
- `TaskList`: clase principal, solo conecta las piezas.

## Decisiones de modelado

**Objetos de valor:** `TaskId` (valida que sea alfanumerico), `ProjectName`, `Description`, `Day`, `Deadline` (puede no existir, y las tareas sin fecha se ordenan al final) y `Status` (PENDING/DONE).

**Entidades:** `Task`, `Project` y `ToDoList` (es el agregado que guarda los proyectos y genera los IDs).

**Nada de primitivos en el dominio:** los metodos publicos del dominio solo reciben y devuelven objetos. Para sacar datos sin getters, los objetos de valor tienen `exportTo(Consumer<String>)`. Las unicas excepciones son `equals`, `hashCode` y `compareTo`, que exige Java.
En lugar de metodos que devuelven `boolean`, se usan metodos de tipo "haz esto si..." (`ifPending`, `ifDueOn`, `ifPendingAndDueOn`).

**Objetos vs. registros:** `TaskRecord` y `GroupRecord` son registros (solo datos, sin logica) que el dominio le entrega a la consola. Los objetos con comportamiento (`Task`, etc.) no tienen getters de primitivos.

**Aislamiento de la infraestructura:** el dominio define el puerto `TaskPresenter` (para mostrar) y `Calendar` (para saber el dia de hoy). La consola los implementa (`ConsolePresenter`, `SystemCalendar`). En los tests se cambia `Calendar` por uno falso (`FixedCalendar`). Solo `infrastructure` convierte texto a objetos de dominio y los errores del dominio (excepciones) a mensajes.

**Extensibilidad (abierto/cerrado):** cada forma de mostrar tareas es una clase que implementa `View` (`ProjectView`, `CreationDateView`, `DeadlineView`, `TodayView`). Para anadir una vista nueva se crea otra clase y se registra en `CommandInterpreter`, sin tocar `ToDoList`.

**CQS:** los comandos (`check`, `delete`, `changeDeadline`, ...) no devuelven nada. La unica excepcion consciente es el metodo privado que genera el siguiente ID libre.

## Pruebas

- `ApplicationTest`: pruebas de sistema (entrada/salida de consola) con un calendario fijo.
- `domain/*Test`: pruebas unitarias de `TaskId`, `Deadline` y `ToDoList`.

Se ejecutan con `mvn test` o en Eclipse con *Run As > JUnit Test*.

## Usar en Eclipse

*File > Import > Maven > Existing Maven Projects* y elegir la carpeta `tasks`.
