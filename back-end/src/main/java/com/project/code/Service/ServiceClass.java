package com.project.code.Service;

import org.springframework.stereotype.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;

@Service
public class ServiceClass {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public ServiceClass(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    /**
     * Returns false when an inventory record already exists for the
     * product-store combination; otherwise returns true.
     */
    public boolean validateInventory(Inventory inventory) {
        Inventory result =
                inventoryRepository.findByProductIdandStoreId(
                        inventory.getProduct().getId(),
                        inventory.getStore().getId()
                );

        return result == null;
    }

    /**
     * Returns false when a product with the same name already exists;
     * otherwise returns true.
     */
    public boolean validateProduct(Product product) {
        Product result = productRepository.findByName(product.getName());

        return result == null;
    }

    /**
     * Returns false when the product ID does not exist;
     * otherwise returns true.
     */
    public boolean ValidateProductId(long id) {
        Product result = productRepository.findByid(id);

        return result != null;
    }

    /**
     * Retrieves the inventory record for a product-store combination.
     */
    public Inventory getInventoryId(Inventory inventory) {
        return inventoryRepository.findByProductIdandStoreId(
                inventory.getProduct().getId(),
                inventory.getStore().getId()
        );
    }
}