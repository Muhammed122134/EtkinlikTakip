import database.DbHelper;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DropLogFKs {
    public static void main(String[] args) {
        String sql = "DECLARE @sql NVARCHAR(MAX) = N''; " +
                     "SELECT @sql += N'ALTER TABLE Loglar DROP CONSTRAINT ' + QUOTENAME(name) + N';' " +
                     "FROM sys.foreign_keys " +
                     "WHERE parent_object_id = OBJECT_ID(N'Loglar') " +
                     "AND referenced_object_id IN (OBJECT_ID(N'Etkinlikler'), OBJECT_ID(N'Biletler')); " +
                     "IF @sql IS NOT NULL AND LEN(@sql) > 0 " +
                     "EXEC sp_executesql @sql;";
        
        try (Connection conn = DbHelper.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            System.out.println("Loglar tablosundaki FK kısıtlamaları başarıyla kaldırıldı (varsa).");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}