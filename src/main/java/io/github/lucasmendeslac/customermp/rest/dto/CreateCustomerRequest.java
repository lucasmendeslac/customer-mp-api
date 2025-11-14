package io.github.lucasmendeslac.customermp.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCustomerRequest {
    
    @JsonProperty("DOCNUMBER")
    @NotBlank(message = "DOCNUMBER é obrigatório")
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
