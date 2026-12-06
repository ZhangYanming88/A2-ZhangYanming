/** The running number of admissions across all attractions in one park. */
final class SeatCounter {
    private long seats;

    synchronized void add(long served) {
        seats += served;
    }

    synchronized long get() {
        return seats;
    }
}
