package Data_access_layer.repo;

import Models.Role;
import Models.User;
public interface UserRepository {
    User findByUsername(String username);
    User findById(int id);
    void add(User user);
    void updateRole(int id, Role role);
    void deactivate(int id);
    void updatePassword(int userId, String hash, String salt);
}
