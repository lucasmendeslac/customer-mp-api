package io.github.lucasmendeslac.customermp.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    
    @JsonProperty("NAME")
    private String name;
    
    @JsonProperty("BIRTHDATE")
    private String birthdate;
    
    @JsonProperty("CREATEDATE")
    private String createdate;
    
    @JsonProperty("MOTHERNAME")
    private String mothername;
    
    @JsonProperty("ADDRESSNAME")
    private String addressname;
    
    @JsonProperty("ADDRESNUBMER")
    private String addresnubmer;
    
    @JsonProperty("ADDRESSCITY")
    private String addresscity;
    
    @JsonProperty("ADDRESSNEIGHBOARD")
    private String addressneighboard;
    
    @JsonProperty("ADDRESSPOSTCODE")
    private String addresspostcode;
}
