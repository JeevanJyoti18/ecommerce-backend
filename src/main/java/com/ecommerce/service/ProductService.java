package com.ecommerce.service;

import com.ecommerce.dto.PageResponseDTO;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = modelMapper.map(productDTO, Product.class);
        if (product.getRating() == null) {
            product.setRating(0.0);
        }
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return modelMapper.map(product, ProductDTO.class);
    }

    public PageResponseDTO<ProductDTO> getAllProducts(int pageNo,
                                                      int pageSize,
                                                      String sortBy,
                                                      String sortDir,
                                                      String category,
                                                      BigDecimal minPrice,
                                                      BigDecimal maxPrice) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Product> productsPage;

        boolean hasCategory = category != null && !category.isEmpty();
        boolean hasPriceRange = minPrice != null && maxPrice != null;

        if (hasCategory && hasPriceRange) {
            productsPage = productRepository.findByCategoryContainingIgnoreCaseAndPriceBetween(
                    category, minPrice, maxPrice, pageable
            );
        } else if (hasCategory) {
            productsPage = productRepository.findByCategoryContainingIgnoreCase(category, pageable);
        } else if (hasPriceRange) {
            productsPage = productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
        } else {
            productsPage = productRepository.findAll(pageable);
        }

        List<ProductDTO> content = productsPage.getContent().stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());

        return PageResponseDTO.<ProductDTO>builder()
                .content(content)
                .pageNo(productsPage.getNumber())
                .pageSize(productsPage.getSize())
                .totalElements(productsPage.getTotalElements())
                .totalPages(productsPage.getTotalPages())
                .last(productsPage.isLast())
                .build();
    }

    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setStock(productDTO.getStock());
        product.setCategory(productDTO.getCategory());
        product.setImageUrl(productDTO.getImageUrl());
        
        if (productDTO.getRating() != null) {
            product.setRating(productDTO.getRating());
        }

        Product updatedProduct = productRepository.save(product);
        return modelMapper.map(updatedProduct, ProductDTO.class);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }
}
