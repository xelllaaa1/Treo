public class Main
{
    public static void main(String[] args)
    {
        Menu mainMenu = new Menu();
        
        Person user = mainMenu.initialiseUser();

        mainMenu.mainMenu(user);

        Utility.scanner.close();
    }
}
