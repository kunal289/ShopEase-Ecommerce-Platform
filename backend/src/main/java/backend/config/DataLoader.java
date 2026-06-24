package backend.config;

import backend.entity.Category;
import backend.entity.Product;
import backend.repository.CategoryRepository;
import backend.repository.ProductRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {

        // Prevent duplicate imports
        if (productRepository.count() > 0) {
            System.out.println("Products already exist. Skipping CSV import.");
            return;
        }

        Map<String, Category> categoryMap = new HashMap<>();

        CSVReader reader = new CSVReader(
                new InputStreamReader(
                        new ClassPathResource("shopease_products.csv").getInputStream()
                )
        );

        String[] row;

        // Skip header row
        reader.readNext();

        int importedCount = 0;

        while ((row = reader.readNext()) != null) {

            try {

                String productName = row[0].trim();
                String description = row[1].trim();
                String categoryName = row[2].trim();
                String brand = row[3].trim();

                double price = Double.parseDouble(row[4].trim());
                int stock = Integer.parseInt(row[5].trim());
                double rating = Double.parseDouble(row[6].trim());

                String imageUrl = row[7].trim();

                Category category = categoryMap.computeIfAbsent(
                        categoryName,
                        name -> {
                            Category c = new Category();
                            c.setName(name);
                            return categoryRepository.save(c);
                        }
                );

                Product product = new Product();

                product.setName(productName);
                product.setDescription(description);
                product.setPrice(price);
                product.setStock(stock);
                product.setBrand(brand);
                product.setRating(rating);
                product.setImageUrl(imageUrl);
                product.setCategory(category);

                productRepository.save(product);

                importedCount++;

            } catch (Exception e) {

                System.out.println(
                        "Skipping invalid row: " + String.join(",", row)
                );
            }
        }

        reader.close();

        System.out.println("====================================");
        System.out.println("CSV Import Completed");
        System.out.println("Products Imported: " + importedCount);
        System.out.println("====================================");
    }
}
