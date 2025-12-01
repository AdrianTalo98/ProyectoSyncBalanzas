package com.marsol.sync.infraestructure.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

/*
	Esta clase se encarga de la generación del token de autentificación
	para las distintas consultas realizadas a los Servicios Walmart.

	La función getToken retorna un token de autentificación.

	MODIFICAR

	AGREGAR AL MENOS 2 FORMAS DE AUTENTICACION APARTE DE BEARER TOKEN, O
	QUE SEA UN PARAMETRO CONFIGURABLE
 */

@Service
public class AuthService {
	private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

	private final RestTemplate restTemplate;
	@Value("${wm.url.base}")
	private String baseUrl;
	
	@Autowired
	public AuthService(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}
	
	public String getToken(String endpoint, String username, String password) {
		Map<String, String> credentials = new HashMap<>();
		credentials.put("Username", username);
		credentials.put("Password", password);

		//Convertir Map a JSON
		String json = null;
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			json = objectMapper.writeValueAsString(credentials);
			logger.debug("[AuthService] JSON de credenciales para endpoint {} creado exitosamente.", endpoint);
			
		} catch (Exception e) {
			logger.error("[AuthService] Error al crear JSON de credenciales.");
		}	
		//Configurar Headers
		HttpHeaders headers = new HttpHeaders();
		headers.set("Content-type","application/json");
		//Crear entidad de la solicitud con los encabezados
		HttpEntity<String> request = new HttpEntity<>(json,headers);
		//Enviar solicitud
		ResponseEntity<Map> response = restTemplate.exchange(endpoint,HttpMethod.POST,request,Map.class);
		//ResponseEntity<Map> response = restTemplate.postForEntity(authUrl, json, Map.class);
		if (response.getStatusCode().is2xxSuccessful()) {
			Map body = response.getBody();
			if (body != null) {
				//logger.info("[AuthService] Token para endpoint {} obtenido exitosamente.", endpoint);
				return (String) body.get("token");
			} else {
				logger.error("[AuthService] Token obtenido vacío.");
				return null;
			}
		}
		else{
			logger.error("[AuthService] Error al obtener el token: {}.",response.getStatusCode());
			return null;
		}
	}

    public String getTokenNew(String endpoint, String username, String password) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Encabezados
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            // Cuerpo del request
            String body = String.format(
                    "grant_type=password&username=%s&password=%s&scope=&client_id=string&client_secret=********",
                    username, password
            );

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            // Ejecutar el POST
            ResponseEntity<Map> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            // Obtener el token de la respuesta
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object token = response.getBody().get("access_token");
                if (token != null) {
                    return token.toString();
                } else {
                    System.err.println("⚠️ No se encontró 'access_token' en la respuesta.");
                }
            } else {
                System.err.println("⚠️ Error HTTP: " + response.getStatusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // En caso de error
    }
	
}
