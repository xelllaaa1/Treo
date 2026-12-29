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

    private Label buildTitle(String text)
    {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        return label;
    }

    private BorderPane buildScreen(String title, VBox content)
    {
        Label topTitle = buildTitle(title);
        BorderPane pane = new BorderPane();

        pane.setTop(topTitle);
        pane.setCenter(content);
        BorderPane.setAlignment(topTitle, Pos.CENTER);
        
        return pane;
    }

    @Override
    public void start(Stage stage)
    {
        // Load routes
        Utility.routes = Utility.loadRoutes("resources/routes.txt");
        Router.stopIndex = Router.buildStopIndex(Utility.routes);

        stage.setTitle("Treo");

        BorderPane startScreen = buildDetailsScreen();
        scene = new Scene(startScreen, 400, 300);

        stage.setScene(scene);
        stage.show();
    }

    private BorderPane buildDetailsScreen()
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

        VBox finalBox = new VBox(15, nudgeLabel, firstnameTextField, surnameTextField, ageTextField, continueButton, errorLabel);
        finalBox.setAlignment(Pos.CENTER);
        return buildScreen("Personal Details", finalBox);
    }

    private BorderPane buildMenuScreen()
    {
        Label welcomeLabel = new Label(String.format("Hi, %s!", user.getName()));

        Button myAccountButton = new Button("My Account");
        myAccountButton.setOnAction(e -> scene.setRoot(buildAccountScreen()));
        
        Button planTripButton = new Button("Plan A Trip");
        planTripButton.setOnAction(e -> scene.setRoot(buildTripScreen()));

        Button exitButton = new Button("Exit");
        exitButton.setOnAction(e -> Platform.exit());
        
        HBox buttonBox = new HBox(10, myAccountButton, planTripButton, exitButton);
        buttonBox.setAlignment(Pos.CENTER);
        
        VBox finalBox = new VBox(10, welcomeLabel, buttonBox);
        finalBox.setAlignment(Pos.CENTER);
        
        return buildScreen("Main Menu", finalBox);
    }

    private BorderPane buildAccountScreen()
    {
        GridPane information = new GridPane();
        information.setHgap(10);
        
        information.add(new Label("Name: "), 0, 0);
        information.add(new Label(user.getName()), 1, 0);

        information.add(new Label("Surname: "), 0, 1);
        information.add(new Label(user.getSurname()), 1, 1);

        information.add(new Label("Age: "), 0, 2);
        information.add(new Label(String.valueOf(user.getAge())), 1, 2);

        information.add(new Label("Card Number: "), 0, 3);
        information.add(new Label(user.getLeapCard().getCardNumber()), 1, 3);

        information.add(new Label("Card Type: "), 0, 4);
        information.add(new Label(user.getLeapCard().getType()), 1, 4);
        information.setAlignment(Pos.CENTER);

        Button goBackButton = new Button("Back");
        goBackButton.setOnAction(e -> scene.setRoot(buildMenuScreen()));
        
        VBox finalBox = new VBox(30, information, goBackButton);
        finalBox.setAlignment(Pos.CENTER);
        return buildScreen("My Account", finalBox);
    }

    /* private VBox buildEditScreen()
    {

    } */

    private BorderPane buildTripScreen()
    {
        Label routeLabel = new Label("...");
        
        TextField startTextField = new TextField();
        startTextField.setPromptText("Start...");
        TextField destinationTextField = new TextField();
        destinationTextField.setPromptText("Destination...");
        
        Button findRouteButton = new Button("Find Route");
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

        VBox finalBox = new VBox(15, routeLabel, startTextField, destinationTextField, findRouteButton, goBackButton);
        finalBox.setAlignment(Pos.CENTER);
        return buildScreen("Plan A Trip", finalBox);
    }

    public static void main(String[] args)
    {
        launch();
    }
}
