
package exception; // ✅ Package declaration

// ✅ Extend RuntimeException for unchecked exception handling
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
