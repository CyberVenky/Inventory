package com.example.inventory.controller;

import com.example.inventory.dto.CreateInvoiceRequest;
import com.example.inventory.dto.InvoiceItemRequest;
import com.example.inventory.model.Product;
import com.example.inventory.model.User;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class InvoiceControllerIntegrationTest {

    @Autowired
    private WebApplicationContext ctx;

    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(ctx).build();
        productRepository.deleteAll();
        userRepository.deleteAll();
        User u = new User(); u.setUsername("testuser"); u.setPassword("x"); userRepository.save(u);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    public void createInvoice_and_getPdf_and_exportCsv() throws Exception {
        Product p = new Product(); p.setName("P1"); p.setSku("SKU1"); p.setStockQuantity(10); p.setSellingPrice(100.0); p.setGstPercent(18.0); productRepository.save(p);

        InvoiceItemRequest it = new InvoiceItemRequest(); it.setProductId(p.getId()); it.setQty(2); it.setUnitPrice(100.0);
        CreateInvoiceRequest req = new CreateInvoiceRequest(); req.setItems(List.of(it));

        var mvcResult = mockMvc.perform(post("/api/invoices").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        String content = mvcResult.getResponse().getContentAsString();
        // extract id
        var node = objectMapper.readTree(content);
        long id = node.get("id").asLong();

        mockMvc.perform(get("/api/invoices/" + id + "/pdf")).andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));

        mockMvc.perform(get("/api/invoices/export")).andExpect(status().isOk()).andExpect(content().contentType("text/csv"));
    }
}
