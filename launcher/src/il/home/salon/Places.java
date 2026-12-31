package il.home.salon;

/** All the distant places, in the order they come round. */
final class Places {
    static final int N = 20;

    private Places() {}

    /** For the test extras: a place by its key, or -1. */
    static int find(String key) {
        for (int i = 0; key != null && i < N; i++) if (make(i).key.equals(key)) return i;
        return -1;
    }

    /** A new one each time: only the place on screen is kept. */
    static Place make(int i) {
        switch (i) {
            case 0: return new Alps();
            case 1: return new Giza();
            case 2: return new Paris();
            case 3: return new Fuji();
            case 4: return new Santorini();
            case 5: return new NewYork();
            case 6: return new Norway();
            case 7: return new Cappadocia();
            case 8: return new Venice();
            case 9: return new London();
            case 10: return new Jerusalem();
            case 11: return new MachuPicchu();
            case 12: return new TajMahal();
            case 13: return new GreatWall();
            case 14: return new Kilimanjaro();
            case 15: return new Rio();
            case 16: return new Sydney();
            case 17: return new MonumentValley();
            case 18: return new HaLong();
            default: return new Holland();
        }
    }
}
