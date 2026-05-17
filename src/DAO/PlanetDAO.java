package DAO;

import Models.Moon;
import Models.ArtificialSatellite;
import Models.Planet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlanetDAO {
    
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=solarsystem_db;encrypt=false;";
    private static final String USER = "sa";	
    private static final String PASS = "123456";

    // Hàm lấy danh sách hành tinh từ CSDL
    public List<Planet> getAllPlanets() {
        List<Planet> planets = new ArrayList<>();
        
        try {
            // Kết nối CSDL
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            Statement stmt = conn.createStatement();
            
            // Chạy câu lệnh Query
            String sql = "SELECT * FROM planets";
            ResultSet rs = stmt.executeQuery(sql);
            
            // Đọc dữ liệu và tạo Object
            while (rs.next()) {
                String name = rs.getString("name");
                double radius = rs.getDouble("radius");
                double distance = rs.getDouble("distanceToSun");
                String texture = rs.getString("texturePath");
                double rotation = rs.getDouble("rotationSpeed");
                double gravity = rs.getDouble("gravity");
                double tilt = rs.getDouble("axialTilt");
                
                // Khởi tạo đối tượng Planet và thêm vào danh sách
                Planet planet = new Planet(name, radius, distance, texture, rotation, gravity, tilt);
                planets.add(planet);
            }
            
            // Đóng kết nối
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            System.out.println("Lỗi kết nối CSDL: " + e.getMessage());
            e.printStackTrace();
        }
        
        return planets;
    }
    
    public List<Moon> getMoonsByPlanet(String pName) {
        List<Moon> moons = new ArrayList<>();
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            
            String sql = "SELECT * FROM moons WHERE planetName = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, pName); 
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Moon moon = new Moon(
                    rs.getString("name"),
                    rs.getDouble("radius"),
                    rs.getDouble("distanceToPlanet"),
                    rs.getString("texturePath"),
                    rs.getDouble("rotationSpeed"),
                    rs.getDouble("axialTilt"),
                    rs.getString("planetName")
                );
                moons.add(moon);
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (Exception e) {
            System.out.println("Lỗi tải vệ tinh: " + e.getMessage());
        }
        return moons;
    }
    
    public List<ArtificialSatellite> getArtificialSatellites(String pName) {
        List<ArtificialSatellite> satellites = new ArrayList<>();
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            String sql = "SELECT * FROM artificial_satellites WHERE planetName = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, pName);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                satellites.add(new ArtificialSatellite(
                    rs.getString("name"),
                    rs.getDouble("longitude"),
                    rs.getDouble("latitude"),
                    rs.getDouble("altitude"),
                    rs.getString("planetName")
                ));
            }
            rs.close(); pstmt.close(); conn.close();
        } catch (Exception e) {
            System.out.println("Lỗi tải vệ tinh nhân tạo: " + e.getMessage());
        }
        return satellites;
    }
    
    public boolean addArtificialSatellite(ArtificialSatellite sat) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            String sql = "INSERT INTO artificial_satellites (name, longitude, latitude, altitude, planetName) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, sat.getName());
            pstmt.setDouble(2, sat.getLongitude()); 
            pstmt.setDouble(3, sat.getLatitude());
            pstmt.setDouble(4, sat.getAltitude());
            pstmt.setString(5, sat.getPlanetName());
            
            int rowsInserted = pstmt.executeUpdate();
            pstmt.close(); conn.close();
            
            return rowsInserted > 0;
        } catch (Exception e) {
            System.out.println("Lỗi thêm vệ tinh nhân tạo: " + e.getMessage());
            return false;
        }
    }
    
}