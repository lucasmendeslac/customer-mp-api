package io.github.lucasmendeslac.customermp.rest;

import io.github.lucasmendeslac.customermp.rest.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    
    @Override
    public Response toResponse(ConstraintViolationException exception) {
        ErrorResponse error = ErrorResponse.builder()
                .error("DOCNUMBER é obrigatório")
                .build();
        return Response.status(412).entity(error).build();
    }
}
