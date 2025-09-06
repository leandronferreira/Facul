package app.service;

import app.model.User;
import app.repository.UserRepository;

import java.util.Optional;

public class UserService {
    private final UserRepository repo = new UserRepository();

    public void loadFromDisk(){ repo.load(); }
    public void saveToDisk(){ repo.save(); }

    public Optional<User> getUser(){ return repo.get(); }
    public void setUser(User u){ repo.set(u); }
}
