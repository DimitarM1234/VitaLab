package Data_access_layer.repo;

import Models.User;

public interface UserRepository {
    User findByUsername(String username);
    User findById(int id);
    void updatePassword(int userId, String hash, String salt);
}
