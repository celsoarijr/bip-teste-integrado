package com.example.ejb.resource;

import com.example.ejb.dto.TransferenciaRequest;
import com.example.ejb.stateless.BeneficioEjbService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TransferenciaResourceTest {

    @Mock
    private BeneficioEjbService ejbService;

    @InjectMocks
    private TransferenciaResource resource;

    @Test
    void testTransferenciaSucesso() {
        // 1. Prepare Data
        final TransferenciaRequest request = new TransferenciaRequest();
        request.setOrigemId(1L);
        request.setDestinoId(2L);
        request.setValor(new BigDecimal("100.00"));

        // 2. Execute
        final Response response = resource.transferir(request);

        // 3. Verify
        // Verify the service was called with correct parameters
        verify(ejbService, times(1)).transfer(1L, 2L, new BigDecimal("100.00"));

        // Verify HTTP Status 200 (OK)
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("sucesso"));
    }

    @Test
    void testTransferenciaErro() {
        // 1. Prepare Data
        final TransferenciaRequest request = new TransferenciaRequest();
        request.setOrigemId(1L);
        request.setDestinoId(2L);
        request.setValor(new BigDecimal("100.00"));

        // 2. Mock Exception (Simulate business logic failure)
        doThrow(new IllegalArgumentException("Saldo insuficiente"))
                .when(ejbService).transfer(anyLong(), anyLong(), any());

        // 3. Execute
        final Response response = resource.transferir(request);

        // 4. Verify
        // Verify HTTP Status 500 (Internal Server Error) as defined in your catch block
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Saldo insuficiente"));
    }
}