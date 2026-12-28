# Paint JavaFX

Una aplicación para dibujar figuras geométricas, escrita en Java. La lógica de las figuras está separada por completo de JavaFX (modelo agnóstico de la interfaz gráfica).

![Paint JavaFX con cuatro figuras, una aclarada y otra con borde punteado](docs/screenshot.png)

Trabajo práctico de Programación Orientada a Objetos, [ITBA](https://www.itba.edu.ar/).

## Funciones

- **Dibujar:** rectángulos, cuadrados, círculos y elipses, con vista previa mientras arrastrás.
- **Editar:** seleccionar, mover, borrar y cambiar el color de relleno o el tipo de borde.
- **Copiar formato:** de una figura a otra.
- **Aplicar efectos:** aclarar, oscurecer y espejar en horizontal o vertical.
- **Transformar:** dividir una figura a lo ancho o a lo alto, multiplicarla o trasladarla.

## Ejecutar

Necesitás **JDK 25** y el [SDK de JavaFX](https://gluonhq.com/products/javafx/).

Definí `JAVAFX` con la ruta a la carpeta `lib` del SDK y después:

```bash
javac --module-path "$JAVAFX" --add-modules javafx.controls -encoding UTF-8 -d build $(find src -name "*.java")
cp src/frontend/styles.css build/src/frontend/
java --module-path "$JAVAFX" --add-modules javafx.controls -cp build src.frontend.AppLauncher
```

Si falta `styles.css` en `build`, la aplicación funciona igual, pero con el estilo por defecto de JavaFX.

## Arquitectura

| Paquete | Responsabilidad |
| --- | --- |
| `backend` | Estado del lienzo e interfaces que usan las figuras |
| `backend/model` | Figuras, bordes, colores y efectos |
| `frontend` | Ventana de JavaFX, herramientas, estilos y manejo del mouse |

## Autores

Mateo Andrioli, Santino Giambelluca, Franco Pedretti e Ignacio Andreotti.

## Licencia

[MIT](LICENSE.md)
