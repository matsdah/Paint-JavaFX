package src.frontend;
import javafx.beans.binding.Bindings;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import src.backend.CanvasFigure;
import src.backend.CanvasState;
import src.backend.model.*;
import src.backend.model.Border;
import src.backend.model.effects.EffectType;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import java.util.*;

public class PaintPane extends BorderPane{

	private final CanvasState canvasState;
	private final Canvas canvas = new Canvas(800, 600);
	private final GraphicsContext gc = canvas.getGraphicsContext2D();
	private final JavaFXDrawingContext dc = new JavaFXDrawingContext(gc);

	private final ToggleButton selectionButton = new ToggleButton("Seleccionar");
	private final ToggleButton rectangleButton = new ToggleButton("Rectángulo");
	private final ToggleButton circleButton = new ToggleButton("Círculo");
	private final ToggleButton squareButton = new ToggleButton("Cuadrado");
	private final ToggleButton ellipseButton = new ToggleButton("Elipse");
	private final Button deleteButton = new Button("Borrar");
	private final ChoiceBox<Border> borderStyleChooser = new ChoiceBox<>();
	private final Button copyFormatButton = new Button("Copiar");
	private final Button pasteFormatButton = new Button("Pegar");

	private final Button divideByLengthButton = new Button("Dividir a lo ancho");
	private final Button divideByHeightButton = new Button("Dividir a lo alto");
	private final Button multiplyButton = new Button("Multiplicar");
	private final Button moveToButton = new Button("Trasladar");

	private final CheckBox lightenCheckbox = new CheckBox("Aclarar");
	private final CheckBox darkenCheckbox = new CheckBox("Oscurecer");
	private final CheckBox mirrorHCheckbox = new CheckBox("Espejo horizontal");
	private final CheckBox mirrorVCheckbox = new CheckBox("Espejo vertical");

	private final Map<CheckBox, EffectType> effectMap = new HashMap<>();
	private final Map<ToggleButton, FigureFactory> figureFactories = new HashMap<>();

	private void initializeFigureFactories(){
		figureFactories.put(rectangleButton, Rectangle::new);
		figureFactories.put(circleButton, Circle::new);
		figureFactories.put(squareButton, Square::new);
		figureFactories.put(ellipseButton, Ellipse::new);
	}

	private void initializeEffectMap(){
		effectMap.put(lightenCheckbox, EffectType.LIGHTENED);
		effectMap.put(darkenCheckbox, EffectType.DARKENED);
		effectMap.put(mirrorHCheckbox, EffectType.HORIZONTAL_MIRROR);
		effectMap.put(mirrorVCheckbox, EffectType.VERTICAL_MIRROR);
	}

	private final ColorPicker fillColorPicker = new ColorPicker(Theme.DEFAULT_FILL);

	private Point startPoint;
	/** Figura en construcción: se muestra mientras se arrastra y se agrega al lienzo al soltar. */
	private CanvasFigure previewFigure;
	private CanvasFigure selectedFigure;
	private final StatusPane statusPane;

	private static class FormatClipboard{
		static Color fillColor;
		static Border borderStyle;
	}

	private void initToolButton(ButtonBase button, ToolIcon icon){
		button.setGraphic(icon.createNode());
		button.getStyleClass().add("tool-button");
		button.setMaxWidth(Double.MAX_VALUE);
		button.setCursor(Cursor.HAND);
	}

	private void initPanelButtons(Button... buttons){
		for(Button button : buttons){
			button.getStyleClass().add("panel-button");
			button.setMaxWidth(Double.MAX_VALUE);
			button.setCursor(Cursor.HAND);
		}
	}

	private Label createSectionLabel(String text){
		Label label = new Label(text);
		label.getStyleClass().add("section-label");
		return label;
	}

	private Separator createToolSeparator(){
		Separator separator = new Separator();
		separator.getStyleClass().add("tool-separator");
		return separator;
	}

	/** Ubica dos botones en una misma fila, repartiendo el ancho en partes iguales. */
	private HBox createButtonPair(Button left, Button right){
		HBox row = new HBox(6, left, right);
		for(Button button : List.of(left, right)){
			button.setPrefWidth(0);
			HBox.setHgrow(button, Priority.ALWAYS);
		}
		return row;
	}

	private VBox buildToolPanel(){
		VBox panel = new VBox(selectionButton, createSectionLabel("Figuras"),
				rectangleButton, squareButton, circleButton, ellipseButton,
				createToolSeparator(), deleteButton);
		panel.getStyleClass().add("tool-panel");
		panel.setPrefWidth(140);
		panel.setMinWidth(140);
		return panel;
	}

