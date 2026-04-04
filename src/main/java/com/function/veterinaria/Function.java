package com.function.veterinaria;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import java.sql.*;
import java.util.Optional;

public class Function {

    // 1. IMPLEMENTACIÓN REST: Obtener mascota por ID
    @FunctionName("GetMascotaREST")
    public HttpResponseMessage getMascota(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET}, authLevel = AuthorizationLevel.ANONYMOUS, route = "mascota/{id}") 
            HttpRequestMessage<Optional<String>> request,
            @BindingName("id") String id,
            final ExecutionContext context) {

        try (Connection conn = DriverManager.getConnection(System.getenv("DB_URL"))) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM mascotas WHERE id_mascota = ?");
            stmt.setInt(1, Integer.parseInt(id));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String resultado = String.format("{\"nombre\": \"%s\", \"especie\": \"%s\"}", 
                                   rs.getString("nombre"), rs.getString("especie"));
                return request.createResponseBuilder(HttpStatus.OK).body(resultado).build();
            }
            return request.createResponseBuilder(HttpStatus.NOT_FOUND).body("Mascota no encontrada").build();
        } catch (Exception e) {
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage()).build();
        }
    }

    // 2. IMPLEMENTACIÓN GRAPHQL: Consulta flexible
    @FunctionName("VeterinariaGraphQL")
    public HttpResponseMessage graphQL(
            @HttpTrigger(name = "req", methods = {HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) 
            HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {

        String body = request.getBody().orElse("");
        if (body.isEmpty()) return request.createResponseBuilder(HttpStatus.BAD_REQUEST).body("Body requerido").build();

        // Extraemos el 'query' del JSON enviado desde Postman
        JsonObject jsonRequest = JsonParser.parseString(body).getAsJsonObject();
        String query = jsonRequest.get("query").getAsString().toLowerCase();

        try (Connection conn = DriverManager.getConnection(System.getenv("DB_URL"))) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM mascotas LIMIT 1"); // Simplificado para el ejemplo
            
            if (rs.next()) {
                JsonObject data = new JsonObject();
                JsonObject mascota = new JsonObject();
                
                // Lógica de GraphQL: Solo devolvemos lo que el cliente pidió en el query
                if (query.contains("nombre")) mascota.addProperty("nombre", rs.getString("nombre"));
                if (query.contains("especie")) mascota.addProperty("especie", rs.getString("especie"));
                if (query.contains("dueno")) mascota.addProperty("nombre_dueno", rs.getString("nombre_dueno"));

                data.add("mascota", mascota);
                return request.createResponseBuilder(HttpStatus.OK).body(data.toString()).build();
            }
            return request.createResponseBuilder(HttpStatus.NOT_FOUND).body("Sin datos").build();
        } catch (Exception e) {
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage()).build();
        }
    }
}