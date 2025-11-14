package io.github.lucasmendeslac.customermp.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MockCustomerResponse {
    
    @JsonProperty("NOMECLIENTE")
    private String nomeCliente;
    
    @JsonProperty("DATANASCIMENTOCLIENTE")
    private String dataNascimentoCliente;
    
    @JsonProperty("DATAEMPRESA")
    private String dataEmpresa;
    
    @JsonProperty("NOMEMAECLIENTE")
    private String nomeMaeCliente;
    
    @JsonProperty("ENDERECO-RUA")
    private String enderecoRua;
    
    @JsonProperty("ENDERECO-NRO")
    private String enderecoNro;
    
    @JsonProperty("ENDERECO-CIDADE")
    private String enderecoCidade;
    
    @JsonProperty("ENDERECO-BAIRRO")
    private String enderecoBairro;
    
    @JsonProperty("ENDERECO-CEP")
    private String enderecoCep;
    
    @JsonProperty("STATUSCLIENTE")
    private String statusCliente;
    
    @JsonProperty("STATUSCODE")
    private Integer statusCode;
    
    @JsonProperty("STATUSDESCRICAO")
    private String statusDescricao;
}