	private ScrollPane buildPropertiesPanel(){
		VBox panel = new VBox(createSectionLabel("Relleno"), fillColorPicker,
				createSectionLabel("Borde"), borderStyleChooser,
				createSectionLabel("Formato"), createButtonPair(copyFormatButton, pasteFormatButton),
				createSectionLabel("Efectos"), lightenCheckbox, darkenCheckbox, mirrorHCheckbox, mirrorVCheckbox,
				createSectionLabel("Operaciones"), divideByLengthButton, divideByHeightButton,
				createButtonPair(multiplyButton, moveToButton));
		panel.getStyleClass().add("properties-panel");

		ScrollPane scroll = new ScrollPane(panel);
		scroll.getStyleClass().add("properties-scroll");
		scroll.setFitToWidth(true);
		scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		scroll.setPrefWidth(224);
		scroll.setMinWidth(224);
		return scroll;
	}

	private StackPane buildWorkspace(){
		StackPane sheet = new StackPane(canvas);
		sheet.getStyleClass().add("canvas-sheet");
		sheet.setMinSize(0, 0);
		/** Se descuenta el borde de 1px de la hoja a cada lado. */
		canvas.widthProperty().bind(Bindings.max(0, sheet.widthProperty().subtract(2)));
		canvas.heightProperty().bind(Bindings.max(0, sheet.heightProperty().subtract(2)));
		canvas.widthProperty().addListener(evt -> redrawCanvas());
		canvas.heightProperty().addListener(evt -> redrawCanvas());

		StackPane workspace = new StackPane(sheet);
		workspace.getStyleClass().add("workspace");
		workspace.setMinSize(0, 0);
		return workspace;
	}

	/**
	 * Inicializa los componentes de la interfaz, barra de herramientas, botones y manejadores
	 * de eventos.
	 *
	 * @param canvasState 	Gestiona la colección de figuras.
	 * @param statusPane 	Barra de estado para mostrar mensajes de estado.
	 */
	public PaintPane(CanvasState canvasState, StatusPane statusPane){
		this.canvasState = canvasState;
		this.statusPane = statusPane;

		initializeEffectMap();
		initializeFigureFactories();

		ToggleGroup tools = new ToggleGroup();
		for(ToggleButton button : List.of(selectionButton, rectangleButton, squareButton, circleButton, ellipseButton)){
			button.setToggleGroup(tools);
		}
		initToolButton(selectionButton, ToolIcon.SELECT);
		initToolButton(rectangleButton, ToolIcon.RECTANGLE);
		initToolButton(squareButton, ToolIcon.SQUARE);
		initToolButton(circleButton, ToolIcon.CIRCLE);
		initToolButton(ellipseButton, ToolIcon.ELLIPSE);
		initToolButton(deleteButton, ToolIcon.DELETE);
		deleteButton.getStyleClass().add("danger-button");
		selectionButton.setSelected(true);

		initPanelButtons(copyFormatButton, pasteFormatButton, divideByLengthButton, divideByHeightButton,
				multiplyButton, moveToButton);
		pasteFormatButton.setDisable(true);

		borderStyleChooser.getItems().addAll(Border.values());
		borderStyleChooser.setValue(Border.NORMAL);
		borderStyleChooser.setMaxWidth(Double.MAX_VALUE);
		fillColorPicker.setMaxWidth(Double.MAX_VALUE);

		canvas.setOnMousePressed(this::onMousePressed);
		canvas.setOnMouseReleased(this::onMouseRelease);
		canvas.setOnMouseMoved(this::onMouseMoved);
		canvas.setOnMouseDragged(this::onMouseDragged);
		canvas.setOnMouseClicked(this::onMouseClicked);

		deleteButton.setOnAction(event -> onDeleteButton());
		copyFormatButton.setOnAction(event -> onCopyFormatButton());
		pasteFormatButton.setOnAction(event -> onPasteFormatButton());
		borderStyleChooser.setOnAction(event -> onChangeFigureProperty());
		fillColorPicker.setOnAction(event -> onChangeFigureProperty());

		lightenCheckbox.setOnAction(event -> onEffectChanged());
		darkenCheckbox.setOnAction(event -> onEffectChanged());
		mirrorHCheckbox.setOnAction(event -> onEffectChanged());
		mirrorVCheckbox.setOnAction(event -> onEffectChanged());

		divideByLengthButton.setOnAction(event -> onDivideWidth());
		divideByHeightButton.setOnAction(event -> onDivideHeight());
		multiplyButton.setOnAction(event -> onMultiply());
		moveToButton.setOnAction(event -> onMoveTo());

		setLeft(buildToolPanel());
		setCenter(buildWorkspace());
		setRight(buildPropertiesPanel());
		setMinSize(600, 400);
	}

