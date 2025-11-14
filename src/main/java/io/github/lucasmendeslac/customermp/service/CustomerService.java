package io.github.lucasmendeslac.customermp.service;

import io.github.lucasmendeslac.customermp.client.MockCustomerClient;
import io.github.lucasmendeslac.customermp.client.dto.MockCreateCustomerRequest;
import io.github.lucasmendeslac.customermp.client.dto.MockCreateCustomerResponse;
import io.github.lucasmendeslac.customermp.client.dto.MockCustomerResponse;
import io.github.lucasmendeslac.customermp.rest.dto.CreateCustomerRequest;
import io.github.lucasmendeslac.customermp.rest.dto.CreateCustomerResponse;
import io.github.lucasmendeslac.customermp.rest.dto.CustomerResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ProcessingException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.concurrent.TimeoutException;

@ApplicationScoped
public class CustomerService {
    
    @RestClient
    MockCustomerClient mockCustomerClient;
    
    public CustomerResponse getCustomer(String cpfCnpj) throws TimeoutException, CustomerNotFoundException {
        try {
            MockCustomerResponse mockResponse = mockCustomerClient.getCustomer(cpfCnpj);
            
            // Verifica se o cliente foi encontrado (STATUSCODE = 0 é sucesso, 1 é erro)
            if (Integer.valueOf(1).equals(mockResponse.getStatusCode())) {
                throw new CustomerNotFoundException(mockResponse.getStatusDescricao());
            }
            
            // Mapeia a resposta do mock para a resposta da API
            return mapToCustomerResponse(mockResponse);
            
        } catch (ProcessingException e) {
            // Timeout ou erro de conexão
            if (e.getCause() instanceof java.net.SocketTimeoutException ||
                e.getCause() instanceof java.util.concurrent.TimeoutException) {
                throw new TimeoutException("Tempo de resposta excedido");
            }
            throw e;
        }
    }
    
    private CustomerResponse mapToCustomerResponse(MockCustomerResponse mockResponse) {
        return CustomerResponse.builder()
                .name(mockResponse.getNomeCliente())
                .birthdate(mockResponse.getDataNascimentoCliente())
                .createdate(mockResponse.getDataEmpresa())
                .mothername(mockResponse.getNomeMaeCliente())
                .addressname(mockResponse.getEnderecoRua())
                .addresnubmer(mockResponse.getEnderecoNro())
                .addresscity(mockResponse.getEnderecoCidade())
                .addressneighboard(mockResponse.getEnderecoBairro())
                .addresspostcode(mockResponse.getEnderecoCep())
                .build();
    }
    
    public CreateCustomerResponse createCustomer(CreateCustomerRequest request) throws Exception {
        try {
            // Mapeia request da API para request do mock
            MockCreateCustomerRequest mockRequest = MockCreateCustomerRequest.builder()
                    .docNumber(request.getDocNumber())
                    .name(request.getName())
                    .birthDate(request.getBirthDate())
                    .motherName(request.getMotherName())
                    .addressName(request.getAddressName())
                    .addressNumber(request.getAddressNumber())
                    .addressCity(request.getAddressCity())
                    .addressNeighborhood(request.getAddressNeighborhood())
                    .addressPostCode(request.getAddressPostCode())
                    .build();
            
            // Chama o mock
            MockCreateCustomerResponse mockResponse = mockCustomerClient.createCustomer(mockRequest);
            
            // Verifica se teve erro no mock
            if (Integer.valueOf(1).equals(mockResponse.getStatusCode())) {
                throw new Exception(mockResponse.getMessage());
            }
            
            // Retorna sucesso
            return CreateCustomerResponse.builder()
                    .message(mockResponse.getMessage())
                    .build();
                    
        } catch (ProcessingException e) {
            if (e.getCause() instanceof java.net.SocketTimeoutException ||
                e.getCause() instanceof java.util.concurrent.TimeoutException) {
                throw new TimeoutException("Tempo de resposta excedido");
            }
            throw e;
        }
    }
}
