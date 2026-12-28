import javafx.application.*;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class TreoFX extends Application
{
    @Override
    public void start(Stage stage)
    {
        // Load routes
        Utility.routes = Utility.loadRoutes("resources/routes.txt");
        Router.stopIndex = Router.buildStopIndex(Utility.routes);

        stage.setTitle("Treo");
        Label routeLabel = new Label("...");
        
        TextField startTextField = new TextField();
        startTextField.setPromptText("Start...");
        TextField destinationTextField = new TextField();
        destinationTextField.setPromptText("Destination...");
        
        Button findRouteButton = new Button("Find route");
        findRouteButton.setOnAction(e -> 
            {
                String start = startTextField.getText().strip();
                String destination = destinationTextField.getText().strip();         

                Router.Validation validity = Router.validateTrip(start, destination);
                routeLabel.setText(Router.tripMessage(validity, start, destination));
            }
        );

        VBox box = new VBox(15, routeLabel, startTextField, destinationTextField, findRouteButton);

        Scene scene = new Scene(box, 500, 500);
        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args)
    {
        launch();
    }
}