	/**
	 * Muestra al usuario un diálogo de error con un mensaje parametrizado.
	 *
	 * @param s		String de error a mostrar al usuario.
	 */
	private void errorDialog(String s){
		Alert alert = new Alert(Alert.AlertType.ERROR);
		Theme.apply(alert, getScene().getWindow());
		alert.setTitle("¡ERROR!");
		alert.setHeaderText(null);
		alert.setContentText(s);
		alert.showAndWait();
	}

	/**
	 * Verifica si hay una figura seleccionada, actualizando el statusPane.
	 *
	 * @return 		true si hay una figura seleccionada, false sino.
	 */
	private boolean checkForSelectedFigure(){
		if(selectedFigure == null){
			statusPane.updateStatus("Seleccione una figura...");
			return false;
		}
		return true;
	}

	/**
	 * Divide a lo ancho a la figura seleccionada en n partes enteras.
	 * Las divisiones mantienen la misma relacion de altura y anchura.
	 */
	private void onDivideWidth(){
		if(!checkForSelectedFigure()){
			return;
		}
		TextInputDialog dialog = new TextInputDialog();
		Theme.apply(dialog, getScene().getWindow());
		dialog.setTitle("Dividir a lo ancho");
		dialog.setHeaderText(null);
		dialog.setContentText("Ingrese cantidad de divisiones...");
		Optional<String> result = dialog.showAndWait();
		result.ifPresent(nStr -> {
			try{
				int n = Integer.parseInt(nStr);
				canvasState.widthDivide(selectedFigure, n);
				selectedFigure = null;
				redrawCanvas();
			}catch(IllegalArgumentException e){
				errorDialog(e.getMessage());
				statusPane.updateStatus("Entrada inválida.");
			}
		});
	}

	/**
	 * Divide a lo alto a la figura seleccionada en n partes enteras.
	 * Las divisiones mantienen la misma relacion de altura y anchura.
	 */
	private void onDivideHeight(){
		if(!checkForSelectedFigure()){
			return;
		}
		TextInputDialog dialog = new TextInputDialog();
		Theme.apply(dialog, getScene().getWindow());
		dialog.setTitle("Dividir a lo alto");
		dialog.setHeaderText(null);
		dialog.setContentText("Ingrese cantidad de divisiones...");
		Optional<String> result = dialog.showAndWait();
		result.ifPresent(nStr -> {
			try{
				int n = Integer.parseInt(nStr);
				canvasState.heightDivide(selectedFigure, n);
				selectedFigure = null;
				redrawCanvas();
			}catch(IllegalArgumentException e){
				errorDialog(e.getMessage());
				statusPane.updateStatus("Entrada inválida.");
			}
		});
	}

	/**
	 * Crea múltiples copias enteras de la figura seleccionada.
	 * Las copias se desplazan con un offset para evitar un solapamiento.
	 */
	private void onMultiply(){
		if(!checkForSelectedFigure()){
			return;
		}
		TextInputDialog dialog = new TextInputDialog();
		Theme.apply(dialog, getScene().getWindow());
		dialog.setTitle("Multiplicar figura");
		dialog.setHeaderText(null);
		dialog.setContentText("Ingrese la cantidad de copias...");
		Optional<String> result = dialog.showAndWait();
		result.ifPresent(nStr -> {
			try{
				int n = Integer.parseInt(nStr);
				canvasState.multiply(selectedFigure, n);
				redrawCanvas();
			}catch(IllegalArgumentException e){
				errorDialog(e.getMessage());
				statusPane.updateStatus("Entrada inválida.");
			}
		});
	}

	/**
	 * Traslada la figura seleccionada a las coordenadas [x, y] especificadas.
	 */
	private void onMoveTo(){
		if(!checkForSelectedFigure()){
			return;
		}
		TextInputDialog dialog = new TextInputDialog();
		Theme.apply(dialog, getScene().getWindow());
		dialog.setTitle("Trasladar figura");
		dialog.setHeaderText(null);
		dialog.setContentText("Ingrese las coordenadas [X, Y]...");
		Optional<String> result = dialog.showAndWait();
		result.ifPresent(coords -> {
			try{
				String[] parts = coords.split(",");
				if (parts.length != 2) {
					throw new NumberFormatException();
				}
				double x = Double.parseDouble(parts[0].trim());
				double y = Double.parseDouble(parts[1].trim());
				canvasState.moveTo(selectedFigure, new Point(x, y));
				redrawCanvas();
			}catch(NumberFormatException e){
				errorDialog("¡Ingrese coordenadas [X, Y]!");
				statusPane.updateStatus("Entrada inválida.");
			}
		});
	}

