package tobal.cl.cineestrellaex.repository;

import tobal.cl.cineestrellaex.dao.EntradaCineDAO;
import tobal.cl.cineestrellaex.dao.MySqlEntradaCineDAO;
import tobal.cl.cineestrellaex.dao.PersistenciaException;
import tobal.cl.cineestrellaex.model.EntradaCine;

import java.util.List;
import java.util.Objects;

public class EntradaCineRepository {
    private final EntradaCineDAO dao;

    public EntradaCineRepository() {
        this(new MySqlEntradaCineDAO());
    }

    public EntradaCineRepository(EntradaCineDAO dao) {
        this.dao = Objects.requireNonNull(dao, "El DAO es obligatorio.");
    }

    public List<EntradaCine> consultarEntradas() throws RepositoryException {
        try {
            return dao.obtenerTodas();
        } catch (PersistenciaException e) {
            throw convertir(e);
        }
    }

    public EntradaCine consultarEntradas(String codigo) throws RepositoryException {
        try {
            return dao.obtenerPorCodigo(codigo);
        } catch (PersistenciaException e) {
            throw convertir(e);
        }
    }

    public void registrar(EntradaCine entrada) throws RepositoryException {
        try {
            dao.insertar(entrada);
        } catch (PersistenciaException e) {
            throw convertir(e);
        }
    }

    public String avanzarEstado(String codigo) throws RepositoryException {
        EntradaCine entrada = consultarEntradas(codigo);
        if (EntradaCine.ESTADO_UTILIZADA.equals(entrada.getEstado())) {
            throw new RepositoryException("La entrada ya está en estado Utilizada.");
        }

        String siguiente;
        try {
            siguiente = EntradaCine.siguienteEstado(entrada.getEstado());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException(e.getMessage(), e);
        }

        try {
            dao.actualizarEstado(codigo, siguiente);
        } catch (PersistenciaException e) {
            throw convertir(e);
        }
        return siguiente;
    }

    public void eliminar(String codigo) throws RepositoryException {
        try {
            dao.eliminar(codigo);
        } catch (PersistenciaException e) {
            throw convertir(e);
        }
    }

    private RepositoryException convertir(PersistenciaException e) {
        return new RepositoryException(e.getMessage(), e);
    }
}
