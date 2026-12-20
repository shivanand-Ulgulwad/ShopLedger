package com.shopledger.product.service.impl;

import com.shopledger.common.exception.ApiException;
import com.shopledger.product.dto.ProductTaxDetailRequest;
import com.shopledger.product.entity.ProductEntity;
import com.shopledger.product.entity.ProductTaxDetailEntity;
import com.shopledger.product.repository.ProductRepository;
import com.shopledger.product.repository.ProductTaxDetailRepository;
import com.shopledger.auth.service.CurrentUserService;
import com.shopledger.product.service.ProductTaxDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductTaxDetailServiceImpl implements ProductTaxDetailService {

    private final ProductTaxDetailRepository productTaxDetailRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public ProductTaxDetailEntity createTaxDetails(
            ProductTaxDetailRequest request
    ) {
        Long shopId = currentUserService.getCurrentShopId();

        ProductEntity product = getProductForCurrentShop(
                request.getProductId(),
                shopId
        );

        boolean alreadyExists =
                productTaxDetailRepository
                        .findByProduct_IdAndProduct_Shop_Id(
                                product.getId(),
                                shopId
                        )
                        .isPresent();

        if (alreadyExists) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "PRODUCT_TAX_DETAILS_ALREADY_EXISTS",
                    "Tax details already exist for this product"
            );
        }

        ProductTaxDetailEntity taxDetails = new ProductTaxDetailEntity();
        taxDetails.setProduct(product);
        taxDetails.setHsnCode(request.getHsnCode().trim());
        taxDetails.setGstRate(request.getGstRate());

        return productTaxDetailRepository.save(taxDetails);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductTaxDetailEntity getTaxDetails(Long productId) {
        Long shopId = currentUserService.getCurrentShopId();

        return productTaxDetailRepository
                .findByProduct_IdAndProduct_Shop_Id(productId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_TAX_DETAILS_NOT_FOUND",
                        "Tax details not found for this product"
                ));
    }

    @Override
    @Transactional
    public ProductTaxDetailEntity updateTaxDetails(
            Long productId,
            ProductTaxDetailRequest request
    ) {
        if (!productId.equals(request.getProductId())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "PRODUCT_ID_MISMATCH",
                    "Product ID in the request does not match the path"
            );
        }

        Long shopId = currentUserService.getCurrentShopId();

        getProductForCurrentShop(productId, shopId);

        ProductTaxDetailEntity taxDetails =
                productTaxDetailRepository
                        .findByProduct_IdAndProduct_Shop_Id(
                                productId,
                                shopId
                        )
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "PRODUCT_TAX_DETAILS_NOT_FOUND",
                                "Tax details not found for this product"
                        ));

        taxDetails.setHsnCode(request.getHsnCode().trim());
        taxDetails.setGstRate(request.getGstRate());

        return productTaxDetailRepository.save(taxDetails);
    }

    private ProductEntity getProductForCurrentShop(
            Long productId,
            Long shopId
    ) {
        return productRepository
                .findByIdAndShop_Id(productId, shopId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product not found"
                ));
    }
}
