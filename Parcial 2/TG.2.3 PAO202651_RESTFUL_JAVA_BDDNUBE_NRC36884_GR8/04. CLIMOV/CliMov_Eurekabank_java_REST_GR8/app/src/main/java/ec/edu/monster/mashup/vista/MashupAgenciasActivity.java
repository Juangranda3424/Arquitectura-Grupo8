package ec.edu.monster.mashup.vista;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import ec.edu.monster.databinding.ActivityMashupAgenciasBinding;
import ec.edu.monster.mashup.controlador.AgenciasMashupControlador;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.AgenciasJson;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Agencias y rutas: la página del mapa del Mashup web (Leaflet, OpenStreetMap, geolocalización y OSRM) dentro de un
 * {@link WebView}. La app pide las agencias al servidor con las credenciales de la sesión y se las entrega a la página: la
 * página nunca ve credenciales ni llama al servidor de EurekaBank. Leaflet y la página van empaquetados en la app (carpeta
 * {@code assets/mashup}); solo los mosaicos del mapa y las rutas salen a internet. El permiso de ubicación se pide solo
 * cuando el usuario toca «Usar mi ubicación actual».
 */
public class MashupAgenciasActivity extends PantallaMashupActivity {

    /** Origen https ficticio desde el que se sirven las páginas empaquetadas (la geolocalización exige un origen seguro). */
    private static final String ORIGEN = "appassets.androidplatform.net";
    private static final String PAGINA = "https://" + ORIGEN + "/mashup/mapa.html";
    private static final String RUTA_ASSETS = "/mashup/";

    private ActivityMashupAgenciasBinding binding;
    private AgenciasMashupControlador controlador;
    private boolean paginaLista;
    private boolean entregado;
    private List<AgenciaMapa> agencias;
    private String errorCarga;

    /** Petición de ubicación de la página que espera la respuesta del usuario al permiso de Android. */
    private GeolocationPermissions.Callback pendiente;
    private String pendienteOrigen;

