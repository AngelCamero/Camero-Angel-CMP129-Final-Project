public class PityCount {
    private int count = 0;

    public int getCount() {
        return count;
    }

    public void recordPull(boolean gotFiveStar) {
        count = gotFiveStar ? 0 : count + 1;
    }
}
