package com.it_chhean.ecommerce.product;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.category.Category;
import com.it_chhean.ecommerce.category.CategoryRepository;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.product.dto.request.CreateProductRequest;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.mapper.ProductMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional
    public ProductResponse createProduct(
            CreateProductRequest request
    ) {
        if (productRepository.existsBySlug(request.slug())) {
            throw new ConflictException("Product slug already exists");
        }

        Category category = categoryRepository
                .findByIdAndActiveTrue(request.categoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found")
                );

        Product product = new Product();

        product.setName(request.name().trim());
        product.setSlug(request.slug().trim());
        product.setTagline(request.tagline());
        product.setDescription(request.description());
        product.setPrice(request.price());

        product.setCurrency(request.currency() == null
                ? "USD"
                : request.currency().toUpperCase(Locale.ROOT));

        product.setLayout(request.layout());
        product.setSwitchType(request.switchType());
        product.setCategory(category);
        product.setFeatured(request.featured());
        product.setBadge(request.badge());
        product.setStatus(request.status() == null
                ? ProductStatus.DRAFT
                : request.status());

        if (request.highlights() != null) {
            product.setHighlights(request.highlights().stream()
                    .map(String::trim)
                    .filter(highlight -> !highlight.isEmpty())
                    .toList());
        }

        if (request.specs() != null) {
            List<ProductSpec> specs = request.specs()
                    .stream()
                    .map(item -> {
                        ProductSpec spec = new ProductSpec();
                        spec.setLabel(item.label().trim());
                        spec.setValue(item.value());
                        return spec;
                    })
                    .toList();

            product.setSpecs(specs);
        }

        if (request.variants() != null) {
            List<ProductVariant> variants = request.variants()
                    .stream()
                    .map(item -> {
                        ProductVariant variant = new ProductVariant();

                        variant.setName(item.name().trim());
                        variant.setColor(item.color());
                        variant.setImageUrl(item.imageUrl());
                        variant.setSku(item.sku().trim());
                        variant.setStockQuantity(
                                item.stockQuantity()
                        );
                        variant.setProduct(product);

                        return variant;
                    })
                    .toList();

            product.setVariants(variants);
        }

        if (request.images() != null) {
            List<ProductImage> images = request.images().stream()
                    .map(String::trim)
                    .filter(imageUrl -> !imageUrl.isEmpty())
                    .map(imageUrl -> {
                        ProductImage image = new ProductImage();
                        image.setImageUrl(imageUrl);
                        image.setProduct(product);
                        return image;
                    })
                    .toList();
            for (int i = 0; i < images.size(); i++) {
                images.get(i).setDisplayOrder(i);
            }
            product.setImages(images);
        }

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(Pageable pageable) {
        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable)
                .map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(String slug) {
        Product product = productRepository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return productMapper.toResponse(product);
    }
}
