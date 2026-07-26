package org.sayak.productservice;

import org.junit.jupiter.api.Test;
import org.sayak.productservice.entities.Product;
import org.sayak.productservice.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductServiceApplicationTests {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4.2");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;


    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry dynamicPropertyRegistry) {
        dynamicPropertyRegistry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Test
    void shouldCreateProduct() throws Exception {
        productRepository.deleteAll();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/product")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "name": "iPhone 13",
                              "description": "Apple Smartphone",
                              "price": 1200
                            }
                            """))
                .andExpect(status().isCreated());

        assertThat(productRepository.findAll())
                .singleElement()
                .satisfies(product -> {
                    assertThat(product.getId()).isNotBlank();
                    assertThat(product.getName()).isEqualTo("iPhone 13");
                    assertThat(product.getDescription()).isEqualTo("Apple Smartphone");
                    assertThat(product.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(1200));
                });
    }

    @Test
    void shouldGetAllProducts() throws Exception {
        productRepository.deleteAll();

        Product product = Product.builder()
                .name("iPhone 13")
                .description("Apple Smartphone")
                .price(BigDecimal.valueOf(1200))
                .build();
        productRepository.save(product);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].name").value("iPhone 13"))
                .andExpect(jsonPath("$[0].description").value("Apple Smartphone"))
                .andExpect(jsonPath("$[0].price").value(1200));
    }
}
