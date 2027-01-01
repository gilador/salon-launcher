package il.home.salon;

/** Makes the distant places that Atlas lists. */
final class Places {
    private Places() {}

    /** For the test extras: a place by its key, or -1. */
    static int find(String key) {
        return Atlas.find(key);
    }

    /** A new one each time: only the place on screen is kept. */
    static Place make(int i) {
        Sheet sheet = Atlas.sheet(i);
        if (sheet != null) return new Drawing(sheet, sheet.compile());
        switch (Tour.KEYS[i]) {
            case "alps": return new Alps();
            case "giza": return new Giza();
            case "paris": return new Paris();
            case "fuji": return new Fuji();
            case "santorini": return new Santorini();
            case "newyork": return new NewYork();
            case "norway": return new Norway();
            case "venice": return new Venice();
            case "london": return new London();
            case "jerusalem": return new Jerusalem();
            case "machu": return new MachuPicchu();
            case "taj": return new TajMahal();
            case "wall": return new GreatWall();
            case "kilimanjaro": return new Kilimanjaro();
            case "rio": return new Rio();
            case "sydney": return new Sydney();
            case "monument": return new MonumentValley();
            case "halong": return new HaLong();
            default: return new Holland();
        }
    }
}
