public class Player {
    private final String name;
    private int position;

    Player(String name) {
        this.name = name;
        this.position = 0;
    }

    String getName() {
        return name;
    }

    int getPosition() {
        return position;
    }

    void setPosition(int position) {
        this.position = position;
    }
}
