package Models;

public class Planet {
    private String name;
    private double radius;
    private double distanceToSun;
    private String texturePath;
    private double rotationSpeed; 
    private double gravity; //lực hút
    private double currentAngle;  
    private double axialTilt; // Độ nghiêng trục (độ)

    public Planet(String name, double radius, double distanceToSun, String texturePath, 
            			double rotationSpeed, double gravity, double axialTilt) {
		  this.name = name;
		  this.radius = radius;
		  this.distanceToSun = distanceToSun;
		  this.texturePath = texturePath;
		  this.rotationSpeed = rotationSpeed;
		  this.gravity = gravity;
		  this.axialTilt = axialTilt; 
		  this.currentAngle = Math.random() * 2 * Math.PI; 
    }

    // Getters
    public String getName() { return name; }
    public double getRadius() { return radius; }
    public double getDistanceToSun() { return distanceToSun; }
    public String getTexturePath() { return texturePath; }
    public double getRotationSpeed() { return rotationSpeed; }
    public double getGravity() { return gravity; }
    public double getAxialTilt() { return axialTilt; }
    public double getCurrentAngle() { return currentAngle;}
    public void setCurrentAngle(double currentAngle) { this.currentAngle = currentAngle; }
}
