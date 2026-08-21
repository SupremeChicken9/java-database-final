package com.project.code.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PutMapping
    public Map<String, String> updateInventory(
            @RequestBody CombinedRequest request) {

        Product product = request.getProduct();
        Inventory inventory = request.getInventory();

        Map<String, String> map = new HashMap<>();

        if (!serviceClass.ValidateProductId(product.getId())) {
            map.put(
                    "message",
                    "Id " + product.getId()
                            + " not present in database");
            return map;
        }

        productRepository.save(product);

        inventory.setProduct(product);

        Inventory existingInventory =
                serviceClass.getInventoryId(inventory);

        if (existingInventory == null) {
            map.put("message", "No data available");
            return map;
        }

        existingInventory.setStockLevel(inventory.getStockLevel());
        inventoryRepository.save(existingInventory);

        map.put("message", "Inventory updated successfully");
        return map;
    }

    @PostMapping
    public Map<String, String> saveInventory(
            @RequestBody Inventory inventory) {

        Map<String, String> map = new HashMap<>();

        if (serviceClass.validateInventory(inventory)) {
            inventoryRepository.save(inventory);
            map.put("message", "Inventory saved successfully");
        } else {
            map.put("message", "Inventory already exists");
        }

        return map;
    }

    @GetMapping("/{storeId}")
    public Map<String, Object> getAllProducts(
            @PathVariable long storeId) {

        Map<String, Object> map = new HashMap<>();

        map.put(
                "products",
                productRepository.findProductsByStoreId(storeId));

        return map;
    }

    @GetMapping("filter/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(
            @PathVariable String category,
            @PathVariable String name,
            @PathVariable long storeId) {

        Map<String, Object> map = new HashMap<>();

        if (category.equals("null")) {
            map.put(
                    "product",
                    productRepository.findByNameLike(storeId, name));
        } else if (name.equals("null")) {
            map.put(
                    "product",
                    productRepository.findByCategoryAndStoreId(
                            storeId,
                            category));
        } else {
            map.put(
                    "product",
                    productRepository.findByNameAndCategory(
                            storeId,
                            name,
                            category));
        }

        return map;
    }

    @GetMapping("/search/{name}/{storeId}")
    public Map<String, Object> searchProduct(
            @PathVariable String name,
            @PathVariable long storeId) {

        Map<String, Object> map = new HashMap<>();

        map.put(
                "product",
                productRepository.findByNameLike(storeId, name));

        return map;
    }

    @DeleteMapping("/{id}")
    public Map<String, String> removeProduct(
            @PathVariable Long id) {

        Map<String, String> map = new HashMap<>();

        if (!serviceClass.ValidateProductId(id)) {
            map.put(
                    "message",
                    "Id " + id + " not present in database");
            return map;
        }

        inventoryRepository.deleteByProductId(id);
        productRepository.deleteById(id);

        map.put(
                "message",
                "Deleted product successfully with id: " + id);

        return map;
    }

    @GetMapping("/validate/{quantity}/{storeId}/{productId}")
    public boolean validateQuantity(
            @PathVariable int quantity,
            @PathVariable long storeId,
            @PathVariable long productId) {

        Inventory result =
                inventoryRepository.findByProductIdandStoreId(
                        productId,
                        storeId);

        if (result != null
                && result.getStockLevel() >= quantity) {
            return true;
        }

        return false;
    }
}