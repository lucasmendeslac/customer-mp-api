package io.github.lucasmendeslac.customermp.rest;

import io.github.lucasmendeslac.customermp.rest.dto.CreateCustomerRequest;
import io.github.lucasmendeslac.customermp.rest.dto.CreateCustomerResponse;
import io.github.lucasmendeslac.customermp.rest.dto.CustomerResponse;
import io.github.lucasmendeslac.customermp.rest.dto.ErrorResponse;
import io.github.lucasmendeslac.customermp.service.CustomerNotFoundException;
import io.github.lucasmendeslac.customermp.service.CustomerService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.concurrent.TimeoutException;

@Path("/customer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {
    
    @Inject
    CustomerService customerService;
    
    @GET
    @Path("/{cpfcnpj}")
    public Response getCustomer(@PathParam("cpfcnpj") String cpfCnpj) {
        try {
            CustomerResponse customer = customerService.getCustomer(cpfCnpj);
            return Response.ok(customer).build();
            
        } catch (CustomerNotFoundException e) {
            ErrorResponse error = ErrorResponse.builder()
                    .error("Cliente não encontrado")
                    .build();
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
            
        } catch (TimeoutException e) {
            ErrorResponse error = ErrorResponse.builder()
                    .error("Tempo de resposta excedido")
                    .build();
            return Response.status(504).entity(error).build();
            
        } catch (Exception e) {
            ErrorResponse error = ErrorResponse.builder()
                    .error("Tempo de resposta excedido")
                    .build();
            return Response.status(504).entity(error).build();
        }
    }
    
    @POST
    public Response createCustomer(@Valid CreateCustomerRequest request) {
        try {
            CreateCustomerResponse response = customerService.createCustomer(request);
            return Response.status(Response.Status.CREATED).entity(response).build();
            
        } catch (TimeoutException e) {
            ErrorResponse error = ErrorResponse.builder()
                    .error("Tempo de resposta excedido")
                    .build();
            return Response.status(504).entity(error).build();
            
        } catch (Exception e) {
            ErrorResponse error = ErrorResponse.builder()
                    .error("Tempo de resposta excedido")
                    .build();
            return Response.status(504).entity(error).build();
        }
    }
}
