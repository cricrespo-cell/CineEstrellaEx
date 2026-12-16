package tobal.cl.cineestrellaex.dao;

import tobal.cl.cineestrellaex.conexion.ConexionBD;
import tobal.cl.cineestrellaex.model.Cliente;
import tobal.cl.cineestrellaex.model.EntradaCine;
import tobal.cl.cineestrellaex.model.EntradaTradicional;
import tobal.cl.cineestrellaex.model.EntradaVIP;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MySqlEntradaCineDAO implements EntradaCineDAO {
    private static final int MAX_TRADICIONALES_ACTIVAS = 20;
    private static final int MAX_VIP_ACTIVAS = 8;

    @Override
    public List<EntradaCine> obtenerTodas() throws PersistenciaException {
        String sql = "SELECT e.codigo, e.tipo, e.pelicula, e.sala, e.horario, e.formato, e.idioma, " +
                "e.tipo_butaca, e.combo, e.estado, c.rut, c.nombre_completo, c.correo " +
                "FROM entrada_cine e JOIN cliente c ON c.rut = e.rut_cliente ORDER BY e.codigo";
        List<EntradaCine> entradas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                entradas.add(leerEntrada(filas));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar las entradas", e);
        }
        return entradas;
    }

    @Override
    public EntradaCine obtenerPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT e.codigo, e.tipo, e.pelicula, e.sala, e.horario, e.formato, e.idioma, " +
                "e.tipo_butaca, e.combo, e.estado, c.rut, c.nombre_completo, c.correo " +
                "FROM entrada_cine e JOIN cliente c ON c.rut = e.rut_cliente WHERE e.codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (fila.next()) {
                    return leerEntrada(fila);
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("buscar la entrada", e);
        }
        throw new PersistenciaException("No se encontró la entrada " + codigo + ".");
    }

    @Override
    public void insertar(EntradaCine entrada) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                guardarCliente(conexion, entrada.getCliente());
                int limite = EntradaTradicional.TIPO.equals(entrada.getTipo())
                        ? MAX_TRADICIONALES_ACTIVAS : MAX_VIP_ACTIVAS;
                if (contarActivas(conexion, entrada.getTipo()) >= limite) {
                    throw new PersistenciaException("Se alcanzó la capacidad máxima de entradas "
                            + entrada.getTipo() + " sin utilizar (" + limite + ").");
                }
                insertarEntrada(conexion, entrada);
                conexion.commit();
            } catch (PersistenciaException e) {
                rollback(conexion);
                throw e;
            } catch (SQLException e) {
                rollback(conexion);
                throw error("guardar la entrada", e);
            }
        } catch (SQLException e) {
            throw error("conectar con MySQL", e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, String estado) throws PersistenciaException {
        String sql = "UPDATE entrada_cine SET estado = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, estado);
            sentencia.setString(2, codigo);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la entrada " + codigo + ".");
            }
        } catch (SQLException e) {
            throw error("actualizar el estado", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM entrada_cine WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la entrada " + codigo + ".");
            }
        } catch (SQLException e) {
            throw error("eliminar la entrada", e);
        }
    }

    private void guardarCliente(Connection conexion, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, correo) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), correo = VALUES(correo)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getCorreo());
            sentencia.executeUpdate();
        }
    }

    private int contarActivas(Connection conexion, String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM entrada_cine WHERE tipo = ? AND estado <> 'Utilizada'";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, tipo);
            try (ResultSet fila = sentencia.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }
        }
    }

    private void insertarEntrada(Connection conexion, EntradaCine entrada) throws SQLException {
        String sql = "INSERT INTO entrada_cine " +
                "(codigo, rut_cliente, tipo, pelicula, sala, horario, formato, idioma, tipo_butaca, combo, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, entrada.getCodigo());
            sentencia.setString(2, entrada.getCliente().getRut());
            sentencia.setString(3, entrada.getTipo());
            sentencia.setString(4, entrada.getPelicula());
            sentencia.setString(5, entrada.getSala());
            sentencia.setString(6, entrada.getHorario());
            if (entrada instanceof EntradaTradicional) {
                EntradaTradicional tradicional = (EntradaTradicional) entrada;
                sentencia.setString(7, tradicional.getFormato());
                sentencia.setString(8, tradicional.getIdioma());
                sentencia.setNull(9, Types.VARCHAR);
                sentencia.setNull(10, Types.VARCHAR);
            } else {
                EntradaVIP vip = (EntradaVIP) entrada;
                sentencia.setNull(7, Types.VARCHAR);
                sentencia.setNull(8, Types.VARCHAR);
                sentencia.setString(9, vip.getTipoButaca());
                sentencia.setString(10, vip.getCombo());
            }
            sentencia.setString(11, entrada.getEstado());
            sentencia.executeUpdate();
        }
    }

    private EntradaCine leerEntrada(ResultSet fila) throws SQLException {
        Cliente cliente = new Cliente(fila.getString("rut"),
                fila.getString("nombre_completo"), fila.getString("correo"));
        String codigo = fila.getString("codigo");
        String pelicula = fila.getString("pelicula");
        String sala = fila.getString("sala");
        String horario = fila.getString("horario");
        EntradaCine entrada;
        if (EntradaTradicional.TIPO.equals(fila.getString("tipo"))) {
            entrada = new EntradaTradicional(codigo, pelicula, sala, horario, cliente,
                    fila.getString("formato"), fila.getString("idioma"));
        } else if (EntradaVIP.TIPO.equals(fila.getString("tipo"))) {
            entrada = new EntradaVIP(codigo, pelicula, sala, horario, cliente,
                    fila.getString("tipo_butaca"), fila.getString("combo"));
        } else {
            throw new SQLException("El tipo de entrada guardado no es válido.");
        }
        entrada.setEstado(fila.getString("estado"));
        return entrada;
    }

    private void rollback(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ignored) {
            // Se conserva el mensaje original.
        }
    }

    private PersistenciaException error(String operacion, Exception causa) {
        String detalle = causa.getMessage() == null ? "" : causa.getMessage().toLowerCase(Locale.ROOT);
        if (detalle.contains("duplicate entry")) {
            return new PersistenciaException("Ese código de butaca ya está registrado.", causa);
        }
        return new PersistenciaException("No se pudo " + operacion
                + ". Verifica que MySQL esté iniciado en Laragon y que exista la base cineestrellaex.", causa);
    }
}