    private final ActivityResultLauncher<String[]> permisos =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), resultado -> {
                boolean concedido = false;
                for (Boolean valor : resultado.values()) {
                    concedido |= Boolean.TRUE.equals(valor);
                }
                responderUbicacion(concedido);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlador = controlador(AgenciasMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }
        binding = ActivityMashupAgenciasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_AGENCIAS);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnVolver.setOnClickListener(v -> finish());
        ajustarEncabezado(getResources().getConfiguration());
        GeolocationPermissions.getInstance().clear("https://" + ORIGEN);
        configurarMapa(binding.webMapa);
        binding.webMapa.loadUrl(PAGINA);

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            agencias = estado.datos.valor;
            errorCarga = !estado.ocupado && estado.error ? estado.mensaje : null;
            entregarAgencias();
        });
        controlador.cargar();
    }

    /** La pantalla no se recrea al rotar (conserva el mapa): en horizontal se oculta el encabezado para darle altura. */
    @Override
    public void onConfigurationChanged(Configuration configuracion) {
        super.onConfigurationChanged(configuracion);
        if (binding != null) {
            ajustarEncabezado(configuracion);
        }
    }

    private void ajustarEncabezado(Configuration configuracion) {
        boolean horizontal = configuracion.orientation == Configuration.ORIENTATION_LANDSCAPE;
        binding.txtEncabezado.setVisibility(horizontal ? View.GONE : View.VISIBLE);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configurarMapa(WebView web) {
        WebSettings ajustes = web.getSettings();
        // El mapa de Leaflet necesita JavaScript; la página es propia y va empaquetada en la app
        ajustes.setJavaScriptEnabled(true);
        ajustes.setAllowFileAccess(false);
        ajustes.setAllowContentAccess(false);
        ajustes.setGeolocationEnabled(true);
        ajustes.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        ajustes.setSupportZoom(false);
        ajustes.setBuiltInZoomControls(false);
        // OpenStreetMap exige identificar la aplicación en sus mosaicos
        ajustes.setUserAgentString(ajustes.getUserAgentString() + " EurekaBankMashup/" + versionApp());

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView vista, WebResourceRequest peticion) {
                return servirAsset(peticion.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView vista, WebResourceRequest peticion) {
                return true; // la página no tiene enlaces: no se navega a ninguna otra
            }

            @Override
            public void onPageFinished(WebView vista, String url) {
                paginaLista = true;
                entregarAgencias();
            }

            @Override
            public void onPageStarted(WebView vista, String url, Bitmap icono) {
                paginaLista = false;
                entregado = false;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origen, GeolocationPermissions.Callback devolver) {
                if (tienePermisoDeUbicacion()) {
                    devolver.invoke(origen, true, false);
                    return;
                }
                pendiente = devolver;
                pendienteOrigen = origen;
                permisos.launch(new String[] {Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION});
            }
        });
    }

    /** Sirve la página, Leaflet y las imágenes desde la carpeta de assets, solo bajo {@code /mashup/}. */
    private WebResourceResponse servirAsset(Uri url) {
        if (!ORIGEN.equals(url.getHost())) {
            return null; // mosaicos de OpenStreetMap y rutas de OSRM: los carga el WebView por la red
        }
        String ruta = url.getPath();
        if (ruta == null || !ruta.startsWith(RUTA_ASSETS) || ruta.contains("..")) {
            return respuestaVacia(404);
        }
        try {
            InputStream contenido = getAssets().open(ruta.substring(1));
            return new WebResourceResponse(tipo(ruta), "UTF-8", contenido);
        } catch (IOException e) {
            return respuestaVacia(404);
        }
    }

    private static WebResourceResponse respuestaVacia(int codigo) {
        return new WebResourceResponse("text/plain", "UTF-8", codigo, "No encontrado", null,
                new ByteArrayInputStream(new byte[0]));
    }

    private static String tipo(String ruta) {
        if (ruta.endsWith(".html")) {
            return "text/html";
        }
        if (ruta.endsWith(".js")) {
            return "text/javascript";
        }
        if (ruta.endsWith(".css")) {
            return "text/css";
        }
        if (ruta.endsWith(".png")) {
            return "image/png";
        }
        return "application/octet-stream";
    }

    /** Entrega las agencias (o el error de la consulta) a la página, una vez que la página y los datos están listos. */
    private void entregarAgencias() {
        if (!paginaLista || entregado || binding == null) {
            return;
        }
        String guion;
        if (agencias != null) {
            guion = "if (window.EurekaMapa) { EurekaMapa.cargarAgencias(" + AgenciasJson.aJson(agencias) + "); }";
        } else if (errorCarga != null) {
            guion = "if (window.EurekaMapa) { EurekaMapa.errorAgencias(" + JSONObject.quote(errorCarga) + "); }";
        } else {
            return; // todavía se están consultando
        }
        binding.webMapa.evaluateJavascript(guion, null);
        entregado = true;
    }

    private boolean tienePermisoDeUbicacion() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Responde a la página con lo que decidió el usuario; si no la autorizó, la página ofrece marcar el punto a mano. */
    private void responderUbicacion(boolean concedido) {
        if (pendiente != null) {
            // Si se niega, la negativa se recuerda mientras dure la pantalla: sin eso el WebView vuelve a preguntar en bucle
            // y la página nunca recibe el error. Se borra al abrir la pantalla de nuevo.
            pendiente.invoke(pendienteOrigen, concedido, !concedido);
            pendiente = null;
        }
    }

    private String versionApp() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null) {
            binding.webMapa.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (binding != null) {
            binding.webMapa.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (binding != null) {
            ViewGroup padre = (ViewGroup) binding.webMapa.getParent();
            if (padre != null) {
                padre.removeView(binding.webMapa);
            }
            binding.webMapa.destroy();
        }
        super.onDestroy();
        binding = null;
    }
}
