
package com.shopledger.product.service.impl;

import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.category.entity.CategoryEntity;
import com.shopledger.category.repository.CategoryRepository;
import com.shopledger.common.exception.ApiException;
import com.shopledger.product.dto.CreateProductRequest;
import com.shopledger.product.dto.ProductResponse;
import com.shopledger.product.dto.UpdateProductRequest;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.product.service.ProductService;
import com.shopledger.shop.entity.ShopEntity;
import com.shopledger.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ShopRepository shopRepository;
    private final CurrentUserService currentUserService;



    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        // 1. Get the current user's shop ID
        Long shopId = currentUserService.getCurrentShopId();

        // 2. Check for duplicate SKU within the shop
        if (productRepository.existsByShop_IdAndSkuIgnoreCase(
                shopId, request.sku().trim())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "PRODUCT_SKU_ALREADY_EXISTS",
                    "A product with this SKU already exists"
            );
        }

        // 3. Find the category belonging to the current shop
        CategoryEntity category = categoryRepository
                .findByIdAndShop_IdAndActiveTrue(request.categoryId(), shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category not found"
                ));

        // 4. Find the current shop
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "SHOP_NOT_FOUND",
                        "Shop not found"
                ));

        // 5. Create the product entity
        ProductEntity product = new ProductEntity();

        product.setShop(shop);
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(normalizeDescription(request.description()));
        product.setSku(request.sku().trim());
        product.setBarcode(normalizeDescription(request.barcode()));
        product.setPurchasePrice(request.purchasePrice());
        product.setSellingPrice(request.sellingPrice());
        product.setStockQuantity(request.stockQuantity());

        // 6. Save the product
        ProductEntity savedProduct = productRepository.save(product);

        // 7. Convert entity into response DTO
        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {

        Long shopId = currentUserService.getCurrentShopId();

        ProductEntity product = productRepository
                .findByIdAndShop_Id(productId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(
            Long productId,
            UpdateProductRequest request
    ) {

        Long shopId = currentUserService.getCurrentShopId();

        ProductEntity product = productRepository
                .findByIdAndShop_Id(productId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));

        if (productRepository.existsByShop_IdAndSkuIgnoreCaseAndIdNot(
                shopId,
                request.sku().trim(),
                productId
        )) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "PRODUCT_SKU_ALREADY_EXISTS",
                    "A product with this SKU already exists"
            );
        }

        CategoryEntity category = categoryRepository
                .findByIdAndShop_IdAndActiveTrue(request.categoryId(), shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Category not found"
                ));

        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(normalizeDescription(request.description()));
        product.setSku(request.sku().trim());
        product.setBarcode(normalizeDescription(request.barcode()));
        product.setPurchasePrice(request.purchasePrice());
        product.setSellingPrice(request.sellingPrice());
        product.setStockQuantity(request.stockQuantity());

        ProductEntity updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deactivateProduct(Long productId) {

        Long shopId = currentUserService.getCurrentShopId();

        ProductEntity product = productRepository
                .findByIdAndShop_Id(productId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));

        product.setActive(false);

        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(
            String search,
            Long categoryId,
            boolean activeOnly,
            Pageable pageable
    ) {

        Long shopId = currentUserService.getCurrentShopId();

        String normalizedSearch = normalizeDescription(search);

        Page<ProductEntity> products = productRepository.searchProducts(
                shopId,
                normalizedSearch,
                categoryId,
                activeOnly,
                pageable
        );

        return products.map(this::mapToResponse);
    }


    private String normalizeDescription(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private ProductResponse mapToResponse(ProductEntity product) {

        return new ProductResponse(
                product.getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getBarcode(),
                product.getPurchasePrice(),
                product.getSellingPrice(),
                product.getStockQuantity(),
                product.isActive(),
                product.getCreatedAt()
        );
    }



}

