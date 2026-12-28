package src.frontend;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * Íconos vectoriales de las herramientas. El color se define en la hoja de estilos.
 */
public enum ToolIcon{
    SELECT("M3 2 L13.5 7 L8.7 8.7 L7 13.5 Z"),
    RECTANGLE("M1.5 4 H14.5 V12 H1.5 Z"),
    SQUARE("M3 3 H13 V13 H3 Z"),
    CIRCLE("M8 2 A6 6 0 1 0 8 14 A6 6 0 1 0 8 2 Z"),
    ELLIPSE("M8 4 A6.5 4 0 1 0 8 12 A6.5 4 0 1 0 8 4 Z"),
    DELETE("M2.5 4.5 H13.5 M6 4.5 V2.5 H10 V4.5 M4 4.5 L4.6 13.5 H11.4 L12 4.5 M6.7 7 V11 M9.3 7 V11");

    private static final double SIZE = 18;
    private final String path;

    ToolIcon(String path){
        this.path = path;
    }

    /**
     * Crea un nodo con el ícono, centrado en un espacio de tamaño fijo para alinear los textos.
     *
     * @return      Nuevo nodo listo para usar en un botón.
     */
    public Node createNode(){
        SVGPath shape = new SVGPath();
        shape.setContent(path);
        shape.getStyleClass().add("tool-icon");
        StackPane box = new StackPane(shape);
        box.setMinSize(SIZE, SIZE);
        box.setPrefSize(SIZE, SIZE);
        box.setMaxSize(SIZE, SIZE);
        return box;
    }
}
