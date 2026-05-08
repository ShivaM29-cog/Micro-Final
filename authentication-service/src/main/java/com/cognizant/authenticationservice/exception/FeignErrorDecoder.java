package com.cognizant.authenticationservice.exception;


import feign.FeignException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class FeignErrorDecoder implements ErrorDecoder {
  private final ObjectMapper objectMapper=new ObjectMapper();
  private final ErrorDecoder defaultDecoder=new ErrorDecoder.Default();
    @Override
    public Exception decode(String s, Response response) {
        String errorBody="";
        try{
            errorBody=Util.toString(response.body().asReader());
            JsonNode json=objectMapper.readTree(errorBody);

            String message=json.get("message").asText();
            switch(response.status())
            {
                case 404: return new ResourceNotFoundException(message);
                case 400: return new BadRequestException(message);
                default: return defaultDecoder.decode(s,response);
            }
        }
        catch(Exception e)
        {
            return new RuntimeException("Error calling User Service: "+response
                    .status());
        }

    }
}
