# Rediseño visual de Paint JavaFX

Aprobado el 2026-12-28: tema claro, con vista previa de la figura al dibujar.

## Objetivo

Que la aplicación se vea moderna y cuidada sin cambiar figuras, efectos ni operaciones.

## Enfoques considerados

- **Tema claro (elegido):** el lienzo blanco se integra con los paneles y las capturas quedan bien en el README.
- **Tema oscuro:** destaca más las figuras, pero contrasta mucho con el lienzo, que debe ser blanco porque los bordes son negros.

## Diseño

- Izquierda: herramientas con ícono y nombre; "Borrar" separado y en rojo.
- Derecha: panel único con relleno, borde, formato, efectos y operaciones. Tiene scroll si la ventana es baja.
- Centro: lienzo como hoja blanca con margen. Abajo: barra de estado fina.
- Título "Paint JavaFX" y diálogos con el mismo estilo.
- "Borrar" y las operaciones son botones comunes, no quedan hundidos.
- Color de relleno inicial: `#FFD54A`.
- Vista previa: al arrastrar con una herramienta de figura se dibuja la figura que se crearía al soltar, con su relleno, borde y efectos. No se agrega al lienzo hasta soltar.

## Restricciones

- El backend no cambia. No se agregan dependencias.
- `Rectangle` y `Square` modifican los puntos que reciben: cada figura se crea con copias de los puntos.

## Plan

1. `Theme.java` y `styles.css`: carga de estilos para la ventana y los diálogos.
2. `ToolIcon.java`: íconos vectoriales.
3. `PaintPane.java`: paneles nuevos, botones comunes y vista previa.
4. `AppLauncher`, `MainFrame`, `AppMenuBar` y `StatusPane`: título y estilos.
5. Verificar: arrastre hacia los cuatro lados, soltar, efectos, selección, borrado, ventana mínima y diálogos.
6. README: captura nueva y paso para copiar `styles.css`.

## Fuera de alcance

Tema oscuro, deshacer, atajos de teclado y cambios en los textos de las figuras.
