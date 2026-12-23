package ProjectIV;

/** Who is logged in (admin or passenger). */
final class Session {
    private Session() {}
    static int userId;
    static String fullName = "";
    static boolean admin;

    static void set(int id, String name, boolean isAdmin) { userId = id; fullName = name; admin = isAdmin; }
    static void clear() { userId = 0; fullName = ""; admin = false; }
}
