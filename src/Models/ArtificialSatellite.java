package Models;

public class ArtificialSatellite {
    private String name;
    private double longitude; // kinh do
    private double latitude; // vi do
    private double altitude; // do cao
    private String planetName;
    private double currentAngle; 

    public ArtificialSatellite(String name, double longitude, double latitude, double altitude, String planetName) {
        this.name = name;
        this.setLongitude(longitude);
        this.latitude = latitude;
        this.altitude = altitude;
        this.planetName = planetName;
        
        this.currentAngle = Math.toRadians(longitude);
    }

    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getAltitude() { return altitude; }
    public String getPlanetName() { return planetName; }
    
    public double getCurrentAngle() { return currentAngle; }
    public void setCurrentAngle(double currentAngle) { this.currentAngle = currentAngle; }

	public double getLongitude() { return longitude; }

	public void setLongitude(double longitude) { this.longitude = longitude; }
}