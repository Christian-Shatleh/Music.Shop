import java.util.*;
import java.io.*;
public class Category {
    private String categoryName;
    private String categoryImage;

    public Category(String categoryName, String categoryImage) {
        this.categoryName = categoryName;
        this.categoryImage = categoryImage;
    }
    public String getCategoryName() {
        return categoryName;
    }
    public String getCategoryImage() {
        return categoryImage;
    }
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    public void setCategoryImage(String categoryImage) {
        this.categoryImage = categoryImage;
    }
    @Override
    public String toString() {
        return "Category Name = " + categoryName + "\nCategory Image = " + categoryImage;
    }
    public static ArrayList<Category> loadCategoriesFromFile(String filename) {
        ArrayList<Category> categories = new ArrayList<>();
        File file = new File("Categories.txt");
    
        try (Scanner sc = new Scanner(file)) { 
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(" ");
                if (parts.length == 2) { 
                    String categoryName = parts[0];
                    String categoryImage = parts[1];
                    Category category = new Category(categoryName, categoryImage);
                    categories.add(category);
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            
        }
        return categories;
    }
    
        public static void main(String[] args) {
            ArrayList<Category> categories = loadCategoriesFromFile("Categories.txt");
       
        for (Category category : categories) {
            System.out.println(category.toString());
        }
    }
    
}