	/**
	 * Actualiza el estado de la barra de efectos segun la figura seleccionada.
	 *
	 * @param figure 	Figura cuyos efectos se reflejan en la barra.
	 */
	private void updateEffectCheckboxes(CanvasFigure figure){
		for(Map.Entry<CheckBox, EffectType> entry : effectMap.entrySet()){
			entry.getKey().setSelected(figure.hasEffect(entry.getValue()));
		}
	}

	/**
	 * Agrega o elimina efectos de la figura seleccionada según el estado de la barra.
	 */
	private void onEffectChanged(){
		if(selectedFigure != null){
			for(Map.Entry<CheckBox, EffectType> entry : effectMap.entrySet()){
				if(entry.getKey().isSelected()){
					selectedFigure.addEffect(entry.getValue());
				}else{
					selectedFigure.removeEffect(entry.getValue());
				}
			}
			redrawCanvas();
		}
	}

	/**
	 * Maneja eventos de clickeado dentro del lienzo.
	 *
	 * @param event 	Coordenadas del click.
	 */
	private void onMouseClicked(MouseEvent event){
		if(selectionButton.isSelected()){
			Point eventPoint = new Point(event.getX(), event.getY());
			boolean found = false;
			StringBuilder label = new StringBuilder("Se seleccionó: ");
			for(CanvasFigure figure : canvasState){
				if(figureBelongs(figure, eventPoint)){
					found = true;
					selectedFigure = figure;
					label.append(figure);
				}
			}
			if(found){
				statusPane.updateStatus(label.toString());
				fillColorPicker.setValue(new javafx.scene.paint.Color(selectedFigure.getFillColor().getRed() / 255.0, selectedFigure.getFillColor().getGreen() / 255.0,
						selectedFigure.getFillColor().getBlue() / 255.0, selectedFigure.getFillColor().getOpacity()));
				borderStyleChooser.setValue(selectedFigure.getBorder());
			}else{
				selectedFigure = null;
				statusPane.updateStatus("¡Ninguna figura encontrada!");
			}
			redrawCanvas();
		}
	}

	/**
	 * Maneja eventos de presión, iniciando el dibujo de una figura.
	 *
	 * @param event 	Coordenadas del click presionado.
	 */
	private void onMousePressed(MouseEvent event){
		startPoint = new Point(event.getX(), event.getY());
		if(selectionButton.isSelected()){
			List<CanvasFigure> figuresList = new ArrayList<>();
			for(CanvasFigure fig : canvasState){
				figuresList.add(fig);
			}

			CanvasFigure figureUnderMouse = null;
			for(int i = figuresList.size() - 1; i >= 0; i--){
				CanvasFigure figure = figuresList.get(i);
				if(figure.contains(startPoint)){
					figureUnderMouse = figure;
					break;
				}
			}

			if(figureUnderMouse != null){
				selectedFigure = figureUnderMouse;
				statusPane.updateStatus("Arrastrando: " + selectedFigure);
				updateEffectCheckboxes(selectedFigure);
				redrawCanvas();
			}else{
				if(selectedFigure != null){
					statusPane.updateStatus("Arrastrando: " + selectedFigure);
				}
			}
		}
	}

	/**
	 * Crea la figura de la herramienta activa con el relleno y el borde elegidos.
	 * Se usan copias de los puntos porque algunas figuras modifican los que reciben.
	 *
	 * @param start 	Punto donde se presionó el click.
	 * @param end 		Punto actual del ratón.
	 * @return 			La figura creada, o null si no hay una herramienta de figura activa.
	 */
	private Figure createFigure(Point start, Point end){
		for(Map.Entry<ToggleButton, FigureFactory> entry : figureFactories.entrySet()){
			if(entry.getKey().isSelected()){
				return entry.getValue().create(start.clone(), end.clone(), selectedColor(), borderStyleChooser.getValue());
			}
		}
		return null;
	}

	private Color selectedColor(){
		javafx.scene.paint.Color color = fillColorPicker.getValue();
		return new Color((int) (color.getRed() * 255), (int) (color.getGreen() * 255), (int) (color.getBlue() * 255), color.getOpacity());
	}

	private EnumSet<EffectType> selectedEffects(){
		EnumSet<EffectType> effects = EnumSet.noneOf(EffectType.class);
		for(Map.Entry<CheckBox, EffectType> entry : effectMap.entrySet()){
			if(entry.getKey().isSelected()){
				effects.add(entry.getValue());
			}
		}
		return effects;
	}

