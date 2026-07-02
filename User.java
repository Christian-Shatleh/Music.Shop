import java.util.*;

import java.io.*;

public class User {
    private String username;
    private String password;
    private ArrayList<Product> userCart;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.userCart = loadUserCart(username); // Load cart from file when creating user
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public ArrayList<Product> getUserCart() {
        return userCart;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void addToCart(Product product) {
        boolean found = false;
        for (Product p : userCart) {
            if (p.getProductName().equals(product.getProductName())) {
                p.setQuantity(p.getQuantity() + product.getQuantity());
                found = true;
                break;
            }
        }
        if (!found) {
            userCart.add(product);
        }
        saveUserCart(); // Save cart after modification
    }

    public void removeFromCart(Product product) {
        userCart.remove(product);
        saveUserCart(); // Save cart after modification
    }

    public void clearCart() {
        userCart.clear();
        saveUserCart(); // Save cart after modification
    }

    private void saveUserCart() {
        String cartFileName = "carts/" + username + "_cart.txt";
        new File("carts").mkdirs(); // Create carts directory if it doesn't exist

        try (PrintWriter out = new PrintWriter(new FileWriter(cartFileName))) {
            for (Product product : userCart) {
                // Write each product's details on a line
                out.println(String.format("%s,%s,%s,%.2f,%s,%d",
                        product.getCategory(),
                        product.getProductName(),
                        product.getProductImage(),
                        product.getProductPrice(),
                        product.getMadeIn(),
                        product.getQuantity()));
            }
        } catch (IOException e) {
            System.err.println("Error: Unable to save cart for user " + username);
            e.printStackTrace();
        }
    }

    private ArrayList<Product> loadUserCart(String username) {
        ArrayList<Product> cart = new ArrayList<>();
        String cartFileName = "carts/" + username + "_cart.txt";
        File cartFile = new File(cartFileName);

        if (!cartFile.exists()) {
            return cart; // Return empty cart if file doesn't exist
        }

        try (Scanner sc = new Scanner(cartFile)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    Product product = new Product(
                            parts[0], // category
                            parts[1], // productName
                            parts[2], // productImage
                            Double.parseDouble(parts[3]), // productPrice
                            parts[4] // madeIn
                    );
                    product.setQuantity(Integer.parseInt(parts[5]));
                    cart.add(product);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: Cart file not found for user " + username);
        } catch (Exception e) {
            System.err.println("Error: Unable to load cart for user " + username);
            e.printStackTrace();
        }
        return cart;
    }

    @Override
    public String toString() {
        return "User Username = " + username + "\nPassword = " + password;
    }

    public static ArrayList<User> loadUsersFromFile(String filename) {
        ArrayList<User> users = new ArrayList<>();
        File file = new File("USERS.txt");

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    String username = parts[0];
                    String password = parts[1];
                    User user = new User(username, password);
                    users.add(user);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found.");
            e.printStackTrace();
        }
        return users;
    }

    public static boolean createNewUser(String username, String password) {
        ArrayList<User> users = loadUsersFromFile("USERS.txt");

        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return false; // Username already exists
            }
        }

        User newUser = new User(username, password);
        users.add(newUser);

        try (PrintWriter out = new PrintWriter(new FileWriter("USERS.txt", true))) {
            out.println(username + " " + password);
            return true; // User created successfully
        } catch (IOException e) {
            System.err.println("Error: Unable to write to file.");
            e.printStackTrace();
            return false; // Failed to create user
        }
    }

    public static boolean DeleteUser(String username, String password) {
        ArrayList<User> users = loadUsersFromFile("USERS.txt");
        boolean userFound = false;

        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                users.remove(user);
                userFound = true;
                break;
            }
        }

        if (userFound) {
            try (PrintWriter out = new PrintWriter(new FileWriter("USERS.txt"))) {
                for (User user : users) {
                    out.println(user.getUsername() + " " + user.getPassword());
                }

                return true;
            } catch (IOException e) {
                System.err.println("Error: Unable to write to file.");
                e.printStackTrace();
                return false;
            }
        } else {

            return false;
        }
    }

    public static void main(String[] args) {
        ArrayList<User> users = loadUsersFromFile("USERS.txt");
        for (User user : users) {
            System.out.println(user.toString());
        }
    }
}