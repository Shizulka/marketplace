package com.cosmocats.marketplace.kafka;

import com.cosmocats.marketplace.kafka.avro.OrderPlaced;
import com.cosmocats.marketplace.presentation.controller.event.OrderController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderEventControllerTest {

    private OrderProducer producer;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        producer = mock(OrderProducer.class);
        when(producer.sendOrder(any())).thenReturn(CompletableFuture.completedFuture(null));
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(producer)).build();
    }

    @Test
    void placeOrder_sendsEventWithComputedTotal() throws Exception {
        String body = """
                {
                  "items": [
                    {"productId": "3f2b8f3e-6a41-4a52-9d6a-0c1b6d7e1a11", "productName": "Laser pointer",
                     "quantity": 2, "unitPrice": 10.50},
                    {"productId": "9a7c1d2e-5b34-4c0f-8e21-7f6a5b4c3d22", "productName": "Fish snack",
                     "quantity": 1, "unitPrice": 5.00}
                  ],
                  "spaceCats": ["Murzik", "Luna"]
                }
                """;

        mockMvc.perform(post("/api/order-events").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.orderId").isNotEmpty());

        ArgumentCaptor<OrderPlaced> captor = ArgumentCaptor.forClass(OrderPlaced.class);
        verify(producer).sendOrder(captor.capture());
        OrderPlaced event = captor.getValue();
        assertThat(event.getTotalAmount()).isEqualTo("26.00");
        assertThat(event.getItems()).hasSize(2);
        assertThat(event.getSpaceCats()).containsExactly("Murzik", "Luna");
    }

    @Test
    void placeOrder_rejectsEmptyItems() throws Exception {
        String body = """
                {"items": [], "spaceCats": ["Murzik"]}
                """;

        mockMvc.perform(post("/api/order-events").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verify(producer, never()).sendOrder(any());
    }
}
