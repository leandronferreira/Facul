package app.repository;

import app.model.User;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class UserRepository {
    private static final String FILE_NAME = "user.data";
    private User user;

    public Optional<User> get() { return Optional.ofNullable(user); }
    public void set(User u) { this.user = u; }

    public void save() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(FILE_NAME), StandardCharsets.UTF_8))) {
            if (user != null) {
                pw.printf("%s|%s|%s|%s%n",
                        safe(user.getName()), safe(user.getEmail()), safe(user.getCity()), safe(user.getPhone()));
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao salvar usuário: " + e.getMessage(), e);
        }
    }

    public void load() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line = br.readLine();
            if (line != null && !line.isBlank()) {
                String[] p = line.split("\|", -1);
                User u = new User(p.length>0?p[0]:"", p.length>1?p[1]:"", p.length>2?p[2]:"", p.length>3?p[3]:"");
                this.user = u;
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao carregar usuário: " + e.getMessage(), e);
        }
    }

    private String safe(String s){ return s==null? "": s; }
}
