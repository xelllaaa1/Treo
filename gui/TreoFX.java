import javafx.application.*;
import javafx.geometry.*;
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
        scene = new Scene(box, 250, 300);

        stage.setScene(scene);
        stage.show();
    }

    public static String verifyFirstname(String firstname)
    {
        if(!Menu.notBlank.test(firstname))
        {
            return "Name cannot be blank.";
        }
        else if(!Menu.lengthBounds.test(firstname))
        {
            return "Name must be 2-20 characters.";
        }
        else if(!Menu.validSymbols.test(firstname))
        {
            return "Name must only consist of letters, spaces, hyphens or apostrophes.";
        }
        else
        {
            return null;
        }
    }

    public static String verifySurname(String surname)
    {
        if(!Menu.notBlank.test(surname))
        {
            return "Surname cannot be blank.";
        }
        else if(!Menu.lengthBounds.test(surname))
        {
            return "Surname must be 2-20 characters.";
        }
        else if(!Menu.validSymbols.test(surname))
        {
            return "Surname must only consist of letters, spaces, hyphens or apostrophes.";
        }
        else
        {
            return null;
        }
    }

    public static String verifyAge(String age)
    {
        if(!Menu.validAge.test(age))
        {
            return "Age must be a number between 5 and 99.";
        }
        else
        {
            return null;
        }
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
        continueButton.setAlignment(Pos.CENTER);
        continueButton.setOnAction(e -> 
            {
                String firstname = firstnameTextField.getText().strip();
                String surname = surnameTextField.getText().strip();
                String age = ageTextField.getText().strip();
                String errorText;
                
                if((errorText = verifyFirstname(firstname)) != null)
                {
                    errorLabel.setText(errorText);
                }
                else if((errorText = verifySurname(surname)) != null)
                {
                    errorLabel.setText(errorText);
                }
                else if((errorText = verifyAge(age)) != null)
                {
                    errorLabel.setText(errorText);
                }
                else
                {
                    user = new Person(firstname, surname, Integer.parseInt(age));
                    scene.setRoot(buildTripScreen());
                }
            }
        );

        VBox box = new VBox(15, nudgeLabel, firstnameTextField, surnameTextField, ageTextField, continueButton, errorLabel);
        return box;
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

        VBox box = new VBox(15, routeLabel, startTextField, destinationTextField, findRouteButton);
        return box;
    }

    public static void main(String[] args)
    {
        launch();
    }
}
