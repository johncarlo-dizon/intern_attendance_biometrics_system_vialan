 
package frame;
 
public class SessionManager {
    private static int userId;
    private static String username;
    private static String userRole;
    private static String userEmail;
    
    public static void setUserId(int id) { userId = id; }
    public static void setUsername(String name) { username = name; }
    public static void setUserRole(String role) { userRole = role; }
    public static void setUserEmail(String email) { userEmail = email; }
    
    public static int getUserId() { return userId; }
    public static String getUsername() { return username; }
    public static String getUserRole() { return userRole; }
    public static String getUserEmail() { return userEmail; }
    
    public static void clearSession() {
        userId = 0;
        username = null;
        userRole = null;
        userEmail = null;
    }
}
