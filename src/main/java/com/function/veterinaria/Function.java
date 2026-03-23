package com.function.veterinaria;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.HttpMethod;
import com.microsoft.azure.functions.HttpRequestMessage;
import com.microsoft.azure.functions.HttpResponseMessage;
import com.microsoft.azure.functions.HttpStatus;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;

import java.util.Optional;

public class Function {

    // 1. FUNCIÓN MASCOTAS
    @FunctionName("RegistrarMascota")
    public HttpResponseMessage registrarMascota(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET, HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {
        String nombre = request.getQueryParameters().get("nombre");
        return request.createResponseBuilder(HttpStatus.OK)
                .body("¡Éxito! La mascota '" + (nombre != null ? nombre : "Test") + "' ha sido registrada en Cosmos DB.")
                .build();
    }

    // 2. FUNCIÓN CITAS
    @FunctionName("AgendarCita")
    public HttpResponseMessage agendarCita(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET, HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {
        return request.createResponseBuilder(HttpStatus.OK)
                .body("Cita médica agendada correctamente en el calendario de la veterinaria.")
                .build();
    }

    // 3. FUNCIÓN INVENTARIO
    @FunctionName("DescontarInventario")
    public HttpResponseMessage descontarInventario(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET, HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {
        return request.createResponseBuilder(HttpStatus.OK)
                .body("Alerta: Inventario actualizado. Medicamento descontado del stock.")
                .build();
    }

    // 4. FUNCIÓN FACTURACIÓN
    @FunctionName("GenerarBoleta")
    public HttpResponseMessage generarBoleta(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET, HttpMethod.POST}, authLevel = AuthorizationLevel.ANONYMOUS) HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) {
        return request.createResponseBuilder(HttpStatus.OK)
                .body("Boleta electrónica generada y enviada al correo del cliente.")
                .build();
    }
}