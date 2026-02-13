package asikOOP.transport.management.system;
import asikOOP.transport.management.system.db_connection;
import asikOOP.transport.management.system.Transport;
import org.springframework.stereotype.Repository;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TransportRepo {

    public List<Transport> findAll(String dir) {
        String direction = "ASC";
        if (dir != null && dir.equalsIgnoreCase("desc")) {
            direction = "DESC";
        }

        String sql = "SELECT id, bustaxi, model FROM transport ORDER BY id " + direction;
        List<Transport> list = new ArrayList<>();

        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Transport(
                        rs.getLong("id"),
                        rs.getBoolean("bustaxi"),
                        rs.getString("model")
                ));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("DB error in findAll(dir)", e);
        }
    }

    public List<Transport> findAll(String sort, String dir) {
        String sortColumn = switch (sort == null ? "" : sort.toLowerCase()) {
            case "id" -> "id";
            case "bustaxi" -> "bustaxi";
            case "model" -> "model";
            default -> "id";
        };

        String direction = (dir != null && dir.equalsIgnoreCase("desc")) ? "DESC" : "ASC";

        String sql = "SELECT id, bustaxi, model FROM transport ORDER BY " + sortColumn + " " + direction;

        List<Transport> list = new ArrayList<>();
        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Transport(
                        rs.getLong("id"),
                        rs.getBoolean("bustaxi"),
                        rs.getString("model")
                ));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("DB error in findAll(sort,dir)", e);
        }
    }

    public List<Transport> findAllFiltered(String model, String type, String sort, String dir) {


        String sortColumn = switch (sort == null ? "" : sort.toLowerCase()) {
            case "id" -> "id";
            case "bustaxi" -> "bustaxi";
            case "model" -> "model";
            default -> "id";
        };

        String direction = (dir != null && dir.equalsIgnoreCase("desc")) ? "DESC" : "ASC";

        StringBuilder sql = new StringBuilder(
                "SELECT id, bustaxi, model FROM transport WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();


        if (model != null && !model.trim().isEmpty()) {
            sql.append(" AND model ILIKE ?");
            params.add("%" + model.trim() + "%");
        }


        if (type != null) {
            String t = type.toLowerCase();
            if (t.equals("bus")) {
                sql.append(" AND bustaxi = ?");
                params.add(true);
            } else if (t.equals("taxi")) {
                sql.append(" AND bustaxi = ?");
                params.add(false);
            }
        }

        sql.append(" ORDER BY ").append(sortColumn).append(" ").append(direction);

        List<Transport> list = new ArrayList<>();
        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transport(
                            rs.getLong("id"),
                            rs.getBoolean("bustaxi"),
                            rs.getString("model")
                    ));
                }
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("DB error in findAllFiltered()", e);
        }
    }


    public Optional<Transport> findById(long id) {
        String sql = "SELECT id, bustaxi, model FROM transport WHERE id = ?";

        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                return Optional.of(new Transport(
                        rs.getLong("id"),
                        rs.getBoolean("bustaxi"),
                        rs.getString("model")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error in findById()", e);
        }
    }

    public Transport insert(boolean busTaxi, String model) {
        String sql = "INSERT INTO transport (bustaxi, model) VALUES (?, ?) RETURNING id";

        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setBoolean(1, busTaxi);
            ps.setString(2, model);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long id = rs.getLong(1);
                return new Transport(id, busTaxi, model);
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error in insert()", e);
        }
    }

    public boolean update(long id, boolean busTaxi, String model) {
        String sql = "UPDATE transport SET bustaxi = ?, model = ? WHERE id = ?";

        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setBoolean(1, busTaxi);
            ps.setString(2, model);
            ps.setLong(3, id);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("DB error in update()", e);
        }
    }

    public boolean delete(long id) {
        String sql = "DELETE FROM transport WHERE id = ?";

        try (Connection c = db_connection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("DB error in delete()", e);
        }
    }
}
