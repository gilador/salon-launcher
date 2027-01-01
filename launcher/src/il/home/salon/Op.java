package il.home.salon;

/** Everything a drawing file can ask to be drawn. docs/places/README.md describes them for whoever writes one. */
enum Op {
    // both in the still picture and in what moves
    RECT(3, 5, 5, 1), DISC(3, 4, 5, 1), SEG(3, 6, 64, 1), SHINE(3, 5, 5, 8), VEIL(3, 5, 5, 8),
    PUSH(3, 5, 5, 1), WINDOW(3, 4, 4, 1), POP(3, 0, 0, 1),
    // the still picture, the parts and the cloth
    RING(1, 5, 5, 1), POLY(1, 7, 65, 1), CAP(1, 5, 5, 1), DOOR(1, 5, 5, 1), TWO(1, 6, 7, 2), ONION(1, 6, 6, 2), DOME(1, 6, 6, 2),
    GROUND(1, 4, 6, 10), SEA(1, 3, 3, 2), PINE(1, 4, 4, 3), POLE(1, 4, 4, 4), PEAK(1, 9, 13, 60), ROCK(1, 11, 11, 200), LAMP(1, 3, 3, 1), PANE(1, 6, 6, 1), STAR(1, 4, 4, 2),
    PATH(1, 0, 0, 1), MOVE(1, 2, 2, 1), LINE(1, 2, 2, 1), QUAD(1, 4, 4, 1), CUBIC(1, 6, 6, 1), ARC(1, 6, 6, 1), CLOSE(1, 0, 0, 1),
    FILL(1, 1, 1, 1), HOLES(1, 1, 1, 1), STROKE(1, 2, 2, 1), FADE(1, 6, 6, 1), ERASE(1, 0, 0, 1), INSIDE(1, 0, 0, 1),
    // what moves
    PART(2, 3, 7, 2), SPARK(2, 6, 6, 1), GLINTS(2, 3, 3, 90), GLITTER(2, 5, 5, 60), BIRDS(2, 3, 3, 40), BEAM(2, 8, 8, 4);

    static final int STILL = 1, MOVING = 2;
    final int where, least, most, weight;

    Op(int where, int least, int most, int weight) {
        this.where = where;
        this.least = least;
        this.most = most;
        this.weight = weight;
    }

    /** Lasts until its "end". */
    boolean opens() {
        return this == PUSH || this == WINDOW || this == INSIDE;
    }

    static Op of(String word) {
        for (Op o : values()) if (o != POP && o.name().toLowerCase(java.util.Locale.ROOT).equals(word)) return o;
        return null;
    }
}
