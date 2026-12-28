public class Main
{
    public static void main(String[] args)
    {
        Utility.routes = Utility.loadRoutes("resources/routes.txt");
        Router.stopIndex = Router.buildStopIndex(Utility.routes);
        
        Menu mainMenu = new Menu();
        
        Person user = mainMenu.initialiseUser();

        mainMenu.mainMenu(user);

        Utility.scanner.close();
    }
}
