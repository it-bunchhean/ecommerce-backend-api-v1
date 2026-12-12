package com.it_chhean.ecommerce.product.mapper;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.product.Product;
import com.it_chhean.ecommerce.product.ProductImage;
import com.it_chhean.ecommerce.product.ProductVariant;
import com.it_chhean.ecommerce.product.dto.response.ColorwayResponse;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.dto.response.ProductSpecResponse;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {

        List<ColorwayResponse> colorways =
                product.getVariants().stream()
                        .map(variant -> new ColorwayResponse(
                                variant.getId(),
                                variant.getName(),
                                variant.getColor(),
                                variant.getImageUrl()
                        ))
                        .toList();

        List<ProductSpecResponse> specs =
                product.getSpecs().stream()
                        .map(spec -> new ProductSpecResponse(
                                spec.getLabel(),
                                spec.getValue()
                        ))
                        .toList();

        int totalStock = product.getVariants().stream()
                .mapToInt(ProductVariant::getStockQuantity)
                .sum();

        List<String> images = product.getImages().stream()
                .sorted(Comparator.comparing(
                        ProductImage::getDisplayOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .map(ProductImage::getImageUrl)
                .toList();

        return new ProductResponse(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getTagline(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getLayout(),
                product.getSwitchType(),
                colorways,
                product.getHighlights(),
                specs,
                product.getRating(),
                product.getReviewCount(),
                product.getBadge(),
                totalStock > 0,
                product.isFeatured(),
                totalStock,
                images
        );
    }
}
