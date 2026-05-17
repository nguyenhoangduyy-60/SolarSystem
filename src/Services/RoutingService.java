package Services;

import Models.ArtificialSatellite;
import Models.Planet;
import java.util.*;

public class RoutingService {

    public boolean isUploaded = false;
    public int holdingSatIndex = -1;
    public double uploadTime = 0;
    public boolean isCompleted = false;

    
    public static class LiveStatus {
        public int statusCode; // 0: Đang chờ A, 1: Vừa tải lên A, 2: Đang chờ B, 3: Xong
        public String satA;
        public String satB;
        public List<String> path;
    }

    // Hàm này sẽ được gọi liên tục 60 lần/giây bởi đồng hồ thực
    public LiveStatus checkRealtimeRouting(Planet planet, List<ArtificialSatellite> satellites, 
                                           double latA, double lonA, double latB, double lonB, 
                                           double coverageRadius, double currentTime) {
        
        LiveStatus status = new LiveStatus();
        if (isCompleted) {
            status.statusCode = 3; return status;
        }

        double R = 150; 
        double maxLaserDistance = R * 2.5; 
        double[] posA = getSphericalToCartesian(R, latA, lonA);
        double[] posB = getSphericalToCartesian(R, latB, lonB);

        // Lấy vị trí của tất cả vệ tinh tại GIÂY HIỆN TẠI
        List<double[]> currentPositions = new ArrayList<>();
        for (ArtificialSatellite sat : satellites) {
            currentPositions.add(getSatellitePositionAtTime(planet, sat, R, currentTime));
        }

        // GIAI ĐOẠN 1: CHỜ VỆ TINH ĐẾN A
        if (!isUploaded) {
            status.statusCode = 0; // Đang chờ A
            for (int i = 0; i < satellites.size(); i++) {
                if (getDistance(currentPositions.get(i), posA) <= coverageRadius) {
                    isUploaded = true;
                    holdingSatIndex = i;
                    uploadTime = currentTime;
                    
                    status.statusCode = 1; // Đánh dấu KHOẢNH KHẮC vừa tải lên thành công
                    status.satA = satellites.get(i).getName();
                    return status;
                }
            }
        } 
        // GIAI ĐOẠN 2: ĐÃ CÓ DỮ LIỆU, CHỜ MẠNG LƯỚI ĐẾN B
        else {
            status.statusCode = 2; // Đang chờ B
            List<Integer> endSatIndices = new ArrayList<>();
            for (int i = 0; i < satellites.size(); i++) {
                if (getDistance(currentPositions.get(i), posB) <= coverageRadius) {
                    endSatIndices.add(i);
                }
            }

            for (int endSatIdx : endSatIndices) {
                List<Integer> pathIndices = findShortestLaserPath(currentPositions, holdingSatIndex, endSatIdx, R, maxLaserDistance);
                if (pathIndices != null) {
                    isCompleted = true; // Hoàn thành
                    status.statusCode = 3;
                    status.satB = satellites.get(endSatIdx).getName();
                    status.path = new ArrayList<>();
                    for (int idx : pathIndices) {
                        status.path.add(satellites.get(idx).getName());
                    }
                    return status;
                }
            }
        }
        return status;
    }

    private List<Integer> findShortestLaserPath(List<double[]> positions, int start, int end, double planetRadius, double maxDist) {
        int n = positions.size(); double[] dist = new double[n]; int[] prev = new int[n];
        Arrays.fill(dist, Double.MAX_VALUE); Arrays.fill(prev, -1);
        dist[start] = 0;
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingDouble(i -> dist[i])); pq.add(start);

        while (!pq.isEmpty()) {
            int u = pq.poll(); if (u == end) break; 
            for (int v = 0; v < n; v++) {
                if (u == v) continue;
                double d = getDistance(positions.get(u), positions.get(v));
                if (d <= maxDist && hasLineOfSight(positions.get(u), positions.get(v), planetRadius)) {
                    if (dist[u] + d < dist[v]) { dist[v] = dist[u] + d; prev[v] = u; pq.add(v); }
                }
            }
        }
        if (dist[end] == Double.MAX_VALUE) return null; 
        List<Integer> path = new ArrayList<>();
        for (int at = end; at != -1; at = prev[at]) path.add(at);
        Collections.reverse(path); return path;
    }

    private boolean hasLineOfSight(double[] p1, double[] p2, double R) {
        double dx = p2[0] - p1[0]; double dy = p2[1] - p1[1]; double dz = p2[2] - p1[2];
        double a = dx*dx + dy*dy + dz*dz; double b = 2 * (p1[0]*dx + p1[1]*dy + p1[2]*dz); double c = p1[0]*p1[0] + p1[1]*p1[1] + p1[2]*p1[2] - R*R;
        double delta = b*b - 4*a*c;
        if (delta < 0) return true; 
        double t1 = (-b - Math.sqrt(delta)) / (2*a); double t2 = (-b + Math.sqrt(delta)) / (2*a);
        if ((t1 > 0 && t1 < 1) || (t2 > 0 && t2 < 1)) return false; 
        return true; 
    }

    private double[] getSphericalToCartesian(double R, double lat, double lon) {
        double latRad = Math.toRadians(lat); double lonRad = Math.toRadians(lon);
        return new double[]{R * Math.cos(latRad) * Math.cos(lonRad), -R * Math.sin(latRad), R * Math.cos(latRad) * Math.sin(lonRad)};
    }

    private double[] getSatellitePositionAtTime(Planet planet, ArtificialSatellite sat, double planetRadius, double t) {
        double r = planetRadius + sat.getAltitude();
        double angularVelocity = Math.sqrt(planet.getGravity() / Math.pow(r, 3));
        double currentAngle = Math.toRadians(sat.getLongitude()) + (angularVelocity * t * 15.0); 
        double x_flat = r * Math.cos(currentAngle); double y_flat = 0; double z_flat = r * Math.sin(currentAngle);
        double latRad = Math.toRadians(sat.getLatitude());
        return new double[]{ x_flat * Math.cos(latRad) - y_flat * Math.sin(latRad), x_flat * Math.sin(latRad) + y_flat * Math.cos(latRad), z_flat };
    }

    private double getDistance(double[] p1, double[] p2) {
        return Math.sqrt(Math.pow(p1[0] - p2[0], 2) + Math.pow(p1[1] - p2[1], 2) + Math.pow(p1[2] - p2[2], 2));
    }
}