package client;

import model.User;
import repository.UserRepository;

public class RepositoryTest {

    public static void main(String[] args) {

        UserRepository repository = new UserRepository();

        User user = new User();
        user.setName("Repository Test User");
        user.setGender("Not specified");
        user.setBirthday("2000-01-01");
        user.setPhone("0000000000");

       boolean added = repository.addUser(user);
System.out.println("User added: " + added);

System.out.println("All registered users:");

for (User savedUser : repository.getAllUsers()) {
    System.out.println(savedUser.getId() + " - " + savedUser.getName());
}
System.out.println("User exists: " + repository.exists(4));
User updatedUser = new User();
updatedUser.setId(4);
updatedUser.setName("Updated Test User");
updatedUser.setGender("Not specified");
updatedUser.setBirthday("2000-01-01");
updatedUser.setPhone("1111111111");

System.out.println("User updated: " +
        repository.updateUser(updatedUser));
        System.out.println("User deleted: " + repository.deleteUser(4)); 
    }
}