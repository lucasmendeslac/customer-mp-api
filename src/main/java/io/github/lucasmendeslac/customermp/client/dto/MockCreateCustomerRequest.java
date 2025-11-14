package io.github.lucasmendeslac.customermp.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MockCreateCustomerRequest {
    
    @JsonProperty("DOCNUMBER")
    private String docNumber;
    
    @JsonProperty("NAME")
    private String name;
    
    @JsonProperty("BIRTHDATE")
    private String birthDate;
    
    @JsonProperty("MOTHERNAME")
    private String motherName;
    
    @JsonProperty("ADDRESSNAME")
    private String addressName;
    
    @JsonProperty("ADDRESNUBMER")
    private String addressNumber;
    
    @JsonProperty("ADDRESSCITY")
    private String addressCity;
    
    @JsonProperty("ADDRESSNEIGHBOARD")
    private String addressNeighborhood;
    
    @JsonProperty("ADDRESSPOSTCODE")
    private String addressPostCode;
}
