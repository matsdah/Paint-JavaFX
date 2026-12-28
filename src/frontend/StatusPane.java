package src.frontend;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class StatusPane extends BorderPane{

	private final Label statusLabel = new Label("");

	public StatusPane(){
		getStyleClass().add("status-bar");
		setLeft(statusLabel);
	}

	public void updateStatus(String text){
		statusLabel.setText(text);
	}
}
