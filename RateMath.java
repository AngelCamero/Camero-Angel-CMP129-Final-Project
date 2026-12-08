public class RateMath {
    public static double calculateRate(int pullCount) {
        if (pullCount < 10) {
            return 0.01; // 1% for pulls less than 10
        } else if (pullCount < 20) {
            return 0.02; // 2% for pulls between 10 and 19
        } else if (pullCount < 30) {
            return 0.03; // 3% for pulls between 20 and 29
        } else if (pullCount < 40) {
            return 0.04; // 4% for pulls between 30 and 39
        } else if (pullCount < 50) {
            return 0.05; // 5% for pulls between 40 and 49
        } else if (pullCount < 60) {
            return 0.06; // 6% for pulls between 50 and 59
        } else if (pullCount < 70) {
            return 0.07; // 7% for pulls between 60 and 69
        } else if (pullCount < 80) {
            return 0.08; // 8% for pulls between 70 and 79
        } else if (pullCount < 90) {
            return 0.09; // 9% for pulls between 80 and 89
        } else {
            return 1.00; // Guaranteed rate after reaching the pity count of 90
        }
    }
}
