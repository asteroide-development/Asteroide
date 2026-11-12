package spigey.asteroide.utils;

import spigey.asteroide.AsteroideAddon;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class UsernameHash {
    private static final Map<String, String> cache = new ConcurrentHashMap<>();
    private static volatile Set<String> hashes = Set.of();

    public static String hash(String username){ return cache.computeIfAbsent(username, UsernameHash::compute); }
    private static String compute(String username){
        try{
            return HexFormat.of().withLowerCase().formatHex(MessageDigest.getInstance("Sha-256").digest(username.getBytes(StandardCharsets.UTF_8)), 0, 8); // ??????
        }catch(Exception e){ return ""; }
    }

    public static void refreshHashes(){
        Set<String> set = new HashSet<>(AsteroideAddon.users.size()*2);
        for(OnlineUsers.User user : AsteroideAddon.users) set.add(user.u);
        hashes = set;
    }

    public static boolean isOnline(String username){ return hashes.contains(hash(username)); }
}
