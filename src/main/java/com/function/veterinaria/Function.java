package com.function.veterinaria;

import com.google.gson.JsonArray;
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
                String resultado = String.format("{\"nombre\": \"%s\", \"especie\": \"%s\", \"raza\": \"%s\", \"edad\": \"%s\", \"dueno\": \"%s\"}", 
                                   rs.getString("nombre"), rs.getString("especie"), rs.getString("raza"), rs.getString("edad"), rs.getString("nombre_dueno"));
                return request.createResponseBuilder(HttpStatus.OK).body(resultado).build();
            }
            return request.createResponseBuilder(HttpStatus.NOT_FOUND).body("Mascota no encontrada").build();
        } catch (Exception e) {
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage()).build();
        }
    }

    // 2. IMPLEMENTACIÓN GRAPHQL: Consulta flexible (Lista completa)
    @FunctionName("VeterinariaGraphQL")
    public HttpResponseMessage graphQL(
            @HttpTrigger(name = "req", methods = {HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) 
            HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {

        String body = request.getBody().orElse("");
        if (body.isEmpty()) return request.createResponseBuilder(HttpStatus.BAD_REQUEST).body("Body requerido").build();

        JsonObject jsonRequest = JsonParser.parseString(body).getAsJsonObject();
        String query = jsonRequest.get("query").getAsString().toLowerCase();

        try (Connection conn = DriverManager.getConnection(System.getenv("DB_URL"))) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM mascotas");
            
            JsonObject data = new JsonObject();
            JsonArray listaMascotas = new JsonArray(); // 1. Creamos un arreglo para las mascotas

            // 2. Cambiamos 'if' por 'while' para recorrer todas las filas
            while (rs.next()) {
                JsonObject mascota = new JsonObject();
                
                if (query.contains("nombre")) mascota.addProperty("nombre", rs.getString("nombre"));
                if (query.contains("especie")) mascota.addProperty("especie", rs.getString("especie"));
                if (query.contains("raza")) mascota.addProperty("raza", rs.getString("raza"));
                if (query.contains("edad")) mascota.addProperty("edad", rs.getString("edad"));
                if (query.contains("dueno")) mascota.addProperty("nombre_dueno", rs.getString("nombre_dueno"));

                listaMascotas.add(mascota); // 3. Agregamos cada mascota al arreglo
            }

            // 4. Verificamos si encontramos algo
            if (listaMascotas.size() > 0) {
                data.add("mascotas", listaMascotas); // Devolvemos la propiedad 'mascotas' (en plural)
                return request.createResponseBuilder(HttpStatus.OK).body(data.toString()).build();
            }
            
            return request.createResponseBuilder(HttpStatus.NOT_FOUND).body("Sin datos").build();

        } catch (Exception e) {
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage()).build();
        }
    }
}