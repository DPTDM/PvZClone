public enum PlantType {
    SHOOTER("Moonflower", 100, "moonflower_idle.png"),
    SUNFLOWER("Moonlamp", 50, "moonlamp_bloom.png"),
    WALL_NUT("Wall-nut", 50, "broccoli_idle1.png");

    private final String displayName;
    private final int sunCost;
    private final String imageFile;

    PlantType(String displayName, int sunCost, String imageFile) {
        this.displayName = displayName;
        this.sunCost = sunCost;
        this.imageFile = imageFile;
    }

    public String getDisplayName() { return displayName; }
    public int getSunCost() { return sunCost; }
    public String getImageFile() { return imageFile; }
}
