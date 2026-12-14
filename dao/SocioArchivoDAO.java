package cl.duoc.gimnasiogriego.dao;

import cl.duoc.gimnasiogriego.model.Socio;
import cl.duoc.gimnasiogriego.model.SocioClases;
import cl.duoc.gimnasiogriego.model.SocioMusculacion;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Implementación alternativa de SocioDAO que guarda los datos en archivos JSON usando Gson
public class SocioArchivoDAO implements SocioDAO {

    private static final String ARCHIVO_MUSCULACION = "socios_musculacion.json";
    private static final String ARCHIVO_CLASES = "socios_clases.json";

    private static final Type TIPO_LISTA_MUSC = new TypeToken<List<SocioMusculacion>>() {}.getType();
    private static final Type TIPO_LISTA_CLASES = new TypeToken<List<SocioClases>>() {}.getType();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException {
        List<Socio> todos = new ArrayList<>();
        todos.addAll(leerLista(ARCHIVO_MUSCULACION, TIPO_LISTA_MUSC));
        todos.addAll(leerLista(ARCHIVO_CLASES, TIPO_LISTA_CLASES));
        return todos;
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        socio.setId(siguienteId());
        if (socio instanceof SocioMusculacion musc) {
            List<SocioMusculacion> lista = leerLista(ARCHIVO_MUSCULACION, TIPO_LISTA_MUSC);
            lista.add(musc);
            guardar(ARCHIVO_MUSCULACION, lista);
        } else if (socio instanceof SocioClases clases) {
            List<SocioClases> lista = leerLista(ARCHIVO_CLASES, TIPO_LISTA_CLASES);
            lista.add(clases);
            guardar(ARCHIVO_CLASES, lista);
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        eliminar(socio.getId());
        if (socio instanceof SocioMusculacion musc) {
            List<SocioMusculacion> lista = leerLista(ARCHIVO_MUSCULACION, TIPO_LISTA_MUSC);
            lista.add(musc);
            guardar(ARCHIVO_MUSCULACION, lista);
        } else if (socio instanceof SocioClases clases) {
            List<SocioClases> lista = leerLista(ARCHIVO_CLASES, TIPO_LISTA_CLASES);
            lista.add(clases);
            guardar(ARCHIVO_CLASES, lista);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        List<SocioMusculacion> musc = leerLista(ARCHIVO_MUSCULACION, TIPO_LISTA_MUSC);
        if (musc.removeIf(s -> s.getId() == id)) {
            guardar(ARCHIVO_MUSCULACION, musc);
            return;
        }
        List<SocioClases> clases = leerLista(ARCHIVO_CLASES, TIPO_LISTA_CLASES);
        if (clases.removeIf(s -> s.getId() == id)) {
            guardar(ARCHIVO_CLASES, clases);
            return;
        }
        throw new PersistenciaException("No se encontró el socio con ID " + id);
    }

    private int siguienteId() throws PersistenciaException {
        int max = 0;
        for (Socio s : obtenerTodos()) {
            if (s.getId() > max) max = s.getId();
        }
        return max + 1;
    }

    private <T> List<T> leerLista(String archivo, Type tipo) throws PersistenciaException {
        Path ruta = Path.of(archivo);
        if (!Files.exists(ruta)) return new ArrayList<>();
        try {
            String json = Files.readString(ruta, StandardCharsets.UTF_8);
            List<T> lista = gson.fromJson(json, tipo);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException e) {
            throw new PersistenciaException("Error leyendo JSON: " + archivo, e);
        }
    }

    private <T> void guardar(String archivo, List<T> lista) throws PersistenciaException {
        try {
            Files.writeString(Path.of(archivo), gson.toJson(lista), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Error escribiendo JSON: " + archivo, e);
        }
    }
}
