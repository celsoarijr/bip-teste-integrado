package com.example.ejb.resource;

import com.example.ejb.dto.TransferenciaRequest;
import com.example.ejb.stateless.BeneficioEjbService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/transferir")
public class TransferenciaResource {

    @Inject
    private BeneficioEjbService ejbService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response transferir(final TransferenciaRequest request) {
        try {
            // Call the EJB
            ejbService.transfer(
                    request.getOrigemId(),
                    request.getDestinoId(),
                    request.getValor()
            );

            return Response.ok("{\"message\": \"Transferência realizada com sucesso via EJB\"}").build();
        } catch (final Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"message\": \"Erro na transação: " + e.getMessage() + "\"}")
                    .build();
        }
    }
}