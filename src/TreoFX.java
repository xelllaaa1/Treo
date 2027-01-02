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

    private void showAlert(Alert.AlertType type, String title, String message)
    {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
                String alertText;
                
                if((alertText = Validator.validateFullname(firstname, surname)) != null)
                {
                    showAlert(Alert.AlertType.ERROR, "Error", alertText);
                }
                else if((alertText = Validator.validateAge(age)) != null)
                {
                    showAlert(Alert.AlertType.ERROR, "Error", alertText);
                }
                else
                {
                    user = new Person(firstname, surname, Integer.parseInt(age));
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Your details have been saved successfully.\nEnjoy using Treo!");
                    scene.setRoot(buildMenuScreen());
                }
            }
        );

        VBox finalBox = new VBox(15, nudgeLabel, firstnameTextField, surnameTextField, ageTextField, continueButton);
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

        Button changeDetailsButton = new Button("Change Details");
        changeDetailsButton.setOnAction(e -> scene.setRoot(buildEditScreen()));
        Button goBackButton = new Button("Back");
        goBackButton.setOnAction(e -> scene.setRoot(buildMenuScreen()));
        
        HBox buttonBox = new HBox(15, changeDetailsButton, goBackButton);
        buttonBox.setAlignment(Pos.CENTER);
        VBox finalBox = new VBox(30, information, buttonBox);
        finalBox.setAlignment(Pos.CENTER);
        return buildScreen("My Account", finalBox);
    }

    private BorderPane buildEditScreen()
    {
        Label nudgeLabel = new Label("Enter your new personal details and click \"Save\".\nOtherwise, click \"Cancel\".");
        TextField newFirstnameTextfield = new TextField(user.getName());
        TextField newSurnameTextfield = new TextField(user.getSurname());
        TextField newAgeTextfield = new TextField(String.valueOf(user.getAge()));

        GridPane newInformation = new GridPane();
        newInformation.setHgap(10);
        newInformation.setVgap(10);
        newInformation.add(new Label("Name: "), 0, 0);
        newInformation.add(newFirstnameTextfield, 1, 0);

        newInformation.add(new Label("Surname: "), 0, 1);
        newInformation.add(newSurnameTextfield, 1,1);

        newInformation.add(new Label("Age: "), 0, 2);
        newInformation.add(newAgeTextfield, 1, 2);
        newInformation.setAlignment(Pos.CENTER);
        
        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> 
            {
                String newFirstname = newFirstnameTextfield.getText().strip();
                String newSurname = newSurnameTextfield.getText().strip();
                String newAge = newAgeTextfield.getText().strip();
                String alertText;
                
                if((alertText = Validator.validateFullname(newFirstname, newSurname)) != null)
                {
                    showAlert(Alert.AlertType.ERROR, "Error", alertText);
                }
                else if((alertText = Validator.validateAge(newAge)) != null)
                {
                    showAlert(Alert.AlertType.ERROR, "Error", alertText);
                }
                else if(!LeapCard.typeForAge(Integer.parseInt(newAge)).equals(user.getLeapCard().getType()))
                {
                    showAlert(Alert.AlertType.ERROR, "Error", "This age needs a different type of card, so it cannot be changed.");
                }
                else
                {
                    user.setName(newFirstname);
                    user.setSurname(newSurname);
                    user.setAge(Integer.parseInt(newAge));
                    showAlert(Alert.AlertType.INFORMATION, "Success", "New details saved successfully.");
                    scene.setRoot(buildAccountScreen());
                }
            }
        );
        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(e -> scene.setRoot(buildAccountScreen()));

        HBox buttonBox = new HBox(15, saveButton, cancelButton);
        buttonBox.setAlignment(Pos.CENTER);
        VBox finalBox = new VBox(15, nudgeLabel, newInformation, buttonBox);
        finalBox.setAlignment(Pos.CENTER);

        return buildScreen("Edit Personal Details", finalBox);
    }

    private BorderPane buildTripScreen()
    {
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
                if(validity != Router.Validation.VALID)
                {
                    showAlert(Alert.AlertType.ERROR, "Error", Router.tripMessage(validity, start, destination));
                }
                else
                {
                    LeapCard leap = user.getLeapCard(); 
                    leap.setRoute(Router.fastestDirectRoute(start, destination));
                    leap.setStart(start);
                    leap.setDestination(destination);
                    
                    int minutes = user.travel();
                    showAlert(Alert.AlertType.INFORMATION, "Your directions", String.format("%s\nDistance: %.2f km\nTime: %s\nFare: EUR %.2f", Router.tripMessage(validity, start, destination), (double) leap.getTripDistance() / 1000,
                    Utility.formatMinutes(minutes), leap.getTripFare()));
                }
            }
        );

        Button goBackButton = new Button("Back");
        goBackButton.setOnAction(e -> scene.setRoot(buildMenuScreen()));

        VBox finalBox = new VBox(15, startTextField, destinationTextField, findRouteButton, goBackButton);
        finalBox.setAlignment(Pos.CENTER);
        return buildScreen("Plan A Trip", finalBox);
    }

    public static void main(String[] args)
    {
        launch();
    }
}
