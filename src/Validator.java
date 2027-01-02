import java.util.function.Predicate;

public class Validator
{
    private static Predicate<String> notBlank = s -> !s.isBlank();
    private static Predicate<String> lengthBounds = s -> s.length() >= 2 && s.length() <= 20;
    private static Predicate<String> validSymbols = s -> s.matches("[\\p{L}' -]+");
    private static Predicate<String> validAge = s -> Utility.isWholeNumber(s) && (Integer.parseInt(s) <= 99) && (Integer.parseInt(s) >= 5);

    public static String validateFullname(String firstname, String surname)
    {
        String error = validateName(firstname, "Name");

        if(error != null)
        {
            return error;
        }

        return validateName(surname, "Surname");
    }

    private static String validateName(String toValidate, String mode)
    {
        if(!notBlank.test(toValidate))
        {
            return String.format("%s cannot be blank.", mode);
        }
        else if(!lengthBounds.test(toValidate))
        {
            return String.format("%s must be 2-20 characters.", mode);
        }
        else if(!validSymbols.test(toValidate))
        {
            return String.format("%s must only consist of letters, spaces, hyphens or apostrophes.", mode);
        }
        else
        {
            return null;
        }        
    }

    public static String validateAge(String age)
    {
        if(!validAge.test(age))
        {
            return "Age must be a number between 5 and 99.";
        }
        else
        {
            return null;
        }
    }
}
