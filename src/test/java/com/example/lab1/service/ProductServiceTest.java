import com.example.lab1.dto.CreateProductRequest;
import com.example.lab1.model.Category;
import com.example.lab1.model.Products;
import com.example.lab1.repository.CategoryRepository;
import com.example.lab1.repository.ProductRepository;
import com.example.lab1.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository repository;
    @Mock
    private CategoryRepository categoryRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void returnsProductsAboveMinimumPrice() {
        BigDecimal price = new BigDecimal("100");
        Products laptop = new Products();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));
        when(repository.findByMinimumPrice(price))
                .thenReturn(List.of(laptop));
        List<Products> result = productService.getByMinimumPrice(price);
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(repository).findByMinimumPrice(price);
    }

    @Test
    void createsProductWithExistingCategory() {
        Category category = new Category(2L, "Accessories");
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 2L);
        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));
        when(repository.save(any(Products.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Products result = productService.createProduct(request);
        assertEquals("Keyboard", result.getName());
        assertEquals(new BigDecimal("79.99"), result.getPrice());
        assertSame(category, result.getCategory());
        verify(categoryRepository).findById(2L);
        verify(repository).save(result);
    }

    @Test
    void returnsEmptyListWhenNoProductsQualify() {
        BigDecimal price = new BigDecimal("5000");
        when(repository.findByMinimumPrice(price)).thenReturn(List.of());

        List<Products> result = productService.getByMinimumPrice(price);

        assertTrue(result.isEmpty());
        verify(repository).findByMinimumPrice(price);
    }

    @Test
    void rejectsUnknownCategory() {
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 999999L);
        when(categoryRepository.findById(999999L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.createProduct(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(categoryRepository).findById(999999L);
        verify(repository, never()).save(any(Products.class));
    }

}
