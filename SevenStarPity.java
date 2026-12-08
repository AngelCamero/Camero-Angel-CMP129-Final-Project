public class SevenStarPity {
    private int count = 0;

    public int getCount() {
        return count;
    }

    public void recordPull(boolean gotSevenStar) {
        count = gotSevenStar ? 0 : count + 1;
    }
}
