package Models;

public class Moon {
    private String name;
    private double radius;
    private double distanceToPlanet;
    private String texturePath;
    private double rotationSpeed;
    private double axialTilt;
    private String planetName;
    private double currentAngle; 

    public Moon(String name, double radius, double distanceToPlanet, String texturePath, 
                double rotationSpeed, double axialTilt, String planetName) {
        this.name = name;
        this.radius = radius;
        this.distanceToPlanet = distanceToPlanet;
        this.texturePath = texturePath;
        this.rotationSpeed = rotationSpeed;
        this.axialTilt = axialTilt;
        this.planetName = planetName;
        this.currentAngle = Math.random() * 2 * Math.PI; // Vị trí ngẫu nhiên ban đầu
    }

    public String getName() { return name; }
    public double getRadius() { return radius; }
    public double getDistanceToPlanet() { return distanceToPlanet; }
    public String getTexturePath() { return texturePath; }
    public double getRotationSpeed() { return rotationSpeed; }
    public double getAxialTilt() { return axialTilt; }
    public String getPlanetName() { return planetName; }
    
    public double getCurrentAngle() { return currentAngle; }
    public void setCurrentAngle(double currentAngle) { this.currentAngle = currentAngle; }
}