package com.marsol.sync.infraestructure.api;

import com.marsol.sync.domain.model.Scale;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AutoservicioApiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String API_URL = "http://10.10.26.192:5001/api/Autoservicio/AddAutoservicio";

    public void createScale(Scale scale) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String jsonBody = """
        [
          {
            "id": 0,
            "store": 72,
            "formato": "HIPER",
            "nombre": "MARSOL-1",
            "departamento": 94,
            "iP_Balanza": "11.111.111.1",
            "numeroSerie": "1111111",
            "marca": "HPRT",
            "modelo": "CL9-AI",
            "esAutoservicio": false,
            "cargaMaestra": false,
            "cargaLayout": false,
            "esDual": true
          }
        ]
        """;
            headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));


            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(API_URL, request, String.class);

            System.out.println("✅ Status: " + response.getStatusCode());
            System.out.println("✅ Body: " + response.getBody());
        } catch (Exception e) {
            System.err.println("❌ Error al llamar a la API: " + e.getMessage());
        }
    }



}
