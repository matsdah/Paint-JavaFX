package src.frontend;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import java.net.URL;
import java.util.List;

/**
 * Centraliza la apariencia de la aplicación: la hoja de estilos y el color de relleno inicial.
 */
public final class Theme{

    public static final Color DEFAULT_FILL = Color.web("#FFD54A");
    private static final String STYLESHEET = "styles.css";

    private Theme(){
    }

    /**
     * Aplica la hoja de estilos a la escena principal.
     *
     * @param scene     Escena de la ventana.
     */
    public static void apply(Scene scene){
        addStylesheet(scene.getStylesheets());
    }

    /**
     * Aplica la hoja de estilos a un diálogo, lo asocia a su ventana y le quita el ícono por defecto.
     *
     * @param dialog    Diálogo a mostrar.
     * @param owner     Ventana desde la que se abre.
     */
    public static void apply(Dialog<?> dialog, Window owner){
        dialog.initOwner(owner);
        dialog.setGraphic(null);
        addStylesheet(dialog.getDialogPane().getStylesheets());
    }

    private static void addStylesheet(List<String> stylesheets){
        URL url = Theme.class.getResource(STYLESHEET);
        if(url == null){
            System.err.println("No se encontró " + STYLESHEET + ": se usa el estilo por defecto de JavaFX.");
            return;
        }
        stylesheets.add(url.toExternalForm());
    }
}
