package taxify;

public class Taxi extends Vehicle {
        private static final double RATE = 2.0;

        public Taxi(int id, IDriver driver, ILocation location) {
                super(id, driver, location);
        }

        @Override
        public double calculateCost() {
                return super.calculateCost() * RATE;
        }
}
