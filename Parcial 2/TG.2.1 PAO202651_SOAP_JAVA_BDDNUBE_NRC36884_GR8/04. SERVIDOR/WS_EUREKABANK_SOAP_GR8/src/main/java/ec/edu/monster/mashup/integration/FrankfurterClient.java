package ec.edu.monster.mashup.integration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.monster.mashup.model.TasaCambio;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Cliente de la API pública de Frankfurter (no requiere clave). */
public class FrankfurterClient implements ProveedorTasas {

    private static final String URL_BASE = "https://api.frankfurter.dev/v2/rate/";

    private final HttpClient cliente;
    // BigDecimal desde el JSON: nunca pasar la tasa por double
    private final ObjectMapper mapeador = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    public FrankfurterClient() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build());
    }

    public FrankfurterClient(HttpClient cliente) {
        this.cliente = cliente;
    }

    @Override
    public TasaCambio obtenerTasa(String base, String destino) {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(URL_BASE + base + "/" + destino))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> respuesta = enviar(peticion);
        int estado = respuesta.statusCode();
        if (estado == 404 || estado == 422) {
            throw ExcepcionProveedor.monedaNoAdmitida("Frankfurter " + estado + " " + base + "/" + destino);
        }
        if (estado != 200) {
            throw ExcepcionProveedor.noDisponible("Frankfurter respondió " + estado, null);
        }
        return interpretar(respuesta.body(), base, destino);
    }

    private HttpResponse<String> enviar(HttpRequest peticion) {
        try {
            return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw ExcepcionProveedor.noDisponible("Sin respuesta de Frankfurter", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ExcepcionProveedor.noDisponible("Consulta interrumpida", e);
        }
    }

    private TasaCambio interpretar(String cuerpo, String base, String destino) {
        try {
            JsonNode json = mapeador.readTree(cuerpo);
            JsonNode tasa = json.path("rate");
            if (!tasa.isNumber() || tasa.decimalValue().signum() <= 0) {
                throw ExcepcionProveedor.noDisponible("Respuesta sin tasa válida", null);
            }
            return new TasaCambio(base, destino, tasa.decimalValue(),
                    LocalDate.parse(json.path("date").asText()));
        } catch (IOException | DateTimeParseException e) {
            throw ExcepcionProveedor.noDisponible("Respuesta ilegible de Frankfurter", e);
        }
    }
}
