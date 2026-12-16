package tobal.cl.cineestrellaex.dao;

import tobal.cl.cineestrellaex.model.EntradaCine;
import java.util.List;

public interface EntradaCineDAO {
    List<EntradaCine> obtenerTodas() throws PersistenciaException;

    EntradaCine obtenerPorCodigo(String codigo) throws PersistenciaException;

    void insertar(EntradaCine entrada) throws PersistenciaException;

    void actualizarEstado(String codigo, String estado) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
