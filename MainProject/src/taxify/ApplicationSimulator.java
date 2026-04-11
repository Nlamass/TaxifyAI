package taxify;

import java.util.List;

public class ApplicationSimulator implements IApplicationSimulator, IObserver {
	private ITaxiCompany company;
        private List<IUser> users;
        private List<IVehicle> vehicles;

        public ApplicationSimulator(ITaxiCompany company, List<IUser> users, List<IVehicle> vehicles) {
                this.company = company;
                this.users = users;
                this.vehicles = vehicles;
        }

        @Override
        public void show() {
        	// show the status of the vehicles
	        System.out.println("\n" + this.company.getName() + " status \n");
                for (IVehicle vehicle : this.vehicles) {
                        System.out.println(vehicle.toString());
                }
        }

        @Override
        public void showStatistics() {
		// show the statistics of the company
                String s = "\n" + this.company.getName() + " statistics \n";

                for (IVehicle vehicle : this.vehicles) {
                        s = s + "\n" +
                            String.format("%-8s", vehicle.getClass().getSimpleName()) +
                            String.format("%2s",  vehicle.getId()) + " " +
                            String.format("%2s",  vehicle.getStatistics().getServices()) + " services " +
                            String.format("%3s",  vehicle.getStatistics().getDistance()) + " km. " +
                            String.format("%5s",  vehicle.getStatistics().getBilling()) + " eur. " +
                            String.format("%2s",  vehicle.getStatistics().getReviews()) + " reviews " +
                            String.format("%-4s", vehicle.getStatistics().getStars()) + " stars" +
                            "  driver: " + vehicle.getDriver().getFirstName() + " " + vehicle.getDriver().getLastName() +
                            " rating: " + vehicle.getDriver().getRating();
                }

                System.out.println(s);
        }

        @Override
        public void update() {
		// move vehicles to their next location
                for (IVehicle vehicle : this.vehicles) {
                        vehicle.move();
                }
        }

        @Override
        public void requestService() {
                //randomly pick ride type
                RideType[] types = RideType.values();
                RideType rideType = types[ApplicationLibrary.rand(types.length)];

                int startIndex = ApplicationLibrary.rand(this.users.size());

                for (int i = 0; i < this.users.size(); i++) {
                        int index = (startIndex + i) % this.users.size();
                        IUser user = this.users.get(index);

                    if (!user.getService()) {
                            //pink ride: only eligible for female users
                            if (rideType == RideType.PINK && user.getGender() != 'F') {
                                    rideType = RideType.STANDARD;
                            }
                            user.requestService(rideType);
                            return;
                    }
                }
        }

        @Override
        public int getTotalServices() {
                return this.company.getTotalServices();
        }

        @Override
        public void updateObserver(String message) {
                System.out.println(message);
        }
}
