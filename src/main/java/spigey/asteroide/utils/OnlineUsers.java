package spigey.asteroide.utils;

import java.util.List;

public class OnlineUsers {
    public List<User> further;
    public static class User {
        public String u; // Hashed username
        public boolean h; // Is hidden?
        public boolean f; // Is AFK?
    }
}
