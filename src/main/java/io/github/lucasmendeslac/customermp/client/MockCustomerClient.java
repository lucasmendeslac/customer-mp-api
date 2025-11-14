package io.github.lucasmendeslac.customermp.client;

import io.github.lucasmendeslac.customermp.client.dto.MockCreateCustomerRequest;
import io.github.lucasmendeslac.customermp.client.dto.MockCreateCustomerResponse;
import io.github.lucasmendeslac.customermp.client.dto.MockCustomerResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/customers")
@RegisterRestClient(configKey = "mock-customer-client")
public interface MockCustomerClient {
    
    @GET
    @Path("/{docnumber}")
    @Produces(MediaType.APPLICATION_JSON)
    MockCustomerResponse getCustomer(@PathParam("docnumber") String docnumber);
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    MockCreateCustomerResponse createCustomer(MockCreateCustomerRequest request);
}
