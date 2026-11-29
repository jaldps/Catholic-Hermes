# T-074 · Leer y sus lectores en Catholic1

Base `fork/ext/T-073` en `80755a5`. Consulté el buzón, `AGENTS.md`, el informe de T-073 y la especificación aprobada `CATHOLIC1.md`. La URL de la maqueta devolvió la página contenedora y no pude verificar el contenido de la maqueta en ella. Usé el plano escrito §7.

## 1. Leer

«Leer» sigue el banner común y el selector Biblia, Misa y Estudio. La tarjeta destacada abre el libro y capítulo guardados o Juan 1 en la primera visita. Su control de audio sigue disponible si falla la imagen. De noche se ve marfil con glifo marino. La primera revisión detectó el recorte del rostro de San Juan y reajusté el encuadre. Debajo van Misa, el buscador, el canon y sus libros. El filtro ya identifica el índice y los Testamentos usan `title3`. Tras los libros quedan Catecismo y los planes, que abren las pantallas existentes. Al volver de una lectura de un plan bíblico se conserva su día.

Capturas verticales al 60 % en [leer](T-074-shots/leer), Día y Noche, arriba, desplazada y al final del índice. Los métodos de captura acotados `appleLight` y `appleDark` completaron correctamente y la compilación Kotlin terminó en ese mismo perfil.

El crítico señaló que el acceso a Misa y su segmento comparten destino. Conservo los dos porque T-074 pide la fila en el plano y el selector de tres opciones. El coordinador puede decidir si se unifican en una revisión posterior. Los tags `bible_continue_reading`, `bible_hero_photo`, `bible_continue_title` y `bible_continue_listen` se movieron a los elementos equivalentes de la tarjeta común.
