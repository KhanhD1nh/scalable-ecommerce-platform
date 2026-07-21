package com.khanhd1nh.product.service;

import com.khanhd1nh.product.domain.Product;
import com.khanhd1nh.product.dto.ProductRequest;
import com.khanhd1nh.product.repository.CategoryRepository;
import com.khanhd1nh.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, categoryRepository);
    }

    @Test
    void createProduct_Success() {
        ProductRequest request = new ProductRequest("SKU-100", "Wireless Mouse", new BigDecimal("29.99"), null);
        when(productRepository.existsBySku("SKU-100")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product product = productService.createProduct(request);

        assertThat(product).isNotNull();
        assertThat(product.getSku()).isEqualTo("SKU-100");
        assertThat(product.getName()).isEqualTo("Wireless Mouse");
        assertThat(product.getPrice()).isEqualTo(new BigDecimal("29.99"));
    }

    @Test
    void createProduct_DuplicateSku_ThrowsException() {
        ProductRequest request = new ProductRequest("EXISTING-SKU", "Keyboard", new BigDecimal("49.99"), null);
        when(productRepository.existsBySku("EXISTING-SKU")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product SKU already exists");
    }
}