	/**
	 * Maneja eventos de liberación del click, creando una nueva figura.
	 *
	 * @param event 	Coordenadas de donde se libera el click.
	 */
	private void onMouseRelease(MouseEvent event){
		previewFigure = null;
		if(selectionButton.isSelected() || startPoint == null){
			return;
		}
		Figure newFigure = createFigure(startPoint, new Point(event.getX(), event.getY()));
		if(newFigure != null){
			canvasState.addFigure(newFigure, lightenCheckbox.isSelected(), darkenCheckbox.isSelected(),
					mirrorHCheckbox.isSelected(), mirrorVCheckbox.isSelected());
		}
		startPoint = null;
		redrawCanvas();
	}

	/**
	 * Maneja el movimiento sobre el lienzo, actualizando el statusPane
	 * con coordenadas e información de la figura.
	 *
	 * @param event 	Evento de ratón con las coordenadas del movimiento.
	 */
	private void onMouseMoved(MouseEvent event){
		Point eventPoint = new Point(event.getX(), event.getY());
		CanvasFigure topFigure = canvasState.selectFigureAtPoint(eventPoint);
		statusPane.updateStatus(topFigure == null ? eventPoint.toString() : topFigure.toString());
	}

	/**
	 * Maneja eventos de arrastre sobre el lienzo: mueve la figura seleccionada o,
	 * con una herramienta de figura activa, muestra la vista previa.
	 *
	 * @param event 	Coordenadas del arrastre.
	 */
	private void onMouseDragged(MouseEvent event){
		if(!selectionButton.isSelected() && startPoint != null){
			Figure figure = createFigure(startPoint, new Point(event.getX(), event.getY()));
			previewFigure = figure == null ? null : new CanvasFigure(figure, selectedEffects());
			if(previewFigure != null){
				statusPane.updateStatus(previewFigure.toString());
			}
			redrawCanvas();
			return;
		}
		if(selectionButton.isSelected() && selectedFigure != null && startPoint != null){
			Point eventPoint = new Point(event.getX(), event.getY());
			double dx = eventPoint.getX() - startPoint.getX();
			double dy = eventPoint.getY() - startPoint.getY();
			selectedFigure.move(dx, dy);
			startPoint = eventPoint;
			statusPane.updateStatus(selectedFigure.toString());
			redrawCanvas();
		}
	}

	/**
	 * Elimina la figura seleccionada del lienzo.
	 */
	private void onDeleteButton(){
		if(checkForSelectedFigure()){
			canvasState.deleteFigure(selectedFigure);
			selectedFigure = null;
			redrawCanvas();
			selectionButton.setSelected(true);
			statusPane.updateStatus("Figura eliminada.");
		}
	}

	/**
	 * Copia el color de relleno y estilo de borde de la figura seleccionada.
	 */
	private void onCopyFormatButton(){
		if(checkForSelectedFigure()){
			FormatClipboard.fillColor = selectedFigure.getFillColor();
			FormatClipboard.borderStyle = selectedFigure.getBorder();
			pasteFormatButton.setDisable(false);
			statusPane.updateStatus("Formato copiado: " + selectedFigure);
		}
	}

	/**
	 * Pega el color de relleno y estilo de borde a la figura seleccionada.
	 */
	private void onPasteFormatButton(){
		if(checkForSelectedFigure()){
			selectedFigure.setFillColor(FormatClipboard.fillColor);
			selectedFigure.setBorder(FormatClipboard.borderStyle);
			redrawCanvas();
			statusPane.updateStatus("Formato pegado en: " + selectedFigure);
		}
	}

	private void onChangeFigureProperty(){
		if(selectedFigure != null){
			selectedFigure.setFillColor(selectedColor());
			selectedFigure.setBorder(borderStyleChooser.getValue());
			redrawCanvas();
		}
	}

	/**
	 * Verifica si un punto esta sobre la figura especificada.
	 *
	 * @param figure 		La figura a verificar.
	 * @param eventPoint 	El punto deseado.
	 * @return 				true si el punto esta sobre la figura, false sino.
	 */
	private boolean figureBelongs(CanvasFigure figure, Point eventPoint){
		return figure.contains(eventPoint);
	}

	/**
	 * Redibuja las figuras del lienzo y le asigna un borde rojo a la figura seleccionada.
	 */
	private void redrawCanvas(){
		gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
		for(CanvasFigure figure : canvasState){
			boolean isSelected = figure.equals(selectedFigure);
			figure.draw(dc, isSelected);
		}
		if(previewFigure != null){
			previewFigure.draw(dc, false);
		}
	}
}