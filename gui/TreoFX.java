import javafx.application.*;
import javafx.geometry.Pos;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class TreoFX extends Application
{
    private Person user;
    private Scene scene;

    @Override
    public void start(Stage stage)
    {
        // Load routes
        Utility.routes = Utility.loadRoutes("resources/routes.txt");
        Router.stopIndex = Router.buildStopIndex(Utility.routes);

        stage.setTitle("Treo");

        VBox box = buildDetailsScreen();
        box.setAlignment(Pos.CENTER);
        scene = new Scene(box, 400, 275);

        stage.setScene(scene);
        stage.show();
    }

    private VBox buildDetailsScreen()
    {
        Label nudgeLabel = new Label("Enter your personal details into textfields below and click \"Continue\".\nThis is how we tailor the app for you.");
        Label errorLabel = new Label();
        
        TextField firstnameTextField = new TextField();
        firstnameTextField.setPromptText("Your firstname goes here...");

        TextField surnameTextField = new TextField();
        surnameTextField.setPromptText("Your surname goes here...");

        TextField ageTextField = new TextField();
        ageTextField.setPromptText("Your age goes here...");

        Button continueButton = new Button("Continue");
        continueButton.setOnAction(e -> 
            {
                String firstname = firstnameTextField.getText().strip();
                String surname = surnameTextField.getText().strip();
                String age = ageTextField.getText().strip();
                String errorText;
                
                if((errorText = Validator.validateName(firstname, "Name")) != null)
                {
                    errorLabel.setText(errorText);
                }
                else if((errorText = Validator.validateName(surname, "Surname")) != null)
                {
                    errorLabel.setText(errorText);
                }
                else if((errorText = Validator.validateAge(age)) != null)
                {
                    errorLabel.setText(errorText);
                }
                else
                {
                    user = new Person(firstname, surname, Integer.parseInt(age));
                    scene.setRoot(buildMenuScreen());
                }
            }
        );

        VBox box = new VBox(15, nudgeLabel, firstnameTextField, surnameTextField, ageTextField, continueButton, errorLabel);
        return box;
    }

    private VBox buildMenuScreen()
    {
        Label welcomeLabel = new Label(String.format("Hi, %s!", user.getName()));

        Button myAccountButton = new Button("My account");
        
        Button planTripButton = new Button("Plan a trip");
        planTripButton.setOnAction(e -> scene.setRoot(buildTripScreen()));

        Button exitButton = new Button("Exit");
        exitButton.setOnAction(e -> Platform.exit());
        
        HBox buttonBox = new HBox(10, myAccountButton, planTripButton, exitButton);
        buttonBox.setAlignment(Pos.CENTER);
        
        VBox finalBox = new VBox(10, welcomeLabel, buttonBox);
        finalBox.setAlignment(Pos.CENTER);
        
        return finalBox;
    }

    private VBox buildTripScreen()
    {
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

        Button goBackButton = new Button("Back");
        goBackButton.setOnAction(e -> scene.setRoot(buildMenuScreen()));

        VBox box = new VBox(15, routeLabel, startTextField, destinationTextField, findRouteButton, goBackButton);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    public static void main(String[] args)
    {
        launch();
    }
}
