# Tarea 2 | Entrega Parcial 3

## Proyecto

El objetivo de esta entrega parcial es implementar el sistema de interacciones entre las
entidades que han creado hasta ahora. Deberá diseñar las abstracciones que le permitan
conectar las acciones diseñadas con las entidades que poseen y ejecutan acciones (las
fuentes, sección 4.1 del enunciado) y aquellas entidades que reciben dichas acciones (los
objetivos, sección 4.2). En adelante nos referiremos a ellas como `Source` y `Target`,
respectivamente, aunque puede nombrarlas como estime conveniente.

Adicionalmente, podrá poner en marcha su sistema de turnos en su `GameController`. Deberá implementar la lógica para que el controlador pueda manejar el progreso de los turnos.

### Sistema de acciones

Identifique las clases en su estructura que deberían ser fuentes de acciones, y/u
objetivos de estas, y extienda apropiadamente su estructura con las abstracciones que
diseñó según corresponda, basándose en el patrón Double Dispatch.

El sistema entero de acciones se basa en su método más esencial: `doAction`. Dada una
acción y un objetivo de acción, el objetivo recibirá los efectos que indique dicha acción.
Nótese que esto dependerá tanto del tipo concreto del Source, del tipo concreto de la
acción, y del tipo concreto del Target. El desafío de esta entrega parcial (y el más
importante de la Tarea 2) consiste en lograr desambiguar el tipo de estas 3 entidades.

**Recuerde que debe testear todas las funcionalidades que implemente.**

### GameController

Su clase `GameController` deberá ser capaz de manejar (mediante métodos propios) la siguiente lógica:

- Conocer a la unidad que está jugando su turno actualmente.
- Decidir qué unidad jugará el siguiente turno.
- Conocer las acciones disponibles para una unidad en particular.
- Ejecutar una acción de una unidad contra un objetivo.
- Reiniciar el estado del juego.

Esto permitirá llevar un conteo oficial del flujo de turnos del juego*.

*Por ahora considere que el juego es un loop infinito de turnos, cómo finalizar el juego
se verá más adelante.

## Git

El trabajo realizado para esta entrega se debe realizar en una nueva rama que deberá
llamar ``entrega-parcial-3``:

1. Asegúrese de estar en la rama más reciente de su trabajo. Puede usar el comando
``git checkout <last_branch>`` para cambiarse de rama, donde `<last_branch>` es la
rama de su última entrega.

2. Utilice el comando ``git branch <branch_name>`` para crear la rama. En este caso, sería
``git branch entrega-parcial-3``.

3. Recuerde que para que su progreso pueda ser almacenado en dicha rama, debe cambiarse de
rama utilizando el comando ``git checkout <branch_name>``. En este caso, sería
``git checkout entrega-parcial-3``.

*Tenga en cuenta que el cuerpo docente tiene acceso total a su repositorio.*

## Entrega

Para subir su Entrega Parcial, deberá crear un *pull request* desde la rama
``entrega-parcial-3`` a la rama ``main`` llamado ``Tarea 2 - Entrega Parcial 3``.

Es importante que **no hagan merge** de la rama ``entrega-parcial-3`` a la rama ``main`` 
para que el cuerpo docente pueda revisar su *pull request*.

Por *U-Cursos* debe entregar un único archivo llamado ``entrega-parcial-3.txt`` con el
siguiente contenido:

```
Nombre: <Nombre completo>
Pull Request: <Link del pull request>
```

No cumplir con el formato pedido de una Entrega Parcial podría llevar a no ser
considerada, y para una Entrega Final, tiene descuentos en su nota final.

