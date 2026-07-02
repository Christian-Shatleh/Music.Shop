import java.util.*;
import java.io.*;

public class Product {
    private String productName;
    private String productImage;
    private double productPrice;
    private String madeIn;
    private String category;
    private int quantity;

    public Product(String category, String productName, String productImage, double productPrice, String madeIn) {
        this.productName = productName;
        this.productImage = productImage;
        this.productPrice = productPrice;
        this.madeIn = madeIn;
        this.category = category;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public String getMadeIn() {
        return madeIn;
    }

    public String getCategory() {
        return category;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public void setMadeIn(String madeIn) {
        this.madeIn = madeIn;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Category = " + category +
                "\nProduct Name = " + productName +
                "\nProduct Image = " + productImage +
                "\nProduct Price = " + productPrice +
                "\nMade In = " + madeIn +
                "\nQuantity = " + quantity;
    }

    public static ArrayList<Product> loadProductsFromFile(String filename) {
        ArrayList<Product> products = new ArrayList<>();
        File file = new File("Products.txt");

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(" ");
                if (parts.length == 5) {
                    String category = parts[0];
                    String productName = parts[1];
                    String productImage = parts[2];
                    double productPrice = Double.parseDouble(parts[3]);
                    String madeIn = parts[4];
                    Product product = new Product(category, productName, productImage, productPrice, madeIn);
                    products.add(product);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found.");
            e.printStackTrace();
        }
        return products;
    }

    public static void main(String[] args) {

        ArrayList<Product> products = loadProductsFromFile("Products.txt");

        // Print all products
        for (Product product : products) {
            System.out.println(product.toString());
        }
    }

